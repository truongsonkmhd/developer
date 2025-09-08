package vn.gov.moit.repository.documentDetail;

import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.documentDetail.Document01;

/**
 * Spring Data JPA repository for the Document01 entity.
 */
@SuppressWarnings("unused")
@Repository
public interface Document01Repository extends JpaRepository<Document01, Long>, IAbstractDocumentDetailRepository<Document01> {}
