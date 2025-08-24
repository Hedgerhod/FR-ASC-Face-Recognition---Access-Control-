package com.fracs.access_management_service.model.dtos;

import java.io.Serializable;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.edu.fpt.model.requests.RegisteredPersonRequest;

/**
 * Message class for sending ZIP import job details to RabbitMQ queue
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZipImportJobMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private String jobId;
    private Long customerPackageId;
    private String fileName;
    private byte[] fileData;
    private List<RegisteredPersonRequest> personRequests;
    private String userId; // Add userId field
}
