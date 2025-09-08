package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentDrugPrecursor;

/**
 * Spring Data JPA repository for the DocumentDrugPrecursor entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentDrugPrecursorRepository extends JpaRepository<DocumentDrugPrecursor, UUID> {

    List<DocumentDrugPrecursor> findAllByDocument_Id(UUID documentId);
}
