package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSupportRequestReplyDTO {
    // supportRequestId will be set from path variable in controller - no validation needed
    private Integer supportRequestId;

    @NotNull(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Reply content is required")
    @Size(max = 5000, message = "Reply content must not exceed 5000 characters")
    private String replyContent;

    private Boolean isFromCustomer;
} 