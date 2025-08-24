package com.fracs.access_control_service.providers;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Interface cho face detection provider
 * Cho phép thay đổi provider (AWS Rekognition, Azure, Google Vision, etc.)
 */
public interface FaceDetectionProvider {
    
    /**
     * Tìm kiếm khuôn mặt trong ảnh
     * @param imageBytes Ảnh dạng byte array
     * @return Danh sách face IDs tìm được
     */
    List<String> searchFaces(byte[] imageBytes);
    
    /**
     * Tìm kiếm khuôn mặt bất đồng bộ
     * @param imageBytes Ảnh dạng byte array
     * @return CompletableFuture với danh sách face IDs
     */
    CompletableFuture<List<String>> searchFacesAsync(byte[] imageBytes);
    
    /**
     * Tìm kiếm khuôn mặt với timeout
     * @param imageBytes Ảnh dạng byte array
     * @param timeoutMs Timeout in milliseconds
     * @return Danh sách face IDs
     */
    List<String> searchFacesWithTimeout(byte[] imageBytes, long timeoutMs);
    
    /**
     * Kiểm tra trạng thái provider
     * @return true nếu provider sẵn sàng
     */
    boolean isProviderReady();
    
    /**
     * Tìm kiếm faceId của khuôn mặt lớn nhất trong ảnh (nếu có).
     * @param imageBytes Ảnh dạng byte array
     * @return faceId lớn nhất hoặc null nếu không có
     */
    String searchLargestFaceIdByImage(byte[] imageBytes, Long customerPackageId );
} 