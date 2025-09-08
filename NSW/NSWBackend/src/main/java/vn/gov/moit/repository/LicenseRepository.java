package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.License;

/**
 * Spring Data JPA repository for the License entity.
 */
@SuppressWarnings("unused")
@Repository
public interface LicenseRepository extends JpaRepository<License, UUID> {
//    @Query("select license from License license where license.issuedBy.login = ?#{authentication.name}")
//    List<License> findByIssuedByIsCurrentUser();
//
//    @Query("select license from License license where license.created.login = ?#{authentication.name}")
//    List<License> findByCreatedIsCurrentUser();
//
//    @Query("select license from License license where license.modified.login = ?#{authentication.name}")
//    List<License> findByModifiedIsCurrentUser();

    List<License> findByDocument_IdIn(List<UUID> documentIds);

    List<License> findAllByDocument_Id(UUID documentId);
    Optional<License> findByDocument_Id(UUID documentId);

//    @Query("select ")
//    License findByDocumentId(UUID documentId);
}
