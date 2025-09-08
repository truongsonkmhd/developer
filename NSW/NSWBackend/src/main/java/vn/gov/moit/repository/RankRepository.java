package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.Rank;

/**
 * Spring Data JPA repository for the Rank entity.
 */
@SuppressWarnings("unused")
@Repository
public interface RankRepository extends JpaRepository<Rank, UUID> {
//    @Query("select rank from Rank rank where rank.created.login = ?#{authentication.name}")
//    List<Rank> findByCreatedIsCurrentUser();
//
//    @Query("select rank from Rank rank where rank.modified.login = ?#{authentication.name}")
//    List<Rank> findByModifiedIsCurrentUser();
//
//    @Query("select rank from Rank rank where rank.deleted.login = ?#{authentication.name}")
//    List<Rank> findByDeletedIsCurrentUser();
}
