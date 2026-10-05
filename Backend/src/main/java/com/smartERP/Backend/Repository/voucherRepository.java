package com.smartERP.Backend.Repository;

import com.smartERP.Backend.Entities.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {

    List<Voucher> findByLedgerId(Long ledgerId);

    boolean existsByVoucherNumber(String voucherNumber);

}
