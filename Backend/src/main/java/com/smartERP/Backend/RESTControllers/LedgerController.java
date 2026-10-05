package com.smartERP.Backend.RESTControllers;

import com.smartERP.Backend.DTOs.LedgerDTO;
import com.smartERP.Backend.Services.LedgerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<List<LedgerDTO.LedgerResponse>> getAllLedgers() {
        return ResponseEntity.ok(ledgerService.getAllLedgers());
    }

    @PostMapping
    public ResponseEntity<LedgerDTO.LedgerResponse> createLedger(@Valid @RequestBody LedgerDTO.LedgerRequest request) {
        return new ResponseEntity<>(ledgerService.createLedger(request), HttpStatus.CREATED);
    }
}
