package vn.gov.moit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.gov.moit.domain.DocumentResult;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface DocumentResultRepository extends JpaRepository<DocumentResult, UUID> {

    @Query("select d from DocumentResult d left join d.document doc where doc.id = ?1")
    List<DocumentResult> results(UUID id);

    @Query("select d.document.id from DocumentResult d where d.document.id in ?1")
    List<UUID> getAllDocumentIdByDocumentIds(Set<UUID> documentId);
}
