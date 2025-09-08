package vn.gov.moit.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DrugPrecursor;

/**
 * Spring Data JPA repository for the DrugPrecursor entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DrugPrecursorRepository extends JpaRepository<DrugPrecursor, UUID> {
    Optional<DrugPrecursor> findByCasCode(String casCode);
}
