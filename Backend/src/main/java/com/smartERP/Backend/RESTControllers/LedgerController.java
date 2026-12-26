package com.smartERP.Backend.RESTControllers;

import com.smartERP.Backend.DTOs.LedgerDTO;
import com.smartERP.Backend.Entities.User;
import com.smartERP.Backend.Services.LedgerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ledgers")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping
    public ResponseEntity<List<LedgerDTO.LedgerResponse>> list(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(ledgerService.getAllLedgers(user.getId(), companyId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LedgerDTO.LedgerResponse> getById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(ledgerService.getLedgerById(user.getId(), id, companyId));
    }

    @PostMapping
    public ResponseEntity<LedgerDTO.LedgerResponse> create(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId,
            @Valid @RequestBody LedgerDTO.LedgerRequest request) {
        return new ResponseEntity<>(
                ledgerService.createLedger(user.getId(), companyId, request),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LedgerDTO.LedgerResponse> update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestParam(required = false) Long companyId,
            @Valid @RequestBody LedgerDTO.LedgerRequest request) {
        return ResponseEntity.ok(ledgerService.updateLedger(user.getId(), id, companyId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestParam(required = false) Long companyId) {
        ledgerService.deleteLedger(user.getId(), id, companyId);
        return ResponseEntity.noContent().build();
    }
}