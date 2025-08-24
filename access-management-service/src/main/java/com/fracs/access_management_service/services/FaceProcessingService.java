package com.fracs.access_management_service.services;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.access_management_service.helper.aws.AwsRekognitionHelper;
import com.fracs.access_management_service.helper.aws.AwsS3Helper;
import com.fracs.access_management_service.repositories.IRegisteredPersonRepository;
import com.fracs.access_management_service.services.exceptions.ValidationException;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.rekognition.model.Face;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.entities.RegisteredPerson;

@Service
@Slf4j
public class FaceProcessingService {

    @Autowired
    private AwsS3Helper awsS3Helper;

    @Autowired
    private AwsRekognitionHelper awsRekognitionHelper;

    @Autowired
    private IRegisteredPersonRepository registeredPersonRepository;

    /**
     * Process face image for registration
     */
    public FaceProcessResult processFaceImage(MultipartFile[] faceImageFile, String fullName,
            Long customerPackageId, Long registeredPersonId, Long excludePersonId) {
        long start = System.currentTimeMillis();

        // Validate input
        if (faceImageFile == null || faceImageFile[0].isEmpty()) {
            throw new RuntimeException("Face image file is required");
        }

        // Read image bytes
        byte[] imageBytes = readImageBytes(faceImageFile[0]);
        log.debug("Read image file: {}ms", (System.currentTimeMillis() - start));

        // Detect face count
        int faceCount = detectFaceCount(imageBytes);
        if (faceCount != 1) {
            throw new IllegalArgumentException("The image must contain exactly 1 face. Detected: " + faceCount);
        }

        // Generate image hash
        byte[] imageHash = generateImageHash(imageBytes);

        // Check for existing face by hash
        checkExistingFaceByHash(imageHash, customerPackageId, excludePersonId);

        // Check for existing face in Rekognition
        checkExistingFaceInRekognition(imageBytes, customerPackageId);

        // Index face in Rekognition
        Face face = indexFaceInRekognition(imageBytes, customerPackageId, registeredPersonId, fullName);

        // Upload to S3
        String s3Key = uploadToS3(imageBytes, faceImageFile[0], customerPackageId, fullName);
        String imageUrl = awsS3Helper.getFileUrl(s3Key);

        return new FaceProcessResult(imageUrl, face.faceId(), imageHash, s3Key);
    }

    /**
     * Read image bytes from MultipartFile
     */
    private byte[] readImageBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (Exception e) {
            throw new RuntimeException("Cannot read face image file", e);
        }
    }

    /**
     * Detect number of faces in image
     */
    private int detectFaceCount(byte[] imageBytes) {
        long detectStart = System.currentTimeMillis();
        int faceCount = awsRekognitionHelper.countFaces(imageBytes);
        log.debug("Face detection (Rekognition): {}ms", (System.currentTimeMillis() - detectStart));
        return faceCount;
    }

    /**
     * Generate SHA-256 hash of image
     */
    private byte[] generateImageHash(byte[] imageBytes) {
        long hashStart = System.currentTimeMillis();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(imageBytes);
            log.debug("Image hashing: {}ms", (System.currentTimeMillis() - hashStart));
            return hash;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to hash face image", e);
        }
    }

    /**
     * Check for existing face by hash in database
     */
    private void checkExistingFaceByHash(byte[] imageHash, Long customerPackageId, Long excludePersonId) {
        long dbCheckStart = System.currentTimeMillis();
        RegisteredPerson existedPerson = findPersonByFaceHashAndCustomerPackage(imageHash, customerPackageId);
        log.debug("Database hash duplicate check: {}ms", (System.currentTimeMillis() - dbCheckStart));

        if (existedPerson != null
                && (excludePersonId == null || !existedPerson.getId().equals(excludePersonId.intValue()))) {
            throw new ValidationException(
                    "This face image has already been registered for another employee in this customer package!");
        }
    }

    /**
     * Check for existing face in Rekognition collection
     */
    private void checkExistingFaceInRekognition(byte[] imageBytes, Long customerPackageId) {
        long searchFaceStart = System.currentTimeMillis();
        RegisteredPersonDTO foundPerson = findPersonByFaceImage(imageBytes, customerPackageId);
        log.debug("Face search (Rekognition): {}ms", (System.currentTimeMillis() - searchFaceStart));

        if (foundPerson != null) {
            throw new ValidationException(
                    "This face has already been registered for another employee in this customer package!");
        }
    }

    /**
     * Index face in Rekognition collection
     */
    private Face indexFaceInRekognition(byte[] imageBytes, Long customerPackageId, Long registeredPersonId,
            String fullName) {
        long indexStart = System.currentTimeMillis();

        String externalImageId = (customerPackageId != null ? customerPackageId + "_" : "")
                + (registeredPersonId != null ? String.valueOf(registeredPersonId) : System.currentTimeMillis());

        Face face = awsRekognitionHelper.indexFace(imageBytes, externalImageId);
        log.debug("Face indexing (Rekognition): {}ms", (System.currentTimeMillis() - indexStart));

        if (face == null || face.faceId() == null) {
            throw new RuntimeException("Face registration failed or no face detected");
        }

        return face;
    }

    /**
     * Upload image to S3
     */
    private String uploadToS3(byte[] imageBytes, MultipartFile file, Long customerPackageId, String fullName) {
        long uploadStart = System.currentTimeMillis();

        String contentType = file.getContentType();
        String s3Key = "faces/customerPackageId-" + customerPackageId + "/" + System.currentTimeMillis() + "_"
                + (fullName != null ? fullName.replaceAll("\\s+", "_") : "face");

        if (contentType != null && contentType.equalsIgnoreCase("image/png")) {
            s3Key += ".png";
        } else if (contentType != null && contentType.equalsIgnoreCase("image/webp")) {
            s3Key += ".webp";
        } else {
            s3Key += ".jpg";
        }

        awsS3Helper.uploadFile(imageBytes, s3Key, contentType);
        log.debug("S3 upload: {}ms", (System.currentTimeMillis() - uploadStart));

        return s3Key;
    }

    /**
     * Find person by face hash and customer package
     */
    private RegisteredPerson findPersonByFaceHashAndCustomerPackage(byte[] imageHash, Long customerPackageId) {
        return registeredPersonRepository.findByCustomerPackageID_Id(customerPackageId).stream()
                .filter(p -> p.getIsRegistered() != null && p.getIsRegistered())
                .filter(p -> p.getFaceImageHash() != null && java.util.Arrays.equals(p.getFaceImageHash(), imageHash))
                .findFirst()
                .orElse(null);
    }

    /**
     * Find person by face image using Rekognition
     */
    public RegisteredPersonDTO findPersonByFaceImage(byte[] imageBytes, Long currentCustomerPackageId) {
        Face face = awsRekognitionHelper.searchFaceByImage(imageBytes);
        if (face == null || face.faceId() == null) {
            return null;
        }

        return registeredPersonRepository.findByFaceIdAndCustomerPackageID_Id(face.faceId(), currentCustomerPackageId)
                .map(this::convertToDTO)
                .orElse(null);
    }

    /**
     * Delete face resources (S3 and Rekognition)
     */
    public void deleteFaceResources(String faceId, String faceImageUrl) {
        try {
            if (faceId != null) {
                awsRekognitionHelper.deleteFace(faceId);
                log.debug("Deleted Face ID: {}", faceId);
            }

            if (faceImageUrl != null) {
                String s3Key = extractS3KeyFromUrl(faceImageUrl);
                if (s3Key != null) {
                    awsS3Helper.deleteFile(s3Key);
                    log.debug("Deleted S3 file: {}", s3Key);
                }
            }
        } catch (Exception e) {
            log.warn("Could not delete face resources: {}", e.getMessage(), e);
        }
    }

    /**
     * Extract S3 key from URL
     */
    private String extractS3KeyFromUrl(String url) {
        if (url == null)
            return null;
        int idx = url.indexOf(".amazonaws.com/");
        if (idx == -1)
            return null;
        return url.substring(idx + ".amazonaws.com/".length());
    }

    /**
     * Convert RegisteredPerson to DTO (simplified version)
     */
    private RegisteredPersonDTO convertToDTO(RegisteredPerson person) {
        if (person == null)
            return null;

        RegisteredPersonDTO dto = new RegisteredPersonDTO();
        dto.setId(person.getId() != null ? person.getId().longValue() : 0L);
        dto.setCustomerPackageId(
                person.getCustomerPackageID() != null ? person.getCustomerPackageID().getId().longValue() : null);
        dto.setFullName(person.getFullName());
        dto.setIdentifierCode(person.getIdentifierCode());
        dto.setRole(person.getRole() != null ? person.getRole().getRoleName() : null);
        dto.setFaceImageUrl(person.getFaceImageUrl());
        dto.setFaceId(person.getFaceId());
        dto.setIsActive(person.getIsActive());
        dto.setIsRegistered(person.getIsRegistered());

        return dto;
    }

    /**
     * Result class for face processing
     */
    public static class FaceProcessResult {
        private final String imageUrl;
        private final String faceId;
        private final byte[] imageHash;
        private final String s3Key;

        public FaceProcessResult(String imageUrl, String faceId, byte[] imageHash, String s3Key) {
            this.imageUrl = imageUrl;
            this.faceId = faceId;
            this.imageHash = imageHash;
            this.s3Key = s3Key;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public String getFaceId() {
            return faceId;
        }

        public byte[] getImageHash() {
            return imageHash;
        }

        public String getS3Key() {
            return s3Key;
        }
    }
}