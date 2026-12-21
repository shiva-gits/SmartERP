package com.smartERP.Backend.Repository;

import com.smartERP.Backend.Entities.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    List<Stock> findByQuantityLessThanEqual(Integer reorderLevel);

    boolean existsByItemNameAndIdNot(String itemName, Long id);

    boolean existsByItemName(String itemName);

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, Long id);

    List<Stock> findByCompanyIdOrderByIdAsc(long companyId);

    Optional<Stock> findByIdAndCompanyId(long companyId, long id);

    boolean existsByCompanyIdAndSkuIgnoreCase(long companyId, String sku);

    boolean existsByCompanyIdAndSkuIgnoreCaseIdNot(long companyId, String sku, long id);

}
