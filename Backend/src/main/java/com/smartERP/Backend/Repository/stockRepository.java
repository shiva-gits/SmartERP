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

    List<Stock> findByCompanyIdOrderByIdAsc(long companyId);

    Optional<Stock> findByCompanyIdAndId(long companyId, long id);

    List<Stock> findByCompanyIdAndQuantityLessThanEqual(long companyId, Integer reorderLevel);

    boolean existsByCompanyIdAndItemNameIgnoreCase(long companyId, String itemName);

    boolean existsByCompanyIdAndSkuIgnoreCase(long companyId, String sku);

    boolean existsByCompanyIdAndHsnCodeIgnoreCase(long companyId, String hsnCode);

    @Query("""
            SELECT COUNT(s) > 0 FROM Stock s
            WHERE s.company.id = :companyId
              AND LOWER(s.itemName) = LOWER(:itemName)
              AND s.id <> :id
            """)
    boolean existsDuplicateItemNameInCompany(
            @Param("companyId") long companyId,
            @Param("itemName") String itemName,
            @Param("id") long id);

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

    @Query("""
            SELECT COUNT(s) > 0 FROM Stock s
            WHERE s.company.id = :companyId
              AND LOWER(s.hsnCode) = LOWER(:hsnCode)
              AND s.id <> :id
            """)
    boolean existsDuplicateHsnInCompany(
            @Param("companyId") long companyId,
            @Param("hsnCode") String hsnCode,
            @Param("id") long id);
}