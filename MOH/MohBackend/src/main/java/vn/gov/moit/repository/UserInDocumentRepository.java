package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.UserInDocument;

/**
 * Spring Data JPA repository for the UserInDocument entity.
 */
@SuppressWarnings("unused")
@Repository
public interface UserInDocumentRepository extends JpaRepository<UserInDocument, UUID> {
//    @Query("select userInDocument from UserInDocument userInDocument where userInDocument.user.login = ?#{authentication.name}")
//    List<UserInDocument> findByUserIsCurrentUser();

    boolean existsByDocumentIdAndUserId(UUID documentId, UUID userId);
}
