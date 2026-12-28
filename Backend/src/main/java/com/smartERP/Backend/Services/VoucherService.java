package com.smartERP.Backend.Services;

import com.smartERP.Backend.DTOs.VoucherDTO;
import com.smartERP.Backend.Entities.*;
import com.smartERP.Backend.Entities.Ledger.AccountType;
import com.smartERP.Backend.Entities.Voucher.VoucherStatus;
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
        Ledger contraLedger = null;

        String voucherNumber = resolveVoucherNumber(request.voucherNumber(), request.voucherType());
        if (voucherRepository.existsByCompanyIdAndVoucherNumber(targetCompanyId, voucherNumber)) {
            throw new IllegalArgumentException("Voucher already exists with number: " + voucherNumber);
        }

        Stock stock = null;
        Integer qty = request.quantity();
        Double effectiveRate = request.rate();
        double finalAmount = 0;

        switch (request.voucherType()) {
            case PAYMENT -> {
                finalAmount = requirePositiveAmount(request.amount(), "PAYMENT");
                // Cash/bank outflow reduces debit-normal balance (or increases credit-normal
                // liability)
                applySignedDelta(ledger, -finalAmount);
            }
            case RECEIPT -> {
                finalAmount = requirePositiveAmount(request.amount(), "RECEIPT");
                applySignedDelta(ledger, finalAmount);
            }
            case JOURNAL -> {
                finalAmount = requirePositiveAmount(request.amount(), "JOURNAL");
                applySignedDelta(ledger, finalAmount);
            }
            case CONTRA -> {
                if (request.contraLedgerId() == null) {
                    throw new IllegalArgumentException("contraLedgerId is required for CONTRA voucher.");
                }
                if (request.contraLedgerId().equals(ledger.getId())) {
                    throw new IllegalArgumentException("Source and contra ledgers must be different.");
                }
                contraLedger = ledgerService.getOwnedLedgerEntity(userId, request.contraLedgerId(), targetCompanyId);
                finalAmount = requirePositiveAmount(request.amount(), "CONTRA");
                applySignedDelta(ledger, -finalAmount);
                applySignedDelta(contraLedger, finalAmount);
                ledgerRepository.save(contraLedger);
            }
            case SALES -> {
                requireStockAndQty(request.stockId(), qty, "SALES");
                stock = stockService.getOwnedStockEntity(userId, request.stockId(), targetCompanyId);
                stockService.adjustQuantity(userId, stock.getId(), targetCompanyId, -qty);
                stock = stockService.getOwnedStockEntity(userId, stock.getId(), targetCompanyId);

                effectiveRate = (effectiveRate != null) ? effectiveRate : stock.getSellingPrice();
                finalAmount = resolveAmountFromRate(request.amount(), effectiveRate, qty);
                applySignedDelta(ledger, finalAmount);
            }
            case PURCHASE -> {
                requireStockAndQty(request.stockId(), qty, "PURCHASE");
                stock = stockService.getOwnedStockEntity(userId, request.stockId(), targetCompanyId);
                stockService.adjustQuantity(userId, stock.getId(), targetCompanyId, qty);
                stock = stockService.getOwnedStockEntity(userId, stock.getId(), targetCompanyId);

                effectiveRate = (effectiveRate != null) ? effectiveRate : stock.getPurchasePrice();
                finalAmount = resolveAmountFromRate(request.amount(), effectiveRate, qty);
                applySignedDelta(ledger, finalAmount);
            }
            case CREDIT_NOTE -> {
                // Sales return: stock comes back in, ledger balance decreases
                requireStockAndQty(request.stockId(), qty, "CREDIT_NOTE");
                stock = stockService.getOwnedStockEntity(userId, request.stockId(), targetCompanyId);
                stockService.adjustQuantity(userId, stock.getId(), targetCompanyId, qty);
                stock = stockService.getOwnedStockEntity(userId, stock.getId(), targetCompanyId);

                effectiveRate = (effectiveRate != null) ? effectiveRate : stock.getSellingPrice();
                finalAmount = resolveAmountFromRate(request.amount(), effectiveRate, qty);
                applySignedDelta(ledger, -finalAmount);
            }
            case DEBIT_NOTE -> {
                // Purchase return: stock goes out, ledger balance decreases
                requireStockAndQty(request.stockId(), qty, "DEBIT_NOTE");
                stock = stockService.getOwnedStockEntity(userId, request.stockId(), targetCompanyId);
                stockService.adjustQuantity(userId, stock.getId(), targetCompanyId, -qty);
                stock = stockService.getOwnedStockEntity(userId, stock.getId(), targetCompanyId);

                effectiveRate = (effectiveRate != null) ? effectiveRate : stock.getPurchasePrice();
                finalAmount = resolveAmountFromRate(request.amount(), effectiveRate, qty);
                applySignedDelta(ledger, -finalAmount);
            }
        }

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
                .status(VoucherStatus.POSTED)
                .amount(finalAmount)
                .transactionDate(txnDate)
                .description(cleanDescription)
                .ledger(ledger)
                .contraLedger(contraLedger)
                .stock(stock)
                .quantity(qty)
                .rate(effectiveRate)
                .build();

        return mapToResponse(voucherRepository.save(voucher));
    }

    public VoucherDTO.VoucherResponse cancelVoucher(long userId, Long id, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        Long targetCompanyId = company.getId();

        Voucher voucher = voucherRepository.findByIdAndCompanyId(id, targetCompanyId)
                .orElseThrow(() -> new ResourceNotFoundException("No Voucher is present with the Id: " + id));

        if (voucher.getStatus() == VoucherStatus.CANCELLED) {
            throw new IllegalStateException("Voucher is already cancelled: " + voucher.getVoucherNumber());
        }

        double amt = voucher.getAmount();
        Ledger ledger = voucher.getLedger();

        switch (voucher.getVoucherType()) {
            case PAYMENT -> applySignedDelta(ledger, amt);
            case RECEIPT, JOURNAL -> applySignedDelta(ledger, -amt);
            case CONTRA -> {
                applySignedDelta(ledger, amt);
                if (voucher.getContraLedger() != null) {
                    applySignedDelta(voucher.getContraLedger(), -amt);
                    ledgerRepository.save(voucher.getContraLedger());
                }
            }
            case SALES -> {
                applySignedDelta(ledger, -amt);
                if (voucher.getStock() != null && voucher.getQuantity() != null) {
                    stockService.adjustQuantity(userId, voucher.getStock().getId(), targetCompanyId,
                            voucher.getQuantity());
                }
            }
            case PURCHASE -> {
                applySignedDelta(ledger, -amt);
                if (voucher.getStock() != null && voucher.getQuantity() != null) {
                    stockService.adjustQuantity(userId, voucher.getStock().getId(), targetCompanyId,
                            -voucher.getQuantity());
                }
            }
            case CREDIT_NOTE -> {
                applySignedDelta(ledger, amt);
                if (voucher.getStock() != null && voucher.getQuantity() != null) {
                    stockService.adjustQuantity(userId, voucher.getStock().getId(), targetCompanyId,
                            -voucher.getQuantity());
                }
            }
            case DEBIT_NOTE -> {
                applySignedDelta(ledger, amt);
                if (voucher.getStock() != null && voucher.getQuantity() != null) {
                    stockService.adjustQuantity(userId, voucher.getStock().getId(), targetCompanyId,
                            voucher.getQuantity());
                }
            }
        }

        ledgerRepository.save(ledger);
        voucher.setStatus(VoucherStatus.CANCELLED);
        return mapToResponse(voucherRepository.save(voucher));
    }

    private void applySignedDelta(Ledger ledger, double signedAmount) {
        boolean isDebitNormal = ledger.getAccountType() == AccountType.ASSET
                || ledger.getAccountType() == AccountType.EXPENSE;
        double delta = isDebitNormal ? signedAmount : -signedAmount;
        ledger.setBalance(ledger.getBalance() + delta);
    }

    private double requirePositiveAmount(Double amount, String type) {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Amount greater than zero is required for " + type + " voucher.");
        }
        return amount;
    }

    private void requireStockAndQty(Long stockId, Integer qty, String type) {
        if (stockId == null || qty == null || qty <= 0) {
            throw new IllegalArgumentException("Stock ID and positive quantity are required for " + type + " voucher.");
        }
    }

    private double resolveAmountFromRate(Double requestedAmount, double rate, int qty) {
        if (requestedAmount != null && requestedAmount > 0) {
            return requestedAmount;
        }
        return rate * qty;
    }

    public VoucherDTO.VoucherResponse mapToResponse(Voucher voucher) {
        Stock voucherStock = voucher.getStock();
        Ledger contra = voucher.getContraLedger();
        return VoucherDTO.VoucherResponse.builder()
                .id(voucher.getId())
                .companyId(voucher.getCompany().getId())
                .voucherNumber(voucher.getVoucherNumber())
                .voucherType(voucher.getVoucherType())
                .status(voucher.getStatus())
                .ledgerId(voucher.getLedger().getId())
                .ledgerAccountName(voucher.getLedger().getAccountName())
                .contraLedgerId(contra != null ? contra.getId() : null)
                .contraLedgerAccountName(contra != null ? contra.getAccountName() : null)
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
            case CONTRA -> "CNT";
            case SALES -> "SAL";
            case PURCHASE -> "PUR";
            case CREDIT_NOTE -> "CRN";
            case DEBIT_NOTE -> "DBN";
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