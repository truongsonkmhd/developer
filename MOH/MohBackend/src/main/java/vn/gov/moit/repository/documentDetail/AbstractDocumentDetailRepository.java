package vn.gov.moit.repository.documentDetail;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import vn.gov.moit.domain.documentDetail.AbstractDocumentDetail;

public class AbstractDocumentDetailRepository<T extends AbstractDocumentDetail>
    extends SimpleJpaRepository<T, Long>
    implements IAbstractDocumentDetailRepository<T> {

    private final EntityManager entityManager;

    public AbstractDocumentDetailRepository(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.entityManager = entityManager;
    }

    @Override
    public Optional<T> findOneByDocument_Id(UUID documentId) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> query = builder.createQuery(getDomainClass());
        Root<T> root = query.from(getDomainClass());
        Predicate likePredicate = builder.equal(root.get("document").get("id"), documentId);
        query.where(likePredicate);
        T result = entityManager.createQuery(query).getSingleResult();
        return Optional.of(result);
    }
    //    @Override
    //    public T saveDocument(T entity){
    //        entityManager.persist(entity);
    //        return entity;
    //    }
}
