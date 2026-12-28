package com.smartERP.Backend.DTOs;

import com.smartERP.Backend.Entities.Ledger.AccountType;

import java.util.List;

public class ReportDTO {

    public record LedgerSummaryRow(
            long ledgerId,
            String accountName,
            AccountType accountType,
            double balance) {
    }

    public record TrialBalanceResponse(
            long companyId,
            double totalAssets,
            double totalExpenses,
            double totalLiabilities,
            double totalEquity,
            double totalRevenue,
            List<LedgerSummaryRow> rows) {
    }

    public record ProfitAndLossResponse(
            long companyId,
            double totalRevenue,
            double totalExpenses,
            double netProfitOrLoss) {
    }

    public record BalanceSheetResponse(
            long companyId,
            double totalAssets,
            double totalLiabilities,
            double totalEquity,
            double liabilitiesPlusEquity) {
    }

    public record CashFlowResponse(
            long companyId,
            double postedReceipts,
            double postedPayments,
            double contraTransfers,
            double netCashFlow) {
    }

    public record InventorySummaryResponse(
            long companyId,
            int totalItems,
            int lowStockItems,
            double totalStockValueAtCost,
            double totalStockValueAtSelling) {
    }

    public record GstSummaryResponse(
            long companyId,
            double taxableSalesAmount,
            double estimatedSalesGst,
            double taxablePurchaseAmount,
            double estimatedPurchaseGst) {
    }
}