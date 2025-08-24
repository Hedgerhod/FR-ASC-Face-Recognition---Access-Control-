package vn.edu.fpt.model.entities;

import java.time.Instant;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.enums.AuditRiskLevel;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "AuditLogs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AuditLogID", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "UserID", nullable = false)
    private User userID;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ActionID", nullable = false)
    private AuditAction actionID;

    @ColumnDefault("getdate()")
    @Column(name = "ActionTime")
    private Instant actionTime;

    @Nationalized
    @Lob
    @Column(name = "Details")
    private String details;

    // Additional fields for comprehensive audit logging
    @Size(max = 45)
    @Column(name = "IpAddress", length = 45)
    private String ipAddress;

    @Size(max = 500)
    @Column(name = "UserAgent", length = 500)
    private String userAgent;

    @Size(max = 100)
    @Nationalized
    @Column(name = "ResourceType", length = 100)
    private String resourceType;

    @Size(max = 255)
    @Nationalized
    @Column(name = "ResourceId", length = 255)
    private String resourceId;

    @Nationalized
    @Lob
    @Column(name = "OldValue")
    private String oldValue;

    @Nationalized
    @Lob
    @Column(name = "NewValue")
    private String newValue;

    @ColumnDefault("1")
    @Column(name = "IsSuccess")
    private Boolean isSuccess;

    @Size(max = 1000)
    @Nationalized
    @Column(name = "ErrorMessage", length = 1000)
    private String errorMessage;

    @Size(max = 255)
    @Column(name = "SessionId", length = 255)
    private String sessionId;

    @Size(max = 255)
    @Column(name = "RequestId", length = 255)
    private String requestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "ActionType", length = 50)
    private AuditActionType actionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "RiskLevel", length = 20)
    @ColumnDefault("'LOW'")
    private AuditRiskLevel riskLevel;

    @ColumnDefault("getdate()")
    @Column(name = "CreatedAt")
    private Instant createdAt;

    @ColumnDefault("getdate()")
    @Column(name = "UpdatedAt")
    private Instant updatedAt;

}