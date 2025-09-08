package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.RequestEditDoc;

/**
 * Spring Data JPA repository for the RequestEditDoc entity.
 */
@SuppressWarnings("unused")
@Repository
public interface RequestEditDocRepository extends JpaRepository<RequestEditDoc, UUID> {
//    @Query("select requestEditDoc from RequestEditDoc requestEditDoc where requestEditDoc.processor.login = ?#{authentication.name}")
//    List<RequestEditDoc> findByProcessorIsCurrentUser();

    List<RequestEditDoc> findAllByDocument_Id(UUID documentId);
}
