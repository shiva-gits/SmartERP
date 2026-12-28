package com.smartERP.Backend.RESTControllers;

import com.smartERP.Backend.DTOs.VoucherDTO;
import com.smartERP.Backend.Entities.User;
import com.smartERP.Backend.Services.VoucherService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vouchers")
public class VoucherController {

    private final VoucherService voucherService;

    public VoucherController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @GetMapping
    public ResponseEntity<List<VoucherDTO.VoucherResponse>> getAllVouchers(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(voucherService.getAllVouchers(user.getId(), companyId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VoucherDTO.VoucherResponse> getVoucherById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(voucherService.getVoucherById(user.getId(), id, companyId));
    }

    @PostMapping
    public ResponseEntity<VoucherDTO.VoucherResponse> createVoucher(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId,
            @Valid @RequestBody VoucherDTO.VoucherRequest request) {
        return new ResponseEntity<>(
                voucherService.createVoucher(user.getId(), companyId, request),
                HttpStatus.CREATED);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<VoucherDTO.VoucherResponse> cancelVoucher(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(voucherService.cancelVoucher(user.getId(), id, companyId));
    }
}