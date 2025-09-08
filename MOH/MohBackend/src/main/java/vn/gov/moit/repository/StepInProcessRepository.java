package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.StepInProcess;

/**
 * Spring Data JPA repository for the StepInProcess entity.
 *
 * When extending this class, extend StepInProcessRepositoryWithBagRelationships too.
 * For more information refer to https://github.com/jhipster/generator-jhipster/issues/17990.
 */
@Repository
public interface StepInProcessRepository extends StepInProcessRepositoryWithBagRelationships, JpaRepository<StepInProcess, UUID> {
//    @Query("select stepInProcess from StepInProcess stepInProcess where stepInProcess.created.login = ?#{authentication.name}")
//    List<StepInProcess> findByCreatedIsCurrentUser();
//
//    @Query("select stepInProcess from StepInProcess stepInProcess where stepInProcess.modified.login = ?#{authentication.name}")
//    List<StepInProcess> findByModifiedIsCurrentUser();
//
//    @Query("select stepInProcess from StepInProcess stepInProcess where stepInProcess.deleted.login = ?#{authentication.name}")
//    List<StepInProcess> findByDeletedIsCurrentUser();
//
//    @Query("select stepInProcess from StepInProcess stepInProcess where stepInProcess.defaultUser.login = ?#{authentication.name}")
//    List<StepInProcess> findByDefaultUserIsCurrentUser();

    default Optional<StepInProcess> findOneWithEagerRelationships(UUID id) {
        return this.fetchBagRelationships(this.findById(id));
    }

    default List<StepInProcess> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAll());
    }

    default Page<StepInProcess> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAll(pageable));
    }

    List<StepInProcess> findAllByProcess_Id(UUID processId);

    List<StepInProcess> findByDefaultUserIdAndUserGroup_Id(UUID userId, UUID userGroupId);
    List<StepInProcess> findByUserGroup_Id(UUID userGroupId);

    List<StepInProcess> findAllByRootStepIdIn(List<UUID> rootStepIds);

}
