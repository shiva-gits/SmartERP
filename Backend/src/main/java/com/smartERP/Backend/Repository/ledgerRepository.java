package com.smartERP.Backend.Repository;

import com.smartERP.Backend.Entities.Ledger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface LedgerRepository extends JpaRepository<Ledger, Long> {
    Optional<Ledger> findByAccountName(String accountName);

    boolean existsByAccountName(String accountName);

    boolean existsByAccountNameAndIdNot(String accountName, long id);

    List<Ledger> findByCompanyIdOrderByIdAsc(long companyId);

    Optional<Ledger> findByCompanyIdAndId(long id, long companyId);

    boolean existsByCompanyIdAndAccountNameIgnoreCase(long companyId, String accountName);

    boolean existsByCompanyIdAndAccountNameIgnoreCaseIdNot(long companyId, String accountName, long id);

}
