package com.smartERP.Backend.Repository;

import com.smartERP.Backend.Entities.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComapanyRepository extends JpaRepository<Company, Long> {

    List<Company> findByOwnerIdOrderByIdAsc(long ownerId);

    long countByOwnerId(long ownerId);

    Optional<Company> findByIdAndOwnerId(long id, long ownerId);

    Optional<Company> findFirstByOwnerIdAndSelectedTrue(long ownerId);

    boolean existsByOwnerIdAndNameIgnoreCase(long ownerId, String name);

    // boolean existsByOwnerIdAndNameIgnoreCaseAndIdNot(long id, long ownerId,
    // String name);

    @Query("""
            SELECT COUNT(c) > 0 FROM Company c
            WHERE c.owner.id = :ownerId
              AND LOWER(c.name) = LOWER(:name)
              AND c.id <> :companyId
            """)
    boolean existsDuplicateNameInOwner(
            @Param("ownerId") long ownerId,
            @Param("name") String name,
            @Param("companyId") long companyId);

}
