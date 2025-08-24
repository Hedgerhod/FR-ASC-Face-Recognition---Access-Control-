package com.fracs.access_control_service.providers;

import com.fracs.access_control_service.helper.aws.AwsRekognitionHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.rekognition.model.Face;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * AWS Rekognition implementation cho face detection
 * Tối ưu hóa tốc độ với async processing và caching
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AwsFaceDetectionProvider implements FaceDetectionProvider {
    
    private final AwsRekognitionHelper awsRekognitionHelper;
    private final Executor asyncExecutor;
    
    @Override
    public List<String> searchFaces(byte[] imageBytes) {
        try {
            List<Face> faces = awsRekognitionHelper.searchAllFacesByImage(imageBytes);
            return faces.stream()
                    .map(Face::faceId)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error searching faces with AWS Rekognition: {}", e.getMessage());
            return List.of();
        }
    }
    
    @Override
    public CompletableFuture<List<String>> searchFacesAsync(byte[] imageBytes) {
        return CompletableFuture.supplyAsync(() -> searchFaces(imageBytes), asyncExecutor);
    }
    
    @Override
    public List<String> searchFacesWithTimeout(byte[] imageBytes, long timeoutMs) {
        try {
            CompletableFuture<List<String>> future = searchFacesAsync(imageBytes);
            return future.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.error("Face search timeout or error: {}", e.getMessage());
            return List.of();
        }
    }
    
    @Override
    public boolean isProviderReady() {
        try {
            // Kiểm tra nhanh bằng cách gọi một API đơn giản
            return awsRekognitionHelper.listCollections(1) != null;
        } catch (Exception e) {
            log.error("AWS Rekognition provider not ready: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public String searchLargestFaceIdByImage(byte[] imageBytes, Long customerPackageId) {
        try {
            Face face = awsRekognitionHelper.searchFaceByImageAndCustomerPackage(imageBytes, customerPackageId);
            if (face == null) {
                log.warn("No face found for the given image in CustomerPackageId: {}", customerPackageId);
                return null;
            }
            return face.faceId();
        } catch (Exception e) {
            log.error("Error searching largest faceId: {}", e.getMessage());
            return null;
        }
    }
}
