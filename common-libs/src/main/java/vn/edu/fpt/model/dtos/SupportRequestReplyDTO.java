package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportRequestReplyDTO {
    private Integer id;
    private Integer supportRequestId;
    private String userId;
    private String userName;
    private String replyContent;
    private Boolean isFromCustomer;
    private Instant createdAt;
    private Instant updatedAt;
} 