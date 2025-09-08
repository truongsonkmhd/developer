package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.ProcessDoc;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;

/**
 * Spring Data JPA repository for the ProcessDoc entity.
 *
 * When extending this class, extend ProcessDocRepositoryWithBagRelationships too.
 * For more information refer to https://github.com/jhipster/generator-jhipster/issues/17990.
 */
@SuppressWarnings("unused")
@Repository
public interface ProcessDocRepository extends ProcessDocRepositoryWithBagRelationships, JpaRepository<ProcessDoc, UUID> {
    default Optional<ProcessDoc> findOneWithEagerRelationships(UUID id) {
        return this.fetchBagRelationships(this.findById(id));
    }

    default List<ProcessDoc> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAll());
    }

    default Page<ProcessDoc> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAll(pageable));
    }

}
