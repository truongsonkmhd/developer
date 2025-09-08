package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.BorderGate;

/**
 * Spring Data JPA repository for the BorderGate entity.
 */
@SuppressWarnings("unused")
@Repository
public interface BorderGateRepository extends JpaRepository<BorderGate, UUID> {
    Optional<BorderGate> findByCode(String code);
    Set<BorderGate> findAllByIdIn(Set<UUID> ids);
}
