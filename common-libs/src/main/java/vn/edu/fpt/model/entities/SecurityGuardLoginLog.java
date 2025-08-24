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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import vn.edu.fpt.model.enums.LoginAction;
import vn.edu.fpt.model.enums.LoginStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "SecurityGuardLoginLogs")
public class SecurityGuardLoginLog {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "LoginLogID", nullable = false)
  private Integer id;

  @NotNull
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "GuardPersonID", nullable = false)
  private RegisteredPerson guardPersonID;

  @NotNull
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "UserID", nullable = false)
  private User userID;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "ControlPointID")
  private ControlPoint controlPointID;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "LoginAction", length = 20, nullable = false)
  private LoginAction loginAction;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "LoginStatus", length = 20, nullable = false)
  private LoginStatus loginStatus;

  @NotNull
  @ColumnDefault("getdate()")
  @Column(name = "LoginTime", nullable = false)
  private Instant loginTime;

  @Size(max = 45)
  @Nationalized
  @Column(name = "IpAddress", length = 45)
  private String ipAddress;

  @Size(max = 255)
  @Nationalized
  @Column(name = "UserAgent", length = 255)
  private String userAgent;

  @Size(max = 500)
  @Nationalized
  @Column(name = "Remarks", length = 500)
  private String remarks;

  @ColumnDefault("getdate()")
  @Column(name = "CreatedAt")
  private Instant createdAt;

  @ColumnDefault("getdate()")
  @Column(name = "UpdatedAt")
  private Instant updatedAt;
}
