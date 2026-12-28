package com.smartERP.Backend.Repository;

import com.smartERP.Backend.Entities.Voucher;
import com.smartERP.Backend.Entities.Voucher.VoucherStatus;
import com.smartERP.Backend.Entities.Voucher.VoucherType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {

    List<Voucher> findByCompanyIdOrderByIdAsc(long companyId);

    List<Voucher> findByCompanyIdAndStatusOrderByTransactionDateDesc(long companyId, VoucherStatus status);

    Optional<Voucher> findByIdAndCompanyId(long id, long companyId);

    List<Voucher> findByCompanyIdAndLedgerId(long companyId, Long ledgerId);

    List<Voucher> findByCompanyIdAndVoucherType(long companyId, VoucherType voucherType);

    List<Voucher> findByCompanyIdAndStockId(long companyId, Long stockId);

    boolean existsByCompanyIdAndVoucherNumber(long companyId, String voucherNumber);
}