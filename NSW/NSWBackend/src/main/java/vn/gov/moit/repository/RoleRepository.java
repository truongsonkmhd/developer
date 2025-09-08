package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.Role;

/**
 * Spring Data JPA repository for the Role entity.
 */
@SuppressWarnings("unused")
@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {
//    @Query("select role from Role role where role.created.login = ?#{authentication.name}")
//    List<Role> findByCreatedIsCurrentUser();
//
//    @Query("select role from Role role where role.modified.login = ?#{authentication.name}")
//    List<Role> findByModifiedIsCurrentUser();
//
//    @Query("select role from Role role where role.deleted.login = ?#{authentication.name}")
//    List<Role> findByDeletedIsCurrentUser();

	Optional<Role> findByCode(String code);
}
