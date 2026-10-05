package com.smartERP.Backend.Repository;

import com.smartERP.Backend.Entities.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    List<Stock> findByQuantityLessThanEqual(Integer reorderLevel);
}
