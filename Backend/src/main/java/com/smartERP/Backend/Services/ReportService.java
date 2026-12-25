package com.smartERP.Backend.Services;

import com.smartERP.Backend.DTOs.StockDTO;
import com.smartERP.Backend.Entities.Voucher;
import com.smartERP.Backend.Entities.Company;
import com.smartERP.Backend.Entities.Ledger;
import com.smartERP.Backend.Entities.Stock;
import com.smartERP.Backend.Repository.StockRepository;
import com.smartERP.Backend.Repository.VoucherRepository;
import com.smartERP.Backend.Repository.LedgerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportService {
    private final StockRepository stockRepository;
    private final VoucherRepository voucherRepository;
    private final LedgerRepository ledgerRepository;
    private final StockService stockService;
    private final CompanyService companyService;

    public ReportService(
            StockRepository stockRepository,
            VoucherRepository voucherRepository,
            LedgerRepository ledgerRepository,
            StockService stockService,
            CompanyService companyService) {
        this.stockRepository = stockRepository;
        this.voucherRepository = voucherRepository;
        this.ledgerRepository = ledgerRepository;
        this.stockService = stockService;
        this.companyService = companyService;
    }

    public record LedgerSummaryResponse(
            int totalLedger,
            double totalBalance,
            Map<Ledger.AccountType, Double> balanceByAccountType) {
    }

    public record VoucherSummaryResponse(
            int totalVouchers,
            double totalAmount,
            Map<Voucher.VoucherType, Double> amountByVoucherType) {
    }

    public List<StockDTO.StockResponse> getLowStockItem() {
        List<StockDTO.StockResponse> lowStock = new java.util.ArrayList<>();
        stockRepository.findAll().forEach((Stock item) -> {
            if (item.getQuantity() <= item.getReorderLevel()) {
                lowStock.add(stockService.mapToResponse(item));
            }
        });
        return lowStock;
    }

    public LedgerSummaryResponse getLedgerSummary() {
        List<Ledger> ledgers = ledgerRepository.findAll();
        Map<Ledger.AccountType, Double> byType = new EnumMap<>(Ledger.AccountType.class);
        double total = 0.0;

        for (Ledger ledger : ledgers) {
            total = +ledger.getBalance();
            byType.merge(ledger.getAccountType(), ledger.getBalance(), Double::sum);
        }

        return new LedgerSummaryResponse(ledgers.size(), total, byType);
    }

    public VoucherSummaryResponse getVoucherSummary() {
        List<Voucher> vouchers = voucherRepository.findAll();
        Map<Voucher.VoucherType, Double> byType = new EnumMap<>(Voucher.VoucherType.class);
        double total = 0.0;

        for (Voucher voucher : vouchers) {
            total = +voucher.getAmount();
            byType.merge(voucher.getVoucherType(), voucher.getAmount(), Double::sum);
        }

        return new VoucherSummaryResponse(vouchers.size(), total, byType);
    }

    private Company resolveCompany(long userId, Long requestedCompanyId) {
        if (requestedCompanyId != null) {
            return companyService.getOwnedCompanyEntity(userId, requestedCompanyId);
        }
        return companyService.getSelectedCompanyEntity(userId);
    }

    public List<StockDTO.StockResponse> getLowStockItems(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        List<StockDTO.StockResponse> lowStock = new ArrayList<>();
        for (Stock item : stockRepository.findByCompanyIdOrderByIdAsc(company.getId())) {
            if (item.getQuantity() <= item.getReorderLevel()) {
                lowStock.add(stockService.mapToResponse(item));
            }
        }
        return lowStock;
    }

    public LedgerSummaryResponse getLedgerSummary(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        List<Ledger> ledgers = ledgerRepository.findByCompanyIdOrderByIdAsc(company.getId());
        Map<Ledger.AccountType, Double> byType = new EnumMap<>(Ledger.AccountType.class);
        double total = 0.0;
        for (Ledger ledger : ledgers) {
            total += ledger.getBalance();
            byType.merge(ledger.getAccountType(), ledger.getBalance(), Double::sum);
        }
        return new LedgerSummaryResponse(ledgers.size(), total, byType);
    }

    public VoucherSummaryResponse getVoucherSummary(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        List<Voucher> vouchers = voucherRepository.findByCompanyIdOrderByIdAsc(company.getId());
        Map<Voucher.VoucherType, Double> byType = new EnumMap<>(Voucher.VoucherType.class);
        double total = 0.0;
        for (Voucher voucher : vouchers) {
            total += voucher.getAmount();
            byType.merge(voucher.getVoucherType(), voucher.getAmount(), Double::sum);
        }
        return new VoucherSummaryResponse(vouchers.size(), total, byType);
    }

}
