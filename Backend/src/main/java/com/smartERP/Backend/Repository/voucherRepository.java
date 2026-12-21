package com.smartERP.Backend.Repository;

import com.smartERP.Backend.Entities.Company;
import com.smartERP.Backend.Entities.Voucher;
import com.smartERP.Backend.Entities.Voucher.VoucherType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {

    List<Voucher> findByLedgerId(Long ledgerId);

    List<Voucher> findByVoucherType(VoucherType voucherType);

    List<Voucher> findByStockId(Long stockId);

    boolean existsByVoucherNumber(String voucherNumber);

    Optional<Company> findByCompanyIdOrderByIdAsc(long companyId);

}
