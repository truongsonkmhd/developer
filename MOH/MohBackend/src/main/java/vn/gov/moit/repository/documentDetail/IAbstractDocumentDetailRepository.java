package vn.gov.moit.repository.documentDetail;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.Repository;
import vn.gov.moit.domain.documentDetail.AbstractDocumentDetail;

@NoRepositoryBean
public interface IAbstractDocumentDetailRepository<T extends AbstractDocumentDetail> extends Repository<T, Long> {
    Optional<T> findOneByDocument_Id(UUID documentId);
    //    T saveDocument(T entity);
}
