package com.fracs.access_management_service.model.requests;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RegisteredPersonExcelData {

    private Integer controlPointId;
    /**
     * Full name of the person (required)
     */
    @NotBlank(message = "Full name is required")
    private String fullName;

    /**
     * Identifier code managed by the importer (required)
     */
    @NotBlank(message = "Identifier code is required")
    private String identifierCode;

    /**
     * Role of the person (required)
     */
    @NotBlank(message = "Role is required")
    private String role;

    /**
     * Phone number (optional)
     */
    @Pattern(regexp = "^[\\+]?[0-9\\-\\s\\(\\)]*$", message = "Invalid phone number format")
    private String phone;

    /**
     * Face image file names (comma separated if multiple)
     */
    private String faceImageFileNames;

    /**
     * Face image files (for actual file upload)
     */
    private MultipartFile[] faceImageFiles;

    /**
     * Start date for access (optional)
     */
    private LocalDate startDate;

    /**
     * End date for access (optional)
     */
    private LocalDate endDate;

    /**
     * Start time for access (optional)
     */
    private LocalTime startTime;

    /**
     * End time for access (optional)
     */
    private LocalTime endTime;

    /**
     * Days of week for access (optional)
     * Example: "MON,TUE,WED,THU,FRI" or "WEEKEND"
     */
    private String daysOfWeek;
}
