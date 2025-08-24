package com.fracs.models.dtos;

import java.io.ByteArrayInputStream;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.edu.fpt.model.dtos.ControlPointDTO;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportResultDTO {
    private boolean success;
    private String message;
    private List<ControlPointDTO> importedPoints;
    private ByteArrayInputStream errorFile;
    private int errorCount;
}
