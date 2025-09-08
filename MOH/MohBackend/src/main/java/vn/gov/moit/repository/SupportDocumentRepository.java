package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.SupportDocument;

/**
 * Spring Data JPA repository for the SupportDocument entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SupportDocumentRepository extends JpaRepository<SupportDocument, UUID> {
    //    @Query("select supportDocument from SupportDocument supportDocument where supportDocument.created.login = ?#{authentication.name}")
    //    List<SupportDocument> findByCreatedIsCurrentUser();
    //
    //    @Query("select supportDocument from SupportDocument supportDocument where supportDocument.modified.login = ?#{authentication.name}")
    //    List<SupportDocument> findByModifiedIsCurrentUser();

    List<SupportDocument> findAllByDocument_Id(UUID documentId);
}
