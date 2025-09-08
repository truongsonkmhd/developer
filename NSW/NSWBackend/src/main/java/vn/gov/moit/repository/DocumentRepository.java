package vn.gov.moit.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNullApi;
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

    @Query("""
        select d from Document d
        left join d.status s
        where (d.representativeName = :user) and
                ((:tenThuTuc is null or upper(d.tenThuTuc) like :tenThuTuc) and
                (:maHoSo is null or d.nswCode like :maHoSo) and
                (:maThuTuc is null or d.loaiThuTuc like :maThuTuc) and
                (:companyName is null or upper(d.companyName) like :companyName) and
                (:address is null or upper(d.address) like :address) and
                (d.modifiedDate between :receiveTimeStart and :receiveTimeEnd) and
                (:statusName is null or upper(s.name) like :statusName))""")
    @EntityGraph(attributePaths = {"status"})
    Page<Document> searchThuTuc(String user,String tenThuTuc, String maHoSo, String maThuTuc, String companyName, String address, Instant receiveTimeStart, Instant receiveTimeEnd, String statusName, Pageable pageable);

    @Query("""
            select d from Document d
            left join d.status s
            where (
                (d.representativeName = :user) and
                :keyword is null or
                (upper(d.tenThuTuc) like :keyword or
                upper(d.nswCode) like :keyword or
                upper(d.loaiThuTuc) like :keyword or
                upper(d.companyName) like :keyword or
                upper(d.address) like :keyword or
                upper(d.status.name) like :keyword))
        """)
    @EntityGraph(attributePaths = {"status"})
    Page<Document> searchThuTucSimple(@Param("user") String user, @Param("keyword") String keyword, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"status","docAttachmentLists","productionProvince","productionWard","province","ward"})
    Optional<Document> findById(UUID id);

}
