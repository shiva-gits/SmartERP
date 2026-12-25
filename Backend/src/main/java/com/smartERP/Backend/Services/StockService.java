package com.smartERP.Backend.Services;

import com.smartERP.Backend.DTOs.StockDTO;
import com.smartERP.Backend.Entities.Stock;
import com.smartERP.Backend.Entities.Company;
import com.smartERP.Backend.Exceptions.ResourceNotFoundException;
import com.smartERP.Backend.Repository.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StockService {

    private final StockRepository stockRepository;
    private final CompanyService companyService;

    public StockService(StockRepository stockRepository, CompanyService companyService) {
        this.stockRepository = stockRepository;
        this.companyService = companyService;
    }

    @Transactional(readOnly = true)
    public List<StockDTO.StockResponse> getAllStockItems(long user, Long companyId) {
        Company company = resolveCompany(user, companyId);
        return stockRepository.findByCompanyIdOrderByIdAsc(company.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public StockDTO.StockResponse createStockItem(StockDTO.StockRequest stockRequest) {
        String normalizedName = stockRequest.itemName().trim();
        if (stockRepository.existsByItemName(normalizedName)) {
            throw new IllegalArgumentException("Stock item already exists under the name: " + normalizedName);
        }

        String normalizedSku = stockRequest.sku();
        if (normalizedSku != null && stockRepository.existsBySku(normalizedSku)) {
            throw new IllegalArgumentException("Stock item already exists with SKU: " + normalizedSku);
        }

        Stock stock = Stock.builder()
                .itemName(normalizedName)
                .sku(normalizedSku)
                .hsnCode(stockRequest.hsnCode())
                .unit(stockRequest.unit().trim().toUpperCase())
                .purchasePrice(stockRequest.purchasePrice())
                .sellingPrice(stockRequest.sellingPrice())
                .quantity(stockRequest.quantity())
                .unitPrice(stockRequest.unitPrice())
                .reorderLevel(stockRequest.reorderLevel())
                .gstRate(stockRequest.gstRate())
                .build();

        return mapToResponse(stockRepository.save(stock));
    }

    public StockDTO.StockResponse updateStock(Long id, StockDTO.StockRequest stockRequest) {
        Stock stock = getStockEntity(id);
        String normalizedName = stockRequest.itemName().trim();

        if (stockRepository.existsByItemNameAndIdNot(normalizedName, id)) {
            throw new IllegalArgumentException("Stock item already exists under the name: " + normalizedName);
        }

        String normalizedSku = stockRequest.sku();
        if (normalizedSku != null && stockRepository.existsBySkuAndIdNot(normalizedSku, id)) {
            throw new IllegalArgumentException("Stock item already exists with SKU: " + normalizedSku);
        }

        stock.setItemName(normalizedName);
        stock.setSku(normalizedSku);
        stock.setHsnCode(stockRequest.hsnCode());
        stock.setUnit(stockRequest.unit().trim().toUpperCase());
        stock.setUnitPrice(stockRequest.unitPrice());
        stock.setPurchasePrice(stockRequest.purchasePrice());
        stock.setSellingPrice(stockRequest.sellingPrice());
        stock.setQuantity(stockRequest.quantity());
        stock.setReorderLevel(stockRequest.reorderLevel());
        stock.setGstRate(stockRequest.gstRate());

        return mapToResponse(stockRepository.save(stock));
    }

    public void deleteStock(Long id) {
        Stock stock = getStockEntity(id);
        stockRepository.delete(stock);
    }

    public void adjustQuantity(Long id, int delta) {
        Stock stock = getStockEntity(id);
        int updatedQty = stock.getQuantity() + delta;
        if (updatedQty < 0) {
            throw new IllegalArgumentException(
                    "Insufficient stock for item: ' " + stock.getItemName() + " '. Available: " + stock.getQuantity());
        }

        stock.setQuantity(updatedQty);
        stockRepository.save(stock);
    }

    @Transactional(readOnly = true)
    public Stock getStockEntity(Long id) {
        return stockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No Stock item is present with the ID: " + id));
    }

    @Transactional(readOnly = true)
    public StockDTO.StockResponse mapToResponse(Stock stock) {
        return new StockDTO.StockResponse(
                stock.getId(),
                stock.getItemName(),
                stock.getSku(),
                stock.getHsnCode(),
                stock.getUnit(),
                stock.getUnitPrice(),
                stock.getPurchasePrice(),
                stock.getSellingPrice(),
                stock.getQuantity(),
                stock.getReorderLevel(),
                stock.getGstRate());
    }

    private Company resolveCompany(long userId, Long requestedCompanyId) {
        if (requestedCompanyId != null) {
            return companyService.getOwnedCompanyEntity(userId, requestedCompanyId);

        }
        return companyService.getSelectedCompanyEntity(userId);
    }

}