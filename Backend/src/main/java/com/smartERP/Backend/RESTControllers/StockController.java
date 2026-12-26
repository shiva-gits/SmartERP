package com.smartERP.Backend.RESTControllers;

import com.smartERP.Backend.DTOs.StockDTO;
import com.smartERP.Backend.Entities.User;
import com.smartERP.Backend.Services.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public ResponseEntity<List<StockDTO.StockResponse>> getAllStockItems(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(stockService.getAllStockItems(user.getId(), companyId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StockDTO.StockResponse> getStockById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(stockService.getStockById(user.getId(), id, companyId));
    }

    @PostMapping
    public ResponseEntity<StockDTO.StockResponse> createStockItem(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long companyId,
            @Valid @RequestBody StockDTO.StockRequest request) {
        return new ResponseEntity<>(
                stockService.createStockItem(user.getId(), companyId, request),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StockDTO.StockResponse> updateStock(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestParam(required = false) Long companyId,
            @Valid @RequestBody StockDTO.StockRequest stockRequest) {
        return ResponseEntity.ok(stockService.updateStock(user.getId(), id, companyId, stockRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStock(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestParam(required = false) Long companyId) {
        stockService.deleteStock(user.getId(), id, companyId);
        return ResponseEntity.noContent().build();
    }
}