package vn.gov.moit.repository.documentDetail;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.Repository;

import java.util.Optional;
import java.util.UUID;

@NoRepositoryBean
public interface IAbstractDocumentDetailRepository<T extends AbstractDocumentDetail> extends JpaRepository<T, Long> {
    @EntityGraph(attributePaths = {"document","document.docAttachmentLists","document.status"})
    Optional<T> findOneByDocument_Id(UUID documentId);

    void deleteAllByDocument_Id(UUID documentId);
}
