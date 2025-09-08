package vn.gov.moit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentResult;
import vn.gov.moit.domain.DocumentSupplementReq;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentSupplementReqRepository extends JpaRepository<DocumentSupplementReq, UUID> {

    @Query("select d from DocumentSupplementReq d left join d.document doc where doc.id = ?1")
    List<DocumentSupplementReq> results(UUID id);
}
