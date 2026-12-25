package com.smartERP.Backend.Repository;

import com.smartERP.Backend.Entities.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    // boolean existsByCompanyIdAndSkuIgnoreCaseIdNot(long companyId, String sku,
    // long id);

    @Query("""
            SELECT COUNT(s) > 0 FROM Stock s
            WHERE s.company.id = :companyId
              AND LOWER(s.sku) = LOWER(:sku)
              AND s.id <> :id
            """)
    boolean existsDuplicateSkuInCompany(
            @Param("companyId") long companyId,
            @Param("sku") String sku,
            @Param("id") long id);

}
