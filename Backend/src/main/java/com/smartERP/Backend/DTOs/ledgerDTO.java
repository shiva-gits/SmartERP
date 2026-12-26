package com.smartERP.Backend.DTOs;

import com.smartERP.Backend.Entities.Ledger.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class LedgerDTO {

        public record LedgerRequest(
                        @NotBlank(message = "account name is required!") String accountName,
                        @NotNull(message = "account type is required!") AccountType accountType,
                        @NotNull(message = "Initial balance is required!") Double balance) {
        }

        public record LedgerResponse(
                        Long id,
                        Long companyId,
                        String accountName,
                        AccountType accountType,
                        Double balance) {
        }
}