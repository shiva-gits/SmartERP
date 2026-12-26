package com.smartERP.Backend.Services;

import com.smartERP.Backend.DTOs.StockDTO;
import com.smartERP.Backend.Entities.Company;
import com.smartERP.Backend.Entities.Stock;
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
    public List<StockDTO.StockResponse> getAllStockItems(long userId, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        return stockRepository.findByCompanyIdOrderByIdAsc(company.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StockDTO.StockResponse getStockById(long userId, Long id, Long companyId) {
        return mapToResponse(getOwnedStockEntity(userId, id, companyId));
    }

    public StockDTO.StockResponse createStockItem(long userId, Long companyId, StockDTO.StockRequest request) {
        Company company = resolveCompany(userId, companyId);
        String normalizedName = request.itemName().trim();
        String normalizedSku = normalizeOptionalUpper(request.sku());
        String normalizedHsn = normalizeOptionalUpper(request.hsnCode());
        Integer reorderLevel = request.reorderLevel() != null ? request.reorderLevel() : 0;

        if (stockRepository.existsByCompanyIdAndItemNameIgnoreCase(company.getId(), normalizedName)) {
            throw new IllegalArgumentException("Stock item already exists under the name: " + normalizedName);
        }
        if (normalizedSku != null
                && stockRepository.existsByCompanyIdAndSkuIgnoreCase(company.getId(), normalizedSku)) {
            throw new IllegalArgumentException("Stock item already exists with SKU: " + normalizedSku);
        }
        if (normalizedHsn != null
                && stockRepository.existsByCompanyIdAndHsnCodeIgnoreCase(company.getId(), normalizedHsn)) {
            throw new IllegalArgumentException("Stock item already exists with HSN code: " + normalizedHsn);
        }

        Stock stock = Stock.builder()
                .company(company)
                .itemName(normalizedName)
                .sku(normalizedSku)
                .hsnCode(normalizedHsn)
                .unit(request.unit().trim().toUpperCase())
                .purchasePrice(request.purchasePrice())
                .sellingPrice(request.sellingPrice())
                .quantity(request.quantity())
                .unitPrice(request.unitPrice())
                .reorderLevel(reorderLevel)
                .gstRate(request.gstRate())
                .build();

        return mapToResponse(stockRepository.save(stock));
    }

    public StockDTO.StockResponse updateStock(long userId, Long id, Long companyId, StockDTO.StockRequest request) {
        Company company = resolveCompany(userId, companyId);
        Stock stock = stockRepository.findByCompanyIdAndId(company.getId(), id)
                .orElseThrow(() -> new ResourceNotFoundException("No Stock item is present with the ID: " + id));

        String normalizedName = request.itemName().trim();
        String normalizedSku = normalizeOptionalUpper(request.sku());
        String normalizedHsn = normalizeOptionalUpper(request.hsnCode());
        Integer reorderLevel = request.reorderLevel() != null ? request.reorderLevel() : 0;

        if (stockRepository.existsDuplicateItemNameInCompany(company.getId(), normalizedName, id)) {
            throw new IllegalArgumentException("Stock item already exists under the name: " + normalizedName);
        }
        if (normalizedSku != null && stockRepository.existsDuplicateSkuInCompany(company.getId(), normalizedSku, id)) {
            throw new IllegalArgumentException("Stock item already exists with SKU: " + normalizedSku);
        }
        if (normalizedHsn != null && stockRepository.existsDuplicateHsnInCompany(company.getId(), normalizedHsn, id)) {
            throw new IllegalArgumentException("Stock item already exists with HSN code: " + normalizedHsn);
        }

        stock.setItemName(normalizedName);
        stock.setSku(normalizedSku);
        stock.setHsnCode(normalizedHsn);
        stock.setUnit(request.unit().trim().toUpperCase());
        stock.setUnitPrice(request.unitPrice());
        stock.setPurchasePrice(request.purchasePrice());
        stock.setSellingPrice(request.sellingPrice());
        stock.setQuantity(request.quantity());
        stock.setReorderLevel(reorderLevel);
        stock.setGstRate(request.gstRate());

        return mapToResponse(stockRepository.save(stock));
    }

    public void deleteStock(long userId, Long id, Long companyId) {
        Stock stock = getOwnedStockEntity(userId, id, companyId);
        stockRepository.delete(stock);
    }

    public void adjustQuantity(long userId, Long id, Long companyId, int delta) {
        Stock stock = getOwnedStockEntity(userId, id, companyId);
        int updatedQty = stock.getQuantity() + delta;
        if (updatedQty < 0) {
            throw new IllegalArgumentException(
                    "Insufficient stock for item: '" + stock.getItemName() + "'. Available: " + stock.getQuantity());
        }
        stock.setQuantity(updatedQty);
        stockRepository.save(stock);
    }

    @Transactional(readOnly = true)
    public Stock getOwnedStockEntity(long userId, Long id, Long companyId) {
        Company company = resolveCompany(userId, companyId);
        return stockRepository.findByCompanyIdAndId(company.getId(), id)
                .orElseThrow(() -> new ResourceNotFoundException("No Stock item is present with the ID: " + id));
    }

    @Transactional(readOnly = true)
    public StockDTO.StockResponse mapToResponse(Stock stock) {
        return new StockDTO.StockResponse(
                stock.getId(),
                stock.getCompany().getId(),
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

    private String normalizeOptionalUpper(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toUpperCase();
    }

    private Company resolveCompany(long userId, Long requestedCompanyId) {
        if (requestedCompanyId != null) {
            return companyService.getOwnedCompanyEntity(userId, requestedCompanyId);
        }
        return companyService.getSelectedCompanyEntity(userId);
    }
}