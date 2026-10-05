package com.smartERP.Backend.RESTControllers;

import com.smartERP.Backend.DTOs.StockDTO;
import com.smartERP.Backend.Services.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class StockController {
    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public ResponseEntity<List<StockDTO.StockResponse>> getAllStockItems() {
        return ResponseEntity.ok(stockService.getAllStockItems());
    }

    @PostMapping
    public ResponseEntity<StockDTO.StockResponse> createStockItem(@Valid @RequestBody StockDTO.StockRequest request) {
        return new ResponseEntity<>(stockService.createStockItem(request), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/quantity")
    public ResponseEntity<StockDTO.StockResponse> updateQuantity(@PathVariable Long id,
            @RequestParam Integer additionalQuantity) {
        return ResponseEntity.ok(stockService.updateQuantity(id, additionalQuantity));
    }
}
