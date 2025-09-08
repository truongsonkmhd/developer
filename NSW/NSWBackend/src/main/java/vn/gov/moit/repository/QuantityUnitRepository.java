package vn.gov.moit.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.QuantityUnit;

/**
 * Spring Data JPA repository for the QuantityUnit entity.
 */
@SuppressWarnings("unused")
@Repository
public interface QuantityUnitRepository extends JpaRepository<QuantityUnit, UUID> {
    Optional<QuantityUnit> findByCode(String code);
}
