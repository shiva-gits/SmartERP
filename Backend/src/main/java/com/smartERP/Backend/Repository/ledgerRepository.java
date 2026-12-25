package com.smartERP.Backend.Repository;

import com.smartERP.Backend.Entities.Ledger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface LedgerRepository extends JpaRepository<Ledger, Long> {
    Optional<Ledger> findByAccountName(String accountName);

    boolean existsByAccountName(String accountName);

    // boolean existsByAccountNameIgnoreCaseAndIdNot(String accountName, long id);

    @Query("""
            SELECT COUNT(l) > 0 FROM Ledger l
            WHERE l.company.id = :companyId
              AND LOWER(l.accountName) = LOWER(:accountName)
              AND l.id <> :id
            """)
    boolean existsDuplicateAccountNameInCompany(
            @Param("companyId") long companyId,
            @Param("accountName") String accountName,
            @Param("id") long id);

    List<Ledger> findByCompanyIdOrderByIdAsc(long companyId);

    Optional<Ledger> findByCompanyIdAndId(long id, long companyId);

    boolean existsByCompanyIdAndAccountNameIgnoreCase(long companyId, String accountName);

    // boolean existsByCompanyIdAndAccountNameIgnoreCaseIdNot(long companyId, String
    // accountName, long id);

}
