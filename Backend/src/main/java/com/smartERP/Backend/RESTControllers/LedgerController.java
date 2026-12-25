package com.smartERP.Backend.RESTControllers;

import com.smartERP.Backend.DTOs.LedgerDTO;
import com.smartERP.Backend.Entities.User;
import com.smartERP.Backend.Services.LedgerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.List;

@RestController
@RequestMapping("/api/ledgers")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<LedgerDTO.LedgerResponse> getLedgerByID(@PathVariable Long id) {
        return ResponseEntity.ok(ledgerService.getLedgerById(id));
    }

    @GetMapping
    public ResponseEntity<List<LedgerDTO.LedgerResponse>> list(@AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(ledgerService.getAllLedgers(user.getId(), companyId));
    }

    @PostMapping
    public ResponseEntity<LedgerDTO.LedgerResponse> createLedger(@Valid @RequestBody LedgerDTO.LedgerRequest request) {
        return new ResponseEntity<>(ledgerService.createLedger(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LedgerDTO.LedgerResponse> updateLEdger(@PathVariable Long id,
            @Valid @RequestBody LedgerDTO.LedgerRequest request, @RequestParam Long userId,
            @RequestParam Long companyId) {
        return ResponseEntity.ok(ledgerService.updateLedger(id, request, userId, companyId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLedger(@PathVariable Long id) {
        ledgerService.deleteLedger(id);
        return ResponseEntity.noContent().build();
    }
}
