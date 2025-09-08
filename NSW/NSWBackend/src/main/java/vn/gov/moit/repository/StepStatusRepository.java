package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.StepStatus;

/**
 * Spring Data JPA repository for the StepStatus entity.
 */
@SuppressWarnings("unused")
@Repository
public interface StepStatusRepository extends JpaRepository<StepStatus, UUID> {
    List<StepStatus> findAllByIsDeleted(Boolean isDelete);
}
