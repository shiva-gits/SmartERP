package com.smartERP.Backend.Services;

import com.smartERP.Backend.Entities.Company;
import com.smartERP.Backend.DTOs.CompanyDTO;
import com.smartERP.Backend.Repository.ComapanyRepository;
import com.smartERP.Backend.Exceptions.ResourceNotFoundException;
import com.smartERP.Backend.Entities.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CompanyService {

    public static final int MAX_COMPANIES_PER_USER = 5;

    private final ComapanyRepository comapanyRepository;
    private final AuthService authService;

    public CompanyService(ComapanyRepository comapanyRepository, AuthService authService) {
        this.comapanyRepository = comapanyRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public List<CompanyDTO.CompanyResponse> listCompanies(long ownerId) {
        authService.getUserEntity(ownerId);
        return comapanyRepository.findByOwnerIdOrderByIdAsc(ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CompanyDTO.CompanyResponse createCompany(long ownerId, CompanyDTO.CompanyRequest request) {
        User owner = authService.getUserEntity(ownerId);

        long currentCount = comapanyRepository.countByOwnerId(ownerId);
        if (currentCount >= MAX_COMPANIES_PER_USER) {
            throw new IllegalArgumentException(
                    "Maximum limit of " + MAX_COMPANIES_PER_USER + "companies reached for this account.");
        }

        String cleanName = request.name().trim();
        if (comapanyRepository.existsByOwnerIdAndNameIgnoreCase(ownerId, cleanName)) {
            throw new IllegalArgumentException("A Company with this name already exists: " + cleanName);
        }

        boolean makeSelected = currentCount == 0;

        Company company = Company.builder()
                .owner(owner)
                .name(cleanName)
                .gstNumber(request.gstNumber().trim())
                .financialYear(request.financialYear().trim())
                .address(request.address().trim())
                .state(request.state().trim())
                .contactInfo(request.contactInfo().trim())
                .selected(makeSelected)
                .build();

        return toResponse(comapanyRepository.save(company));
    }

    public CompanyDTO.CompanyResponse alterCompany(long ownerId, long companyId, CompanyDTO.CompanyRequest request) {
        Company company = getOwnedCompanyEntity(ownerId, companyId);

        String cleanName = request.name().trim();
        if (comapanyRepository.existsByOwnerIdAndNameIgnoreCaseAndIdNot(companyId, ownerId, cleanName)) {
            throw new IllegalArgumentException("A Company with this name already exists: " + cleanName);
        }

        company.setName(cleanName);
        company.setGstNumber(normalizeNullable(request.gstNumber().trim()));
        company.setFinancialYear(request.financialYear().trim());
        company.setAddress(request.address().trim());
        company.setState(request.state().trim());
        company.setContactInfo(request.contactInfo().trim());

        return toResponse(comapanyRepository.save(company));
    }

    public CompanyDTO.CompanyResponse selectCompany(long ownerId, long companyId) {
        Company target = getOwnedCompanyEntity(ownerId, companyId);
        List<Company> allUserCompanies = comapanyRepository.findByOwnerIdOrderByIdAsc(ownerId);

        for (Company c : allUserCompanies) {
            c.setSelected(c.getId() == target.getId());
        }
        comapanyRepository.saveAll(allUserCompanies);

        return toResponse(target);
    }

    public void deleteCompany(long ownerId, long companyId) {
        Company target = getOwnedCompanyEntity(ownerId, companyId);
        boolean wasSelected = target.isSelected();

        comapanyRepository.delete(target);

        if (wasSelected) {
            List<Company> remaining = comapanyRepository.findByOwnerIdOrderByIdAsc(ownerId);
            if (!remaining.isEmpty()) {
                remaining.get(0).setSelected(true);
                comapanyRepository.save(remaining.get(0));
            }
        }
    }

    @Transactional(readOnly = true)
    public Company getOwnedCompanyEntity(long ownerId, long companyId) {
        return comapanyRepository.findByIdAndOwnerId(companyId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with the ID: " + companyId));

    }

    @Transactional(readOnly = true)
    public Company getSelectedCompanyEntity(long ownerId) {
        return comapanyRepository.findFirstByOwnerIdAndSelectedTrue(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("No Company selected. please select a company first."));

    }

    private String normalizeNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toUpperCase();
    }

    private CompanyDTO.CompanyResponse toResponse(Company c) {
        return new CompanyDTO.CompanyResponse(
                c.getId(),
                c.getOwner().getId(),
                c.getName(),
                c.getGstNumber(),
                c.getFinancialYear(),
                c.getAddress(),
                c.getState(),
                c.getContactInfo(),
                c.isSelected(),
                c.getCreatedAt(),
                c.getUpdatedAt());
    }
}
