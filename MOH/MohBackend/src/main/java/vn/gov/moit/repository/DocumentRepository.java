package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.Document;

/**
 * Spring Data JPA repository for the Document entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {
//    @Query("select document from Document document where document.expert.login = ?#{authentication.name}")
//    List<Document> findByExpertIsCurrentUser();
//
//    @Query("select document from Document document where document.issuedBy.login = ?#{authentication.name}")
//    List<Document> findByIssuedByIsCurrentUser();
//
//   @Query("select document from Document document where document.requestEditLicenseUser.login = ?#{authentication.name}")
//   List<Document> findByRequestEditLicenseUserIsCurrentUser();
//
//    @Query("select document from Document document where document.approveEditLicenseUser.login = ?#{authentication.name}")
//    List<Document> findByApproveEditLicenseUserIsCurrentUser();
//
//    @Query("select document from Document document where document.requestRetrieveLicenseUser.login = ?#{authentication.name}")
//   List<Document> findByRequestRetrieveLicenseUserIsCurrentUser();

//    @Query("select document from Document document where document.approveRetrieveLicenseUser.login = ?#{authentication.name}")
//    List<Document> findByApproveRetrieveLicenseUserIsCurrentUser();

	Optional<Document> findByNswCode(String nswCode);

    Optional<Document> findByLicense_Id(UUID licenseId);

    List<Document> findAllByIdIn(Set<UUID> ids);
}
