package com.smartERP.Backend.RESTControllers;

import com.smartERP.Backend.Entities.User;
import com.smartERP.Backend.Entities.Company;
import com.smartERP.Backend.Services.CompanyService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gateway")
public class GatewayController {

    private final CompanyService companyService;

    public GatewayController(CompanyService companyService) {
        this.companyService = companyService;
    }

    public record ModuleItem(
            String key,
            String title,
            String basePath,
            String description) {
    }

    public record ActiveCompanySummary(
            long id,
            String name,
            String gstNumber,
            String financialYear,
            String state) {
    }

    public record GatewayResponse(
            long userId,
            String username,
            ActiveCompanySummary activeCompany,
            List<ModuleItem> module) {
    }

    @GetMapping
    public ResponseEntity<GatewayResponse> getGateway(@AuthenticationPrincipal User user) {
        Company active = companyService.getSelectedCompanyEntity(user.getId());

        List<ModuleItem> modules = List.of(
                new ModuleItem("MASTERS", "Masters", "/masters", "Chart of accounts, stock groups and parties"),
                new ModuleItem("TRANSACTIONS", "Transactions", "/vouchers", "Daybook and voucher entry."),
                new ModuleItem("INVENTORY", "Inventory", "/stock", "Stock items, units and reorder levels"),
                new ModuleItem("ACCOUNTING", "Accounting", "/ledgers", "Ledgers, trial balance and balances."),
                new ModuleItem("BANKING", "Banking", "/banking", "Bank ledgers, reconciliation, and cheques"),
                new ModuleItem("GST", "GST", "/gst", "GSTIN details, tax rates and filings"),
                new ModuleItem("REPORTS", "Reports", "/reports", "Low stock, ledger summary, and voucher summary"),
                new ModuleItem("ADMINISTRATION", "Administration", "/administration",
                        "Switch, alert, or manage up to 5 companies.")

        );

        ActiveCompanySummary companySummary = new ActiveCompanySummary(active.getId(), active.getName(),
                active.getGstNumber(), active.getFinancialYear(), active.getState());

        return ResponseEntity.ok(new GatewayResponse(user.getId(), user.getUsername(), companySummary, modules));
    }
}
