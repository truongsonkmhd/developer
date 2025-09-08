package vn.gov.moit.repository.documentDetail;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.documentDetail.Document09;

@Repository
public interface Document09Repository extends JpaRepository<Document09, Long>, IAbstractDocumentDetailRepository<Document09>{
}
