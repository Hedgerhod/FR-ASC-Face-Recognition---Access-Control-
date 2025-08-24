package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportRequestDTO {
    private Integer id;
    private Integer customerId;
    private Integer customerPackageId;
    private String customerName;
    private String title;
    private String description;
    private String status;
    private String priority;
    private Instant createdAt;
    private Instant updatedAt;
    private String assignedSalesUserId;
    private String assignedSalesUserName;
    private Integer replyCount;
    private Instant lastReplyAt;
    private List<SupportRequestReplyDTO> replies;
} 