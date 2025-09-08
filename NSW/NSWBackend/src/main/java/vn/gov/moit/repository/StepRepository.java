package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.Step;

/**
 * Spring Data JPA repository for the Step entity.
 *
 * When extending this class, extend StepRepositoryWithBagRelationships too.
 * For more information refer to https://github.com/jhipster/generator-jhipster/issues/17990.
 */
@Repository
public interface StepRepository extends StepRepositoryWithBagRelationships, JpaRepository<Step, UUID> {
//    @Query("select step from Step step where step.created.login = ?#{authentication.name}")
//    List<Step> findByCreatedIsCurrentUser();
//
//    @Query("select step from Step step where step.modified.login = ?#{authentication.name}")
//    List<Step> findByModifiedIsCurrentUser();
//
//    @Query("select step from Step step where step.deleted.login = ?#{authentication.name}")
//    List<Step> findByDeletedIsCurrentUser();

    default Optional<Step> findOneWithEagerRelationships(UUID id) {
        return this.fetchBagRelationships(this.findById(id));
    }

    default List<Step> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAll());
    }

    default Page<Step> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAll(pageable));
    }
}
