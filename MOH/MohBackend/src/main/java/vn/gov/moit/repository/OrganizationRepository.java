package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.Organization;

/**
 * Spring Data JPA repository for the Organization entity.
 */
@SuppressWarnings("unused")
@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
//    @Query("select organization from Organization organization where organization.created.login = ?#{authentication.name}")
//    List<Organization> findByCreatedIsCurrentUser();
//
//    @Query("select organization from Organization organization where organization.modified.login = ?#{authentication.name}")
//    List<Organization> findByModifiedIsCurrentUser();
//
//    @Query("select organization from Organization organization where organization.deleted.login = ?#{authentication.name}")
//    List<Organization> findByDeletedIsCurrentUser();
}
