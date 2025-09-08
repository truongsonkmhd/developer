package vn.gov.moit.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import vn.gov.moit.domain.Document;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class DocumentRepositoryWithBagRelationshipsImpl implements DocumentRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String DOCUMENTS_PARAMETER = "documents";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Document> fetchBagRelationships(Optional<Document> document) {
        return document.map(this::fetchBorderGateLists).map(this::fetchCustomFormalityLists).map(this::fetchVehicleLists);
    }

    @Override
    public Page<Document> fetchBagRelationships(Page<Document> documents) {
        return new PageImpl<>(fetchBagRelationships(documents.getContent()), documents.getPageable(), documents.getTotalElements());
    }

    @Override
    public List<Document> fetchBagRelationships(List<Document> documents) {
        return Optional.of(documents)
            .map(this::fetchBorderGateLists)
            .map(this::fetchCustomFormalityLists)
            .map(this::fetchVehicleLists)
            .orElse(Collections.emptyList());
    }

    Document fetchBorderGateLists(Document result) {
        return entityManager
            .createQuery(
                "select document from Document document left join fetch document.borderGateLists where document.id = :id",
                Document.class
            )
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Document> fetchBorderGateLists(List<Document> documents) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, documents.size()).forEach(index -> order.put(documents.get(index).getId(), index));
        List<Document> result = entityManager
            .createQuery(
                "select document from Document document left join fetch document.borderGateLists where document in :documents",
                Document.class
            )
            .setParameter(DOCUMENTS_PARAMETER, documents)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }

    Document fetchCustomFormalityLists(Document result) {
        return entityManager
            .createQuery(
                "select document from Document document left join fetch document.customFormalityLists where document.id = :id",
                Document.class
            )
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Document> fetchCustomFormalityLists(List<Document> documents) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, documents.size()).forEach(index -> order.put(documents.get(index).getId(), index));
        List<Document> result = entityManager
            .createQuery(
                "select document from Document document left join fetch document.customFormalityLists where document in :documents",
                Document.class
            )
            .setParameter(DOCUMENTS_PARAMETER, documents)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }

    Document fetchVehicleLists(Document result) {
        return entityManager
            .createQuery(
                "select document from Document document left join fetch document.vehicleLists where document.id = :id",
                Document.class
            )
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Document> fetchVehicleLists(List<Document> documents) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, documents.size()).forEach(index -> order.put(documents.get(index).getId(), index));
        List<Document> result = entityManager
            .createQuery(
                "select document from Document document left join fetch document.vehicleLists where document in :documents",
                Document.class
            )
            .setParameter(DOCUMENTS_PARAMETER, documents)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
