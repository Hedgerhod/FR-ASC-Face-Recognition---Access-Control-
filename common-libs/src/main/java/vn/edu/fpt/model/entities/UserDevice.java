package vn.edu.fpt.model.entities;

import java.time.Instant;

import org.hibernate.annotations.ColumnDefault;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "UserDevices", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "UserID", "DeviceIdentifier" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserDevice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DeviceId", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "UserID", nullable = false)
    private User user;

    @Column(name = "DeviceDetails", length = 512)
    private String deviceDetails;

    @Column(name = "DeviceName", length = 100)
    private String deviceName;

    @Column(name = "BrowserInfo", length = 256)
    private String browserInfo;

    @Column(name = "OS", length = 100)
    private String os;

    @Column(name = "IpAddress", length = 50)
    private String ipAddress;

    @Column(name = "DeviceIdentifier", length = 256, unique = false)
    private String deviceIdentifier;

    @Column(name = "IsActive")
    @ColumnDefault("1")
    private Boolean isActive;

    @ColumnDefault("getdate()")
    @Column(name = "LastUsedAt")
    private Instant lastUsedAt;

    @ColumnDefault("getdate()")
    @Column(name = "CreatedAt")
    private Instant createdAt;
}
