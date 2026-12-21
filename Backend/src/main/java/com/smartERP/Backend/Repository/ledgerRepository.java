package com.smartERP.Backend.Repository;

import com.smartERP.Backend.Entities.Ledger;
import com.smartERP.Backend.Entities.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LedgerRepository extends JpaRepository<Ledger, Long> {
    Optional<Ledger> findByAccountName(String accountName);

    boolean existsByAccountName(String accountName);

    boolean existsByAccountNameAndIdNot(String accountName, long id);

    Optional<Company> findByCompanyIdOrderByIdAsc(long companyId);

    Optional<Company> existsByCompanyIdAndAccountNameIgnoreCase(long companyId, String accountName);

}
