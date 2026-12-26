package com.smartERP.Backend.Services;

import com.smartERP.Backend.DTOs.LedgerDTO;
import com.smartERP.Backend.Entities.Company;
import com.smartERP.Backend.Entities.Ledger;
import com.smartERP.Backend.Exceptions.ResourceNotFoundException;
import com.smartERP.Backend.Repository.LedgerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LedgerService {

    private final LedgerRepository ledgerRepository;
    private final CompanyService companyService;

    public LedgerService(LedgerRepository ledgerRepository, CompanyService companyService) {
        this.ledgerRepository = ledgerRepository;
        this.companyService = companyService;
    }

    @Transactional(readOnly = true)
    public List<LedgerDTO.LedgerResponse> getAllLedgers(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        return ledgerRepository.findByCompanyIdOrderByIdAsc(company.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LedgerDTO.LedgerResponse getLedgerById(long userId, Long id, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        Ledger ledger = ledgerRepository.findByIdAndCompanyId(id, company.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No Ledger is present with the Id: " + id));
        return mapToResponse(ledger);
    }

    public LedgerDTO.LedgerResponse createLedger(long userId, Long companyId, LedgerDTO.LedgerRequest request) {
        Company company = resolveCompany(userId, companyId);
        String normalizedName = request.accountName().trim();

        if (ledgerRepository.existsByCompanyIdAndAccountNameIgnoreCase(company.getId(), normalizedName)) {
            throw new IllegalArgumentException("Ledger already exists under the name: " + normalizedName);
        }

        Ledger ledger = Ledger.builder()
                .company(company)
                .accountName(normalizedName)
                .accountType(request.accountType())
                .balance(request.balance())
                .build();

        return mapToResponse(ledgerRepository.save(ledger));
    }

    public LedgerDTO.LedgerResponse updateLedger(
            long userId, Long id, Long companyId, LedgerDTO.LedgerRequest request) {
        Company company = resolveCompany(userId, companyId);
        Ledger ledger = ledgerRepository.findByIdAndCompanyId(id, company.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No Ledger is present with the Id: " + id));

        String normalizedName = request.accountName().trim();
        if (ledgerRepository.existsDuplicateAccountNameInCompany(company.getId(), normalizedName, id)) {
            throw new IllegalArgumentException("Ledger already exists under the name: " + normalizedName);
        }

        ledger.setAccountName(normalizedName);
        ledger.setAccountType(request.accountType());
        ledger.setBalance(request.balance());

        return mapToResponse(ledgerRepository.save(ledger));
    }

    public void deleteLedger(long userId, Long id, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        Ledger ledger = ledgerRepository.findByIdAndCompanyId(id, company.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No Ledger is present with the Id: " + id));
        ledgerRepository.delete(ledger);
    }

    @Transactional(readOnly = true)
    public Ledger getOwnedLedgerEntity(long userId, Long id, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        return ledgerRepository.findByIdAndCompanyId(id, company.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No Ledger is present with the Id: " + id));
    }

    public LedgerDTO.LedgerResponse mapToResponse(Ledger ledger) {
        return new LedgerDTO.LedgerResponse(
                ledger.getId(),
                ledger.getCompany().getId(),
                ledger.getAccountName(),
                ledger.getAccountType(),
                ledger.getBalance());
    }

    private Company resolveCompany(long userId, Long requestedCompanyId) {
        if (requestedCompanyId != null) {
            return companyService.getOwnedCompanyEntity(userId, requestedCompanyId);
        }
        return companyService.getSelectedCompanyEntity(userId);
    }
}