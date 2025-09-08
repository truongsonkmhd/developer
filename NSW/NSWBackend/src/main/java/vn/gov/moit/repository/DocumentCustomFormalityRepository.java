package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentCustomFormality;

/**
 * Spring Data JPA repository for the DocumentCustomFormality entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentCustomFormalityRepository extends JpaRepository<DocumentCustomFormality, UUID> {

    List<DocumentCustomFormality> findAllByDocument_Id(UUID documentId);
}
