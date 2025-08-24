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
public class PackageRenewalConfirmResponseDTO {
    private Integer customerPackageId;
    private String packageName;
    private String action; // "CONFIRMED" hoặc "CANCELLED"
    private boolean success;
    private String message;

    // Renewal details (only populated if action is CONFIRMED and success is true)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate oldEndDate; // Ngày hết hạn cũ

    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate newEndDate; // Ngày hết hạn mới
    private Integer renewalDurationMonths; // Thời hạn gia hạn
    private BigDecimal amountPaid; // Số tiền đã thanh toán
    private String discountCodeName; // Tên mã giảm giá đã áp dụng
    private BigDecimal discountAmount; // Số tiền giảm từ discount code

    private String transactionId; // ID giao dịch (nếu có)
    private String notes; // Ghi chú thêm
}
