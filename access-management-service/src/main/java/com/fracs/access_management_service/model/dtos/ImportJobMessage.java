package com.fracs.access_management_service.model.dtos;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Message class for sending import job details to RabbitMQ queue
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportJobMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private String jobId;
    private Integer customerPackageId;
    private String fileName;
    private byte[] fileData;
}
