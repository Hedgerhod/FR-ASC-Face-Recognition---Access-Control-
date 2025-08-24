package com.fracs.access_management_service.model.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for import operation results
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportResultDTO {
    private boolean success;
    private String message;
    private int totalRecords;
    private int successCount;
    private int errorCount;
    private List<String> errors;
    private List<String> warnings;
}
