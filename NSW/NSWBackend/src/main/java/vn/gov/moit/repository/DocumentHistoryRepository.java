package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentHistory;

/**
 * Spring Data JPA repository for the DocumentHistory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentHistoryRepository extends JpaRepository<DocumentHistory, UUID> {
//    @Query("select documentHistory from DocumentHistory documentHistory where documentHistory.processor.login = ?#{authentication.name}")
//    List<DocumentHistory> findByProcessorIsCurrentUser();

    List<DocumentHistory> findAllByDocument_Id(UUID documentId);

    Page<DocumentHistory> findAllByDocument_Id(UUID documentId, Pageable pageable);

    void deleteAllByDocument_Id(UUID documentId);
}
