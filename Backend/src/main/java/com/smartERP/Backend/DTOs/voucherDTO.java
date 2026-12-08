package com.smartERP.Backend.DTOs;

import com.smartERP.Backend.Entities.Voucher.VoucherType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

public class VoucherDTO {

    public record VoucherRequest(
            String voucherNumber,

            @NotNull(message = "Voucher type (PAYMENT, RECEIPT, JOURNAL, SALES, or PURCHASE) is required!")
            VoucherType voucherType,

            @NotNull(message = "Ledger ID is required!")
            Long ledgerId,

            Long stockId,

            @Positive(message = "Quantity must be greater than zero!")
            Integer quantity,

            @PositiveOrZero(message = "Rate cannot be negative!")
            Double rate,

            @PositiveOrZero(message = "Amount cannot be negative!")
            Double amount,

            LocalDateTime transactionDate,

            String description
    ) {}

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class VoucherResponse {
        private long id;
        private String voucherNumber;
        private VoucherType voucherType;
        private long ledgerId;
        private String ledgerAccountName;
        private Long stockId;
        private String stockItemName;
        private Integer quantity;
        private Double rate;
        private Integer updatedStockQuantity;
        private double amount;
        private double updatedLedgerBalance;
        private LocalDateTime transactionDate;
        private String description;
    }
}