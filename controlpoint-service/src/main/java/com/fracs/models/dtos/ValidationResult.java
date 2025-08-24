package com.fracs.models.dtos;

import java.io.ByteArrayInputStream;
import java.util.List;

import vn.edu.fpt.model.requests.ControlPointRequest;

public class ValidationResult {
    private final boolean valid;
    private final List<ControlPointRequest> validControlPoints;
    private final ByteArrayInputStream errorFile;
    private final int errorCount;

    public ValidationResult(boolean valid, List<ControlPointRequest> validControlPoints,
            ByteArrayInputStream errorFile, int errorCount) {
        this.valid = valid;
        this.validControlPoints = validControlPoints;
        this.errorFile = errorFile;
        this.errorCount = errorCount;
    }

    public boolean isValid() {
        return valid;
    }

    public List<ControlPointRequest> getValidControlPoints() {
        return validControlPoints;
    }

    public ByteArrayInputStream getErrorFile() {
        return errorFile;
    }

    public int getErrorCount() {
        return errorCount;
    }
}
