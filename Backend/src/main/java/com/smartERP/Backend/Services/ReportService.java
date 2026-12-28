package com.smartERP.Backend.Services;

import com.smartERP.Backend.DTOs.ReportDTO;
import com.smartERP.Backend.Entities.*;
import com.smartERP.Backend.Entities.Ledger.AccountType;
import com.smartERP.Backend.Entities.Voucher.VoucherStatus;
import com.smartERP.Backend.Entities.Voucher.VoucherType;
import com.smartERP.Backend.Repository.LedgerRepository;
import com.smartERP.Backend.Repository.StockRepository;
import com.smartERP.Backend.Repository.VoucherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final CompanyService companyService;
    private final LedgerRepository ledgerRepository;
    private final StockRepository stockRepository;
    private final VoucherRepository voucherRepository;

    public ReportService(
            CompanyService companyService,
            LedgerRepository ledgerRepository,
            StockRepository stockRepository,
            VoucherRepository voucherRepository) {
        this.companyService = companyService;
        this.ledgerRepository = ledgerRepository;
        this.stockRepository = stockRepository;
        this.voucherRepository = voucherRepository;
    }

    public ReportDTO.TrialBalanceResponse getTrialBalance(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        List<Ledger> ledgers = ledgerRepository.findByCompanyIdOrderByIdAsc(company.getId());

        double assets = sumByType(ledgers, AccountType.ASSET);
        double expenses = sumByType(ledgers, AccountType.EXPENSE);
        double liabilities = sumByType(ledgers, AccountType.LIABILITY);
        double equity = sumByType(ledgers, AccountType.EQUITY);
        double revenue = sumByType(ledgers, AccountType.REVENUE);

        List<ReportDTO.LedgerSummaryRow> rows = ledgers.stream()
                .map(l -> new ReportDTO.LedgerSummaryRow(l.getId(), l.getAccountName(), l.getAccountType(),
                        l.getBalance()))
                .toList();

        return new ReportDTO.TrialBalanceResponse(
                company.getId(), assets, expenses, liabilities, equity, revenue, rows);
    }

    public ReportDTO.ProfitAndLossResponse getProfitAndLoss(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        List<Ledger> ledgers = ledgerRepository.findByCompanyIdOrderByIdAsc(company.getId());

        double revenue = sumByType(ledgers, AccountType.REVENUE);
        double expenses = sumByType(ledgers, AccountType.EXPENSE);
        return new ReportDTO.ProfitAndLossResponse(company.getId(), revenue, expenses, revenue - expenses);
    }

    public ReportDTO.BalanceSheetResponse getBalanceSheet(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        List<Ledger> ledgers = ledgerRepository.findByCompanyIdOrderByIdAsc(company.getId());

        double assets = sumByType(ledgers, AccountType.ASSET);
        double liabilities = sumByType(ledgers, AccountType.LIABILITY);
        double equity = sumByType(ledgers, AccountType.EQUITY);
        return new ReportDTO.BalanceSheetResponse(
                company.getId(), assets, liabilities, equity, liabilities + equity);
    }

    public ReportDTO.CashFlowResponse getCashFlow(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        List<Voucher> posted = voucherRepository.findByCompanyIdAndStatusOrderByTransactionDateDesc(
                company.getId(), VoucherStatus.POSTED);

        double receipts = sumVouchers(posted, VoucherType.RECEIPT);
        double payments = sumVouchers(posted, VoucherType.PAYMENT);
        double contra = sumVouchers(posted, VoucherType.CONTRA);
        return new ReportDTO.CashFlowResponse(company.getId(), receipts, payments, contra, receipts - payments);
    }

    public ReportDTO.InventorySummaryResponse getInventorySummary(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        List<Stock> items = stockRepository.findByCompanyIdOrderByIdAsc(company.getId());

        int lowStock = (int) items.stream()
                .filter(s -> s.getQuantity() != null && s.getReorderLevel() != null
                        && s.getQuantity() <= s.getReorderLevel())
                .count();

        double costVal = items.stream()
                .mapToDouble(s -> (s.getQuantity() != null ? s.getQuantity() : 0) * s.getPurchasePrice())
                .sum();

        double sellVal = items.stream()
                .mapToDouble(s -> (s.getQuantity() != null ? s.getQuantity() : 0) * s.getSellingPrice())
                .sum();

        return new ReportDTO.InventorySummaryResponse(company.getId(), items.size(), lowStock, costVal, sellVal);
    }

    public ReportDTO.GstSummaryResponse getGstSummary(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        List<Voucher> posted = voucherRepository.findByCompanyIdAndStatusOrderByTransactionDateDesc(
                company.getId(), VoucherStatus.POSTED);

        double salesTaxable = 0;
        double salesGst = 0;
        double purchaseTaxable = 0;
        double purchaseGst = 0;

        for (Voucher v : posted) {
            if (v.getStock() == null)
                continue;
            double rate = v.getStock().getGstRate() / 100.0;
            if (v.getVoucherType() == VoucherType.SALES) {
                salesTaxable += v.getAmount();
                salesGst += v.getAmount() * rate;
            } else if (v.getVoucherType() == VoucherType.PURCHASE) {
                purchaseTaxable += v.getAmount();
                purchaseGst += v.getAmount() * rate;
            }
        }

        return new ReportDTO.GstSummaryResponse(
                company.getId(), salesTaxable, salesGst, purchaseTaxable, purchaseGst);
    }

    private double sumByType(List<Ledger> ledgers, AccountType type) {
        return ledgers.stream()
                .filter(l -> l.getAccountType() == type)
                .mapToDouble(Ledger::getBalance)
                .sum();
    }

    private double sumVouchers(List<Voucher> vouchers, VoucherType type) {
        return vouchers.stream()
                .filter(v -> v.getVoucherType() == type)
                .mapToDouble(Voucher::getAmount)
                .sum();
    }

    private Company resolveCompany(long userId, Long requestedCompanyId) {
        if (requestedCompanyId != null) {
            return companyService.getOwnedCompanyEntity(userId, requestedCompanyId);
        }
        return companyService.getSelectedCompanyEntity(userId);
    }
}