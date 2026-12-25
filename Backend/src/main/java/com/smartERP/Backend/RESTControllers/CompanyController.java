package com.smartERP.Backend.RESTControllers;

import com.smartERP.Backend.Entities.User;
import com.smartERP.Backend.DTOs.CompanyDTO;
import com.smartERP.Backend.Services.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public ResponseEntity<List<CompanyDTO.CompanyResponse>> List(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(companyService.listCompanies(user.getId()));
    }

    @PostMapping
    public ResponseEntity<CompanyDTO.CompanyResponse> create(@AuthenticationPrincipal User user,
            @Valid @RequestBody CompanyDTO.CompanyRequest request) {
        return new ResponseEntity<>(companyService.createCompany(user.getId(), request), HttpStatus.CREATED);
    }

    @PutMapping("/{companyId}")
    public ResponseEntity<CompanyDTO.CompanyResponse> alter(@AuthenticationPrincipal User user,
            @PathVariable long companyId, @Valid @RequestBody CompanyDTO.CompanyRequest request) {
        return ResponseEntity.ok(companyService.alterCompany(user.getId(), companyId, request));
    }

    @PostMapping("/{companyId}/select")
    public ResponseEntity<CompanyDTO.CompanyResponse> select(@AuthenticationPrincipal User user,
            @PathVariable long companyId) {
        return ResponseEntity.ok(companyService.selectCompany(user.getId(), companyId));
    }

    @DeleteMapping("/{companyId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal User user, @PathVariable long companyId) {
        companyService.deleteCompany(user.getId(), companyId);
        return ResponseEntity.noContent().build();
    }
}
