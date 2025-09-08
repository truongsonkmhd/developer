package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.User;

/**
 * Spring Data JPA repository for the User entity.
 *
 * When extending this class, extend UserRepositoryWithBagRelationships too.
 * For more information refer to https://github.com/jhipster/generator-jhipster/issues/17990.
 */
@SuppressWarnings("unused")
@Repository
public interface UserRepository extends UserRepositoryWithBagRelationships, JpaRepository<User, UUID> {
    default Optional<User> findOneWithEagerRelationships(UUID id) {
        return this.fetchBagRelationships(this.findById(id));
    }

    default List<User> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAll());
    }

    default Page<User> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAll(pageable));
    }

	@Query("select u from User u join fetch u.roles where u.userName = ?1 and u.isDeleted = ?2")
    Optional<User> getByUserNameAndIsDeletedWithRole(String userName, Boolean isDeleted);

    @Query("select u from User u left join fetch u.roles where u.userName = ?1")
    Optional<User> getByUserNameLeftJoinRole(String userName);

    Set<User> findAllByIdIn(Set<UUID> assignmentUserIds);
    Optional<User> findByRefreshToken(String refreshToken);

    Set<User> findAllByUserGroups_Id(UUID userGroupId);

    List<User> findByRoles_Id(UUID roleId);
    List<User> findAllByRank_Id(UUID rankId);

    boolean existsByUserName(String userName);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.rank WHERE u.userName = ?1")
    Optional<User> findByUserName(String userName);
}
