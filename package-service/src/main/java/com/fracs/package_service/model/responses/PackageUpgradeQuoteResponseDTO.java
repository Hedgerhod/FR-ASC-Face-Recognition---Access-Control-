package com.fracs.package_service.model.responses;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageUpgradeQuoteResponseDTO {
    private Integer customerPackageId;
    private String currentPackageName;
    private Integer currentMaxUsers;
    private Integer currentMaxFaceScan;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate currentEndDate;

    private BigDecimal currentPackageFee;
    private Integer currentDurationMonths; // Add current duration

    private String newPackageName;
    private Integer newMaxUsers;
    private Integer newMaxFaceScan;
    private BigDecimal newPackageFee;
    private Integer newDurationMonths; // Add new duration

    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate newEndDate; // Add calculated new end date
    private boolean durationChanged; // Flag if duration changed

    private BigDecimal remainingValue; // Giá trị còn lại của gói cũ
    private BigDecimal upgradeAmount; // Số tiền cần thanh toán cho upgrade
    private BigDecimal finalAmount; // Số tiền cuối cần thanh toán (upgradeAmount - remainingValue)

    private String upgradeToken; // Token để xác thực việc upgrade
    private Long tokenExpiresIn; // Thời gian hết hạn token (seconds)

    private String discountCodeName; // Tên mã giảm giá nếu có
    private BigDecimal discountAmount; // Số tiền giảm từ discount code

    private String notes; // Ghi chú thêm về việc upgrade
}
