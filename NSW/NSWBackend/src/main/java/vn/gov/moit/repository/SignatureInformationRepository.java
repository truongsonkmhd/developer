package vn.gov.moit.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.SignatureInformation;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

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

    @Query("""
            select s from SignatureInformation s
            where (
                (s.user.id = :user) and
                :keyword is null or
                (upper(s.name) like :keyword or
                upper(s.fileName) like :keyword))
        """)
    @EntityGraph(attributePaths = {"user"})
    Page<SignatureInformation> searchChuKySimple(@Param("user") UUID user, @Param("keyword") String keyword, Pageable pageable);

    @Query("""
            select s from SignatureInformation s
            where (
                (s.user.id = :user) and
                (:name is null or upper(s.name) like :name and
                (:fileName is null or upper(s.fileName) like :fileName)))
        """)
    @EntityGraph(attributePaths = {"user", "user.rank"} )
    Page<SignatureInformation> searchChuKy(@Param("user") UUID user, @Param("name") String name, @Param("fileName") String fileName, Pageable pageable);

    @Query("select max(s.stt) from SignatureInformation s")
    Optional<Integer> findMaxStt();
}
