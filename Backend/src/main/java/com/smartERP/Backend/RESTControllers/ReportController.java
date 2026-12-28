package com.smartERP.Backend.RESTControllers;

import com.smartERP.Backend.DTOs.ReportDTO;
import com.smartERP.Backend.Entities.User;
import com.smartERP.Backend.Services.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/trial-balance")
    public ResponseEntity<ReportDTO.TrialBalanceResponse> trialBalance(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(reportService.getTrialBalance(user.getId(), companyId));
    }

    @GetMapping("/profit-and-loss")
    public ResponseEntity<ReportDTO.ProfitAndLossResponse> profitAndLoss(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(reportService.getProfitAndLoss(user.getId(), companyId));
    }

    @GetMapping("/balance-sheet")
    public ResponseEntity<ReportDTO.BalanceSheetResponse> balanceSheet(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(reportService.getBalanceSheet(user.getId(), companyId));
    }

    @GetMapping("/cash-flow")
    public ResponseEntity<ReportDTO.CashFlowResponse> cashFlow(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(reportService.getCashFlow(user.getId(), companyId));
    }

    @GetMapping("/inventory-summary")
    public ResponseEntity<ReportDTO.InventorySummaryResponse> inventorySummary(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(reportService.getInventorySummary(user.getId(), companyId));
    }

    @GetMapping("/gst-summary")
    public ResponseEntity<ReportDTO.GstSummaryResponse> gstSummary(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(reportService.getGstSummary(user.getId(), companyId));
    }
}