package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.Ward;

/**
 * Spring Data JPA repository for the Ward entity.
 */
@SuppressWarnings("unused")
@Repository
public interface WardRepository extends JpaRepository<Ward, UUID> {
    Optional<Ward> findByCode(String code);

    @Query(nativeQuery = true, value = "select exists(select 1 from ward limit 1)")
    boolean hasAnyRow();

    @Query("select w from Ward w where w.province.id = :id")
    List<Ward> getCatWard(UUID id);
}
