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
public class PackageUpgradeConfirmResponseDTO {
    private Integer customerPackageId;
    private String previousPackageName;
    private String newPackageName;
    private Integer newMaxUsers;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate newEndDate;

    private Integer newDurationMonths; // Add new duration
    private boolean durationChanged; // Flag if duration changed

    private BigDecimal refundAmount; // Số tiền hoàn lại từ gói cũ
    private BigDecimal upgradeAmount; // Số tiền upgrade
    private BigDecimal finalPaidAmount; // Số tiền cuối đã thanh toán

    private String status; // UPGRADED
    private String transactionReference; // Mã tham chiếu giao dịch

    private String discountCodeName; // Tên mã giảm giá đã sử dụng
    private BigDecimal discountAmount; // Số tiền giảm từ discount code

    private String upgradeDate; // Ngày upgrade
    private String message; // Thông báo kết quả upgrade
}
