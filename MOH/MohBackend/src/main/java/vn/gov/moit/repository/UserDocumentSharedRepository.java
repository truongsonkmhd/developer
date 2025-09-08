package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.UserDocumentShared;

/**
 * Spring Data JPA repository for the UserDocumentShared entity.
 */
@SuppressWarnings("unused")
@Repository
public interface UserDocumentSharedRepository extends JpaRepository<UserDocumentShared, UUID> {
//    @Query(
//        "select userDocumentShared from UserDocumentShared userDocumentShared where userDocumentShared.user.login = ?#{authentication.name}"
//    )
//    List<UserDocumentShared> findByUserIsCurrentUser();

    List<UserDocumentShared> findAllByDocument_Id(UUID documentId);
}
