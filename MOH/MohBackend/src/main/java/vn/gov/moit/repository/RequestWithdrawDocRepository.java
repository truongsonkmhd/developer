package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.RequestWithdrawDoc;

/**
 * Spring Data JPA repository for the RequestWithdrawDoc entity.
 */
@SuppressWarnings("unused")
@Repository
public interface RequestWithdrawDocRepository extends JpaRepository<RequestWithdrawDoc, UUID> {
//    @Query(
//        "select requestWithdrawDoc from RequestWithdrawDoc requestWithdrawDoc where requestWithdrawDoc.processor.login = ?#{authentication.name}"
//    )
//    List<RequestWithdrawDoc> findByProcessorIsCurrentUser();

    List<RequestWithdrawDoc> findAllByDocument_Id(UUID documentId);
}
