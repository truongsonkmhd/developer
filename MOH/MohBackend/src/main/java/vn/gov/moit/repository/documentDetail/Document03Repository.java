package vn.gov.moit.repository.documentDetail;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.documentDetail.Document03;

@Repository
public interface Document03Repository extends JpaRepository<Document03, Long>, IAbstractDocumentDetailRepository<Document03>{
}
