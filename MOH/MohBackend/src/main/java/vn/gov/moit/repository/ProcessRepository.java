package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.Process;

/**
 * Spring Data JPA repository for the Process entity.
 *
 * When extending this class, extend ProcessRepositoryWithBagRelationships too.
 * For more information refer to https://github.com/jhipster/generator-jhipster/issues/17990.
 */
@SuppressWarnings("unused")
@Repository
public interface ProcessRepository extends ProcessRepositoryWithBagRelationships, JpaRepository<Process, UUID> {
//    @Query("select process from Process process where process.created.login = ?#{authentication.name}")
//    List<Process> findByCreatedIsCurrentUser();
//
//    @Query("select process from Process process where process.modified.login = ?#{authentication.name}")
//    List<Process> findByModifiedIsCurrentUser();
//
//    @Query("select process from Process process where process.deleted.login = ?#{authentication.name}")
//    List<Process> findByDeletedIsCurrentUser();

    default Optional<Process> findOneWithEagerRelationships(UUID id) {
        return this.fetchBagRelationships(this.findById(id));
    }

    default List<Process> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAll());
    }

    default Page<Process> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAll(pageable));
    }

	Page<Process> findAllByIsDeleted(Boolean isDelete, Pageable pageable);
}
