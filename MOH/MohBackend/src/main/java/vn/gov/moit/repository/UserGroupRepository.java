package vn.gov.moit.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.UserGroup;

/**
 * Spring Data JPA repository for the UserGroup entity.
 */
@SuppressWarnings("unused")
@Repository
public interface UserGroupRepository extends JpaRepository<UserGroup, UUID> {
//    @Query("select userGroup from UserGroup userGroup where userGroup.created.login = ?#{authentication.name}")
//    List<UserGroup> findByCreatedIsCurrentUser();
//
//    @Query("select userGroup from UserGroup userGroup where userGroup.modified.login = ?#{authentication.name}")
//    List<UserGroup> findByModifiedIsCurrentUser();
//
//    @Query("select userGroup from UserGroup userGroup where userGroup.deleted.login = ?#{authentication.name}")
//    List<UserGroup> findByDeletedIsCurrentUser();

    @Modifying
    @Query(
        value = "DELETE FROM rel_jhi_user__user_groups WHERE user_groups_id = :userGroupId",
        nativeQuery = true
    )
    void deleteRelJhiUserUserGroupByUserGroup(@Param("userGroupId") UUID userGroupId);
}
