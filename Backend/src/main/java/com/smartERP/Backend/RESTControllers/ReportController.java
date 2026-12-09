package com.smartERP.Backend.RESTControllers;

import com.smartERP.Backend.DTOs.LedgerDTO;
import com.smartERP.Backend.DTOs.StockDTO;
import com.smartERP.Backend.Services.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<StockDTO.StockResponse>> getLowStockReport() {
        return ResponseEntity.ok(reportService.getLowStockItem());
    }

    @GetMapping("/ledgers")
    public ResponseEntity<ReportService.LedgerSummaryResponse> getLedgerSummaryReport() {
        return ResponseEntity.ok(reportService.getLedgerSummary());
    }

    @GetMapping("/vouchers")
    public ResponseEntity<ReportService.VoucherSummaryResponse> getVoucherSummaryReport() {
        return ResponseEntity.ok(reportService.getVoucherSummary());
    }
}
