package com.fracs.access_management_service.helper.aws;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.rekognition.RekognitionClient;
import software.amazon.awssdk.services.rekognition.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AwsRekognitionHelper {

    private final RekognitionClient rekognitionClient;

    @Value("${aws.rekognition.collection-id}")
    private String collectionId;

    /**
     * Tạo một collection mới để lưu trữ khuôn mặt.
     */
    public void createCollection(Map<String, String> tags) throws RekognitionException {
        CreateCollectionRequest.Builder builder = CreateCollectionRequest.builder()
                .collectionId(collectionId);
        if (tags != null && !tags.isEmpty()) {
            builder.tags(tags);
        }
        rekognitionClient.createCollection(builder.build());
    }

    /**
     * Đăng ký khuôn mặt vào collection.
     */
    public Face indexFace(byte[] imageBytes, String externalImageId) {
        if (imageBytes == null || imageBytes.length == 0) {
            System.err.println("Image bytes is null or empty.");
            return null;
        }
        if (externalImageId == null || externalImageId.trim().isEmpty()) {
            System.err.println("externalImageId is null or empty.");
            return null;
        }
        try {
            SdkBytes sdkBytes = SdkBytes.fromByteArray(imageBytes);
            Image image = Image.builder().bytes(sdkBytes).build();

            IndexFacesRequest request = IndexFacesRequest.builder()
                    .collectionId(collectionId)
                    .image(image)
                    .externalImageId(externalImageId)
                    .detectionAttributes(Attribute.DEFAULT)
                    .build();

            IndexFacesResponse response = rekognitionClient.indexFaces(request);

            if (response == null || response.faceRecords() == null || response.faceRecords().isEmpty()) {
                System.err.println("No face detected in the image.");
                return null;
            }
            if (response.faceRecords().size() > 1) {
                System.err.println("Multiple faces detected. Please upload an image with only one person.");
                return null;
            }
            Face face = response.faceRecords().get(0).face();
            if (face == null || face.faceId() == null || face.faceId().isEmpty()) {
                System.err.println("Face object or faceId is null/empty after indexing.");
                return null;
            }
            return face;
        } catch (RekognitionException e) {
            System.err.printf("Face indexing failed: %s%n", e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.printf("Unexpected error during face indexing: %s%n", e.getMessage());
            return null;
        }
    }

    /**
     * Tìm kiếm khuôn mặt trong collection bằng ảnh.
     */
    public Face searchFaceByImage(byte[] imageBytes) {
        try {
            SdkBytes sdkBytes = SdkBytes.fromByteArray(imageBytes);
            Image image = Image.builder().bytes(sdkBytes).build();

            SearchFacesByImageRequest request = SearchFacesByImageRequest.builder()
                    .collectionId(collectionId)
                    .image(image)
                    .faceMatchThreshold(90F)
                    .maxFaces(1)
                    .build();

            SearchFacesByImageResponse response = rekognitionClient.searchFacesByImage(request);
            if (!response.faceMatches().isEmpty()) {
                return response.faceMatches().get(0).face();
            }
        } catch (RekognitionException e) {
            System.err.printf("Face search failed: %s%n", e.awsErrorDetails().errorMessage());
        }
        return null;
    }

    /**
     * Liệt kê tất cả khuôn mặt trong collection.
     */
    public List<Face> listFaces() {
        List<Face> allFaces = new ArrayList<>();
        String nextToken = null;

        do {
            ListFacesRequest.Builder requestBuilder = ListFacesRequest.builder()
                    .collectionId(collectionId)
                    .maxResults(50);

            if (nextToken != null) {
                requestBuilder.nextToken(nextToken);
            }

            ListFacesResponse response = rekognitionClient.listFaces(requestBuilder.build());
            List<Face> faces = response.faces();

            if (faces != null && !faces.isEmpty()) {
                allFaces.addAll(faces);
            }

            nextToken = response.nextToken();

        } while (nextToken != null);

        return allFaces;
    }

    /**
     * Xóa khuôn mặt khỏi collection.
     */
    public boolean deleteFace(String faceId) {
        try {
            DeleteFacesRequest request = DeleteFacesRequest.builder()
                    .collectionId(collectionId)
                    .faceIds(faceId)
                    .build();

            DeleteFacesResponse response = rekognitionClient.deleteFaces(request);

            boolean deleted = response.deletedFaces().contains(faceId);
            if (deleted) {
                System.out.printf("Face with ID [%s] deleted successfully.%n", faceId);
            } else {
                System.out.printf("Face ID [%s] not found or already deleted.%n", faceId);
            }

            return deleted;

        } catch (RekognitionException e) {
            System.err.printf("Failed to delete face ID [%s]: %s%n", faceId, e.awsErrorDetails().errorMessage());
            return false;
        }
    }

    /**
     * Liệt kê tất cả các collection.
     */
    public List<String> listCollections(int number) {
        List<String> collections = new ArrayList<>();
        String paginationToken = null;

        do {
            ListCollectionsRequest request = ListCollectionsRequest.builder()
                    .nextToken(paginationToken)
                    .maxResults(number)
                    .build();
            ListCollectionsResponse response = rekognitionClient.listCollections(request);
            collections.addAll(response.collectionIds());
            paginationToken = response.nextToken();
        } while (paginationToken != null);

        return collections;
    }

    /**
     * Phát hiện khuôn mặt trong ảnh, trả về true nếu có ít nhất một khuôn mặt.
     */
    public boolean detectFaces(byte[] imageBytes) {
        SdkBytes sdkBytes = SdkBytes.fromByteArray(imageBytes);
        Image image = Image.builder().bytes(sdkBytes).build();

        DetectFacesRequest request = DetectFacesRequest.builder()
                .image(image)
                .attributes(Attribute.DEFAULT)
                .build();

        try {
            DetectFacesResponse response = rekognitionClient.detectFaces(request);
            return !response.faceDetails().isEmpty();
        } catch (RekognitionException e) {
            System.err.printf("Face detection failed: %s%n", e.awsErrorDetails().errorMessage());
            return false;
        }
    }

    /**
     * So sánh hai ảnh khuôn mặt, trả về kết quả nếu khớp trên %.
     */
    public CompareFacesMatch compareFaces(byte[] sourceImage, byte[] targetImage, Float similarity ) {
        Image source = Image.builder().bytes(SdkBytes.fromByteArray(sourceImage)).build();
        Image target = Image.builder().bytes(SdkBytes.fromByteArray(targetImage)).build();

        CompareFacesRequest request = CompareFacesRequest.builder()
                .sourceImage(source)
                .targetImage(target)
                .similarityThreshold(similarity)
                .build();

        try {
            CompareFacesResponse response = rekognitionClient.compareFaces(request);
            if (!response.faceMatches().isEmpty()) {
                return response.faceMatches().get(0);
            }
        } catch (RekognitionException e) {
            System.err.printf("Face comparison failed: %s%n", e.awsErrorDetails().errorMessage());
        }

        return null;
    }

    /**
     * Tìm face trong collection bằng faceId, trả về face tương ứng nếu có.
     */
    public Face searchFaceById(String faceId) {
        try {
            SearchFacesRequest request = SearchFacesRequest.builder()
                    .collectionId(collectionId)
                    .faceId(faceId)
                    .maxFaces(1)
                    .faceMatchThreshold(90F)
                    .build();

            SearchFacesResponse response = rekognitionClient.searchFaces(request);
            if (!response.faceMatches().isEmpty()) {
                return response.faceMatches().get(0).face();
            }
        } catch (RekognitionException e) {
            System.err.printf("Search by ID failed: %s%n", e.awsErrorDetails().errorMessage());
        }

        return null;
    }

    /**
     * Đếm số lượng khuôn mặt trong ảnh.
     */
    public int countFaces(byte[] imageBytes) {
        SdkBytes sdkBytes = SdkBytes.fromByteArray(imageBytes);
        Image image = Image.builder().bytes(sdkBytes).build();
        DetectFacesRequest request = DetectFacesRequest.builder()
                .image(image)
                .attributes(Attribute.DEFAULT)
                .build();
        try {
            DetectFacesResponse response = rekognitionClient.detectFaces(request);
            return response.faceDetails().size();
        } catch (RekognitionException e) {
            System.err.printf("Face detection failed: %s%n", e.awsErrorDetails().errorMessage());
            return 0;
        }
    }
}
