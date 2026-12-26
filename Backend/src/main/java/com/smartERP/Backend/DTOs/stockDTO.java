package com.smartERP.Backend.DTOs;

import jakarta.validation.constraints.*;

public class StockDTO {

        public record StockRequest(
                        @NotBlank(message = "Item name is required!") String itemName,
                        String sku,
                        String hsnCode,
                        @NotBlank(message = "Unit is required!") String unit,
                        @NotNull(message = "Unit price is required!") @PositiveOrZero(message = "Unit price cannot be negative!") Double unitPrice,
                        @NotNull(message = "Purchase price is required!") @PositiveOrZero(message = "Purchase price cannot be negative!") Double purchasePrice,
                        @NotNull(message = "Selling price is required!") @PositiveOrZero(message = "Selling price cannot be negative!") Double sellingPrice,
                        @NotNull(message = "GST rate is required!") @PositiveOrZero(message = "GST rate cannot be negative!") Double gstRate,
                        @NotNull(message = "Quantity is required") @Min(value = 0, message = "Quantity cannot be negative!") Integer quantity,
                        @Min(value = 0, message = "Reorder level cannot be negative!") Integer reorderLevel) {
        }

        public record StockResponse(
                        Long id,
                        Long companyId,
                        String itemName,
                        String sku,
                        String hsnCode,
                        String unit,
                        Double unitPrice,
                        Double purchasePrice,
                        Double sellingPrice,
                        Integer quantity,
                        Integer reorderLevel,
                        Double gstRate) {
        }
}