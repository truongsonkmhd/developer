package vn.gov.moit.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.NswStatus;

/**
 * Spring Data JPA repository for the NswStatus entity.
 */
@SuppressWarnings("unused")
@Repository
public interface NswStatusRepository extends JpaRepository<NswStatus, UUID> {
    Optional<NswStatus> findByCode(String code);
}
