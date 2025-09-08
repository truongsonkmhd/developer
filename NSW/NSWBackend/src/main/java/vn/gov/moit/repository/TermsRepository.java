package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.Terms;

/**
 * Spring Data JPA repository for the Terms entity.
 */
@SuppressWarnings("unused")
@Repository
public interface TermsRepository extends JpaRepository<Terms, UUID> {
//    @Query("select terms from Terms terms where terms.created.login = ?#{authentication.name}")
//    List<Terms> findByCreatedIsCurrentUser();
//
//    @Query("select terms from Terms terms where terms.modified.login = ?#{authentication.name}")
//    List<Terms> findByModifiedIsCurrentUser();
//
//    @Query("select terms from Terms terms where terms.deleted.login = ?#{authentication.name}")
//    List<Terms> findByDeletedIsCurrentUser();

    Optional<Terms> findByIsApplyInNSW(boolean isApplyInNSW);
}
