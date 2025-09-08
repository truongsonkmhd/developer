package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.SignatureInformation;

/**
 * Spring Data JPA repository for the SignatureInformation entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SignatureInformationRepository extends JpaRepository<SignatureInformation, UUID> {
//    @Query(
//        "select signatureInformation from SignatureInformation signatureInformation where signatureInformation.user.login = ?#{authentication.name}"
//    )
//    List<SignatureInformation> findByUserIsCurrentUser();

    List<SignatureInformation> findAllByUser_Id(UUID userId);
}
