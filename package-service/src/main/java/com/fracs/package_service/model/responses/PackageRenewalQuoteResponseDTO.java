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
public class PackageRenewalQuoteResponseDTO {
    private Integer customerPackageId;
    private String packageName;
    private Integer maxUsers;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate currentEndDate; // Ngày hết hạn hiện tại (đã expired)

    private BigDecimal packageFee; // Phí gói hiện tại
    private Integer currentDurationMonths; // Thời hạn hiện tại

    // Renewal information
    private Integer renewalDurationMonths; // Thời hạn gia hạn

    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate newEndDate; // Ngày hết hạn mới sau khi gia hạn
    private BigDecimal renewalAmount; // Số tiền cần thanh toán cho gia hạn
    private BigDecimal finalAmount; // Số tiền cuối cần thanh toán (sau discount)

    private String renewalToken; // Token để xác thực việc gia hạn
    private Long tokenExpiresIn; // Thời gian hết hạn token (seconds)

    private String discountCodeName; // Tên mã giảm giá nếu có
    private BigDecimal discountAmount; // Số tiền giảm từ discount code

    private PackageChangesDTO packageChanges; // Thông tin thay đổi gói (null nếu không có thay đổi)

    private String notes; // Ghi chú thêm về việc gia hạn
}
