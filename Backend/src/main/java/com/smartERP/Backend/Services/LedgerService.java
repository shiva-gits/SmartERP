package com.smartERP.Backend.Services;

import com.smartERP.Backend.Entities.Ledger;
import com.smartERP.Backend.Entities.Company;
import com.smartERP.Backend.DTOs.LedgerDTO;
import com.smartERP.Backend.Repository.LedgerRepository;
import com.smartERP.Backend.Exceptions.ResourceNotFoundException;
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
    public LedgerDTO.LedgerResponse getLedgerById(Long id) {
        return mapToResponse(getLedgerEntity(id));
    }

    public LedgerDTO.LedgerResponse createLedger(LedgerDTO.LedgerRequest ledgerRequest) {
        String normalizedName = ledgerRequest.accountName().trim();
        if (ledgerRepository.existsByAccountName(normalizedName)) {
            throw new IllegalArgumentException("Ledger already exists under the name: " + normalizedName);
        }
        Ledger ledger = Ledger.builder()
                .accountName(normalizedName)
                .accountType(ledgerRequest.accountType())
                .balance(ledgerRequest.balance())
                .build();

        return mapToResponse(ledgerRepository.save(ledger));
    }

    public LedgerDTO.LedgerResponse updateLedger(Long id, LedgerDTO.LedgerRequest ledgerRequest, Long userId,
            Long companyId) {
        Ledger ledger = getLedgerEntity(id);
        String normalizedName = ledgerRequest.accountName().trim();
        Company company = resolveCompany(userId, companyId);

        if (ledgerRepository.existsDuplicateAccountNameInCompany(id, normalizedName, company.getId())) {
            throw new IllegalArgumentException("Ledger already exists under the name: " + normalizedName);
        }

        ledger.setAccountName(normalizedName);
        ledger.setAccountType(ledgerRequest.accountType());
        ledger.setBalance(ledgerRequest.balance());

        return mapToResponse(ledgerRepository.save(ledger));
    }

    public void deleteLedger(Long id) {
        Ledger ledger = getLedgerEntity(id);
        ledgerRepository.delete(ledger);
    }

    @Transactional(readOnly = true)
    public Ledger getLedgerEntity(Long id) {
        return ledgerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No Ledger is present with the Id: " + id));
    }

    public LedgerDTO.LedgerResponse mapToResponse(Ledger ledger) {
        return new LedgerDTO.LedgerResponse(
                ledger.getId(),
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
