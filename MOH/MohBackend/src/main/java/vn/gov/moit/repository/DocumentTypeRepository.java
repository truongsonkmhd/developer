package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentType;

/**
 * Spring Data JPA repository for the DocumentType entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentTypeRepository extends JpaRepository<DocumentType, UUID> {
    //    @Query("select documentType from DocumentType documentType where documentType.created.login = ?#{authentication.name}")
    //    List<DocumentType> findByCreatedIsCurrentUser();
    //
    //    @Query("select documentType from DocumentType documentType where documentType.modified.login = ?#{authentication.name}")
    //    List<DocumentType> findByModifiedIsCurrentUser();
    //
    //    @Query("select documentType from DocumentType documentType where documentType.deleted.login = ?#{authentication.name}")
    //    List<DocumentType> findByDeletedIsCurrentUser();

    Optional<DocumentType> findByCode(String code);

    List<DocumentType> findAllByIsDeleted(boolean isDeleted);
}
