package com.fracs.user_service.services;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fracs.user_service.repositories.IUserDeviceRepository;

import jakarta.servlet.http.HttpServletRequest;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.UserDevice;

@Service
public class DeviceInfoService {

    @Autowired
    private IUserDeviceRepository userDeviceRepository;

    /**
     * Extract device information from the request
     *
     * @param request The HTTP request
     * @return A map containing device information
     */
    public UserDevice getCurrentOrCreateUserDevice(HttpServletRequest request, User user) {
        String userAgent = request.getHeader("User-Agent");
        String ipAddress = getClientIpAddress(request);
        String deviceIdentifier = generateDeviceIdentifier(request);

        // Try to find existing device for this user and device identifier
        Optional<UserDevice> existingDevice = userDeviceRepository.findByUserAndDeviceIdentifier(user,
                deviceIdentifier);

        if (existingDevice.isPresent()) {
            UserDevice device = existingDevice.get();
            // Update last used date
            device.setLastUsedAt(Instant.now());
            device.setIpAddress(ipAddress);
            return userDeviceRepository.save(device);
        }

        // Create new device
        UserDevice newDevice = UserDevice.builder()
                .user(user)
                .deviceDetails(userAgent)
                .browserInfo(extractBrowserInfo(userAgent))
                .os(extractOsInfo(userAgent))
                .ipAddress(ipAddress)
                .deviceIdentifier(deviceIdentifier)
                .deviceName(generateDeviceName(userAgent))
                .isActive(true)
                .lastUsedAt(Instant.now())
                .createdAt(Instant.now())
                .build();

        return userDeviceRepository.save(newDevice);
    }

    /**
     * Get current client's device information for the current user
     */
    public UserDevice getCurrentDevice() {
        try {
            ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
                    .getRequestAttributes();
            if (requestAttributes == null) {
                return null;
            }

            HttpServletRequest request = requestAttributes.getRequest();
            String deviceIdentifier = generateDeviceIdentifier(request);

            // Authentication authentication =
            // SecurityContextHolder.getContext().getAuthentication();
            // if (authentication != null && authentication.isAuthenticated() &&
            // !authentication.getPrincipal().toString().equals("anonymousUser")) {
            // UserDetailsImpl userDetails = (UserDetailsImpl)
            // authentication.getPrincipal();
            // User user = userRepository.findById(userDetails.getId()).orElse(null);
            // if (user != null) {
            // return userDeviceRepository.findByUserAndDeviceIdentifier(user,
            // deviceIdentifier).orElse(null);
            // }
            // }

            // Fallback to finding just by deviceIdentifier
            // Note: This may return a device for any user with this identifier
            Optional<UserDevice> device = userDeviceRepository.findByDeviceIdentifier(deviceIdentifier);
            return device.orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extract browser information from User-Agent
     * 
     * @param userAgent The User-Agent string
     * @return Browser information
     */
    private String extractBrowserInfo(String userAgent) {
        if (userAgent == null) {
            return "Unknown";
        }

        if (userAgent.contains("Edg")) {
            return "Microsoft Edge";
        } else if (userAgent.contains("Chrome")) {
            return "Chrome";
        } else if (userAgent.contains("Safari") && !userAgent.contains("Chrome")) {
            return "Safari";
        } else if (userAgent.contains("Firefox")) {
            return "Firefox";
        } else if (userAgent.contains("MSIE") || userAgent.contains("Trident")) {
            return "Internet Explorer";
        } else {
            return "Unknown";
        }
    }

    /**
     * Extract OS information from User-Agent
     * 
     * @param userAgent The User-Agent string
     * @return OS information
     */
    private String extractOsInfo(String userAgent) {
        if (userAgent == null) {
            return "Unknown";
        }

        if (userAgent.contains("Windows")) {
            return "Windows";
        } else if (userAgent.contains("Mac OS")) {
            return "MacOS";
        } else if (userAgent.contains("Linux")) {
            return "Linux";
        } else if (userAgent.contains("Android")) {
            return "Android";
        } else if (userAgent.contains("iPhone") || userAgent.contains("iPad")) {
            return "iOS";
        } else {
            return "Unknown";
        }
    }

    /**
     * Generate a user-friendly device name
     * 
     * @param userAgent The User-Agent string
     * @return A user-friendly device name
     */
    private String generateDeviceName(String userAgent) {
        String os = extractOsInfo(userAgent);
        String browser = extractBrowserInfo(userAgent);

        return browser + " on " + os;
    }

    /**
     * Generate a unique device identifier based on request attributes
     * 
     * @param request The HTTP request
     * @return A unique device identifier
     */
    public String generateDeviceIdentifier(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        String ipAddress = getClientIpAddress(request);

        // Add a random component to ensure uniqueness across users with same user
        // agent/IP
        String randomComponent = UUID.randomUUID().toString().substring(0, 8);

        // A more sophisticated approach would use a fingerprinting library
        // This is a simple example using what's available in the request
        String baseString = userAgent + "|" + ipAddress + "|" + randomComponent + "|" + System.currentTimeMillis();

        // Create a reasonably unique identifier
        return UUID.nameUUIDFromBytes(baseString.getBytes()).toString();
    }

    /**
     * Get the client's real IP address, handling proxies
     * 
     * @param request The HTTP request
     * @return The client's IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }

        // For multiple proxies, first IP is the real client
        if (ipAddress != null && ipAddress.contains(",")) {
            ipAddress = ipAddress.split(",")[0].trim();
        }

        return ipAddress;
    }

    /**
     * Find device by identifier
     * 
     * @param deviceIdentifier - Device identifier code
     * @return Optional<UserDevice> - Device information if found (note that it may
     *         return any device with matching identifier)
     */
    public Optional<UserDevice> findDeviceByIdentifier(String deviceIdentifier) {
        return userDeviceRepository.findByDeviceIdentifier(deviceIdentifier);
    }

    /**
     * Find device by identifier and user
     * 
     * @param deviceIdentifier - Device identifier code
     * @param user             - User who owns the device
     * @return Optional<UserDevice> - Device information if found
     */
    public Optional<UserDevice> findDeviceByUserAndIdentifier(User user, String deviceIdentifier) {
        return userDeviceRepository.findByUserAndDeviceIdentifier(user, deviceIdentifier);
    }
}
