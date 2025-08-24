package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage {
    private String notificationType; // hoặc Integer notificationTypeId
    private String title;
    private String content;
    private List<UUID> recipientIds;
} 