package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.SupportDocumentSign;

/**
 * Spring Data JPA repository for the SupportDocumentSign entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SupportDocumentSignRepository extends JpaRepository<SupportDocumentSign, UUID> {
//    @Query(
//        "select supportDocumentSign from SupportDocumentSign supportDocumentSign where supportDocumentSign.user.login = ?#{authentication.name}"
//    )
//    List<SupportDocumentSign> findByUserIsCurrentUser();
}
