package com.smartERP.Backend.Services;

import com.smartERP.Backend.DTOs.VoucherDTO;
import com.smartERP.Backend.Entities.Company;
import com.smartERP.Backend.Entities.Ledger;
import com.smartERP.Backend.Entities.Stock;
import com.smartERP.Backend.Entities.Voucher;
import com.smartERP.Backend.Entities.Voucher.VoucherType;
import com.smartERP.Backend.Exceptions.ResourceNotFoundException;
import com.smartERP.Backend.Repository.LedgerRepository;
import com.smartERP.Backend.Repository.VoucherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class VoucherService {

    private final VoucherRepository voucherRepository;
    private final LedgerService ledgerService;
    private final LedgerRepository ledgerRepository;
    private final StockService stockService;
    private final CompanyService companyService;

    public VoucherService(
            VoucherRepository voucherRepository,
            LedgerService ledgerService,
            LedgerRepository ledgerRepository,
            StockService stockService,
            CompanyService companyService) {
        this.voucherRepository = voucherRepository;
        this.ledgerService = ledgerService;
        this.ledgerRepository = ledgerRepository;
        this.stockService = stockService;
        this.companyService = companyService;
    }

    @Transactional(readOnly = true)
    public List<VoucherDTO.VoucherResponse> getAllVouchers(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        return voucherRepository.findByCompanyIdOrderByIdAsc(company.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VoucherDTO.VoucherResponse getVoucherById(long userId, Long id, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        Voucher voucher = voucherRepository.findByIdAndCompanyId(id, company.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No Voucher is present with the Id: " + id));
        return mapToResponse(voucher);
    }

    public VoucherDTO.VoucherResponse createVoucher(long userId, Long companyId, VoucherDTO.VoucherRequest request) {
        Company company = resolveCompany(userId, companyId);
        Long targetCompanyId = company.getId();

        Ledger ledger = ledgerService.getOwnedLedgerEntity(userId, request.ledgerId(), targetCompanyId);

        String voucherNumber = resolveVoucherNumber(request.voucherNumber(), request.voucherType());
        if (voucherRepository.existsByCompanyIdAndVoucherNumber(targetCompanyId, voucherNumber)) {
            throw new IllegalArgumentException("Voucher already exists with number: " + voucherNumber);
        }

        Stock stock = null;
        Integer qty = request.quantity();
        Double effectiveRate = request.rate();
        double finalAmount;
        double updatedBalance;

        switch (request.voucherType()) {
            case PAYMENT -> {
                if (request.amount() == null || request.amount() <= 0) {
                    throw new IllegalArgumentException("Amount greater than zero is required for PAYMENT voucher.");
                }
                finalAmount = request.amount();
                updatedBalance = ledger.getBalance() - finalAmount;
            }
            case RECEIPT -> {
                if (request.amount() == null || request.amount() <= 0) {
                    throw new IllegalArgumentException("Amount greater than zero is required for RECEIPT voucher.");
                }
                finalAmount = request.amount();
                updatedBalance = ledger.getBalance() + finalAmount;
            }
            case JOURNAL -> {
                if (request.amount() == null || request.amount() <= 0) {
                    throw new IllegalArgumentException("Amount greater than zero is required for JOURNAL voucher.");
                }
                finalAmount = request.amount();
                updatedBalance = ledger.getBalance() + finalAmount;
            }
            case SALES -> {
                if (request.stockId() == null || qty == null || qty <= 0) {
                    throw new IllegalArgumentException(
                            "Stock ID and positive quantity are required for SALES voucher.");
                }
                stock = stockService.getOwnedStockEntity(userId, request.stockId(), targetCompanyId);
                stockService.adjustQuantity(userId, stock.getId(), targetCompanyId, -qty);
                stock = stockService.getOwnedStockEntity(userId, stock.getId(), targetCompanyId);

                effectiveRate = (effectiveRate != null) ? effectiveRate : stock.getSellingPrice();
                finalAmount = (request.amount() != null && request.amount() > 0)
                        ? request.amount()
                        : effectiveRate * qty;
                updatedBalance = ledger.getBalance() + finalAmount;
            }
            case PURCHASE -> {
                if (request.stockId() == null || qty == null || qty <= 0) {
                    throw new IllegalArgumentException(
                            "Stock ID and positive quantity are required for PURCHASE voucher.");
                }
                stock = stockService.getOwnedStockEntity(userId, request.stockId(), targetCompanyId);
                stockService.adjustQuantity(userId, stock.getId(), targetCompanyId, qty);
                stock = stockService.getOwnedStockEntity(userId, stock.getId(), targetCompanyId);

                effectiveRate = (effectiveRate != null) ? effectiveRate : stock.getPurchasePrice();
                finalAmount = (request.amount() != null && request.amount() > 0)
                        ? request.amount()
                        : effectiveRate * qty;
                updatedBalance = ledger.getBalance() + finalAmount;
            }
            default -> throw new IllegalArgumentException("Unsupported voucher type: " + request.voucherType());
        }

        ledger.setBalance(updatedBalance);
        ledgerRepository.save(ledger);

        LocalDateTime txnDate = (request.transactionDate() != null)
                ? request.transactionDate()
                : LocalDateTime.now();

        String cleanDescription = (request.description() != null && !request.description().isBlank())
                ? request.description().trim()
                : null;

        Voucher voucher = Voucher.builder()
                .company(company)
                .voucherNumber(voucherNumber)
                .voucherType(request.voucherType())
                .amount(finalAmount)
                .transactionDate(txnDate)
                .description(cleanDescription)
                .ledger(ledger)
                .stock(stock)
                .quantity(qty)
                .rate(effectiveRate)
                .build();

        return mapToResponse(voucherRepository.save(voucher));
    }

    public VoucherDTO.VoucherResponse mapToResponse(Voucher voucher) {
        Stock voucherStock = voucher.getStock();
        return VoucherDTO.VoucherResponse.builder()
                .id(voucher.getId())
                .companyId(voucher.getCompany().getId())
                .voucherNumber(voucher.getVoucherNumber())
                .voucherType(voucher.getVoucherType())
                .ledgerId(voucher.getLedger().getId())
                .ledgerAccountName(voucher.getLedger().getAccountName())
                .stockId(voucherStock != null ? voucherStock.getId() : null)
                .stockItemName(voucherStock != null ? voucherStock.getItemName() : null)
                .quantity(voucher.getQuantity())
                .rate(voucher.getRate())
                .updatedStockQuantity(voucherStock != null ? voucherStock.getQuantity() : null)
                .amount(voucher.getAmount())
                .updatedLedgerBalance(voucher.getLedger().getBalance())
                .transactionDate(voucher.getTransactionDate())
                .description(voucher.getDescription())
                .build();
    }

    private String resolveVoucherNumber(String providedNumber, VoucherType type) {
        if (providedNumber != null && !providedNumber.isBlank()) {
            return providedNumber.trim();
        }
        String prefix = switch (type) {
            case PAYMENT -> "PAY";
            case RECEIPT -> "RCP";
            case JOURNAL -> "JRN";
            case SALES -> "SAL";
            case PURCHASE -> "PUR";
        };
        String shortId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return prefix + "-" + shortId;
    }

    private Company resolveCompany(long userId, Long requestedCompanyId) {
        if (requestedCompanyId != null) {
            return companyService.getOwnedCompanyEntity(userId, requestedCompanyId);
        }
        return companyService.getSelectedCompanyEntity(userId);
    }
}