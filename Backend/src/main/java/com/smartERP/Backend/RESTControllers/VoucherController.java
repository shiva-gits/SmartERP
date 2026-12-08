package com.smartERP.Backend.RESTControllers;

import com.smartERP.Backend.DTOs.VoucherDTO;
import com.smartERP.Backend.Services.VoucherService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<List<VoucherDTO.VoucherResponse>> getAllVouchers() {
        return ResponseEntity.ok(voucherService.getAllVouchers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VoucherDTO.VoucherResponse> getVoucherById(@PathVariable Long id) {
        return ResponseEntity.ok(voucherService.getVoucherById(id));
    }

    @PostMapping
    public ResponseEntity<VoucherDTO.VoucherResponse> createVoucher(
            @Valid @RequestBody VoucherDTO.VoucherRequest request) {
        return new ResponseEntity<>(voucherService.createVoucher(request), HttpStatus.CREATED);
    }
}