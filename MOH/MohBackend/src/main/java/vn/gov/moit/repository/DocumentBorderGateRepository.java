package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentBorderGate;

/**
 * Spring Data JPA repository for the DocumentBorderGate entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentBorderGateRepository extends JpaRepository<DocumentBorderGate, UUID> {

    List<DocumentBorderGate> findAllByDocument_Id(UUID documentId);
}
