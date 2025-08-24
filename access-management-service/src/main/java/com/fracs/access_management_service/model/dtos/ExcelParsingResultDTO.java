package com.fracs.access_management_service.model.dtos;

import java.util.List;
import java.util.Map;

import com.fracs.access_management_service.model.requests.RegisteredPersonExcelData;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Excel parsing response containing extracted person data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExcelParsingResultDTO {

    /**
     * Name of the uploaded Excel file
     */
    private String fileName;

    /**
     * Total number of sheets processed
     */
    private int totalSheets;

    /**
     * Total number of persons found across all sheets
     */
    private int totalPersons;

    /**
     * Map of sheet names to list of persons in each sheet
     * Key: Sheet name (e.g., "RegisteredPerson_CP40")
     * Value: List of RegisteredPersonExcelData extracted from that sheet
     */
    private Map<String, List<RegisteredPersonExcelData>> sheetsData;

    /**
     * List of sheets with their summary information
     */
    private List<SheetSummary> sheetsSummary;

    /**
     * Summary information for a single sheet
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SheetSummary {
        /**
         * Name of the sheet
         */
        private String sheetName;

        /**
         * Control point ID extracted from sheet name
         */
        private Integer controlPointId;

        /**
         * Number of persons in this sheet
         */
        private int personCount;

        /**
         * List of validation errors for this sheet (if any)
         */
        private List<String> errors;
    }
}
