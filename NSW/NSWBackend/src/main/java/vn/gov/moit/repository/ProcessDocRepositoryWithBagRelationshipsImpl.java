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
import vn.gov.moit.domain.ProcessDoc;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class ProcessDocRepositoryWithBagRelationshipsImpl implements ProcessDocRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String PROCESSDOCS_PARAMETER = "processDocs";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<ProcessDoc> fetchBagRelationships(Optional<ProcessDoc> processDoc) {
        return processDoc.map(this::fetchUserGroups);
    }

    @Override
    public Page<ProcessDoc> fetchBagRelationships(Page<ProcessDoc> processDocs) {
        return new PageImpl<>(fetchBagRelationships(processDocs.getContent()), processDocs.getPageable(), processDocs.getTotalElements());
    }

    @Override
    public List<ProcessDoc> fetchBagRelationships(List<ProcessDoc> processDocs) {
        return Optional.of(processDocs).map(this::fetchUserGroups).orElse(Collections.emptyList());
    }

    ProcessDoc fetchUserGroups(ProcessDoc result) {
        return entityManager
            .createQuery(
                "select processDoc from ProcessDoc processDoc left join fetch processDoc.userGroups where processDoc.id = :id",
                ProcessDoc.class
            )
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<ProcessDoc> fetchUserGroups(List<ProcessDoc> processDocs) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, processDocs.size()).forEach(index -> order.put(processDocs.get(index).getId(), index));
        List<ProcessDoc> result = entityManager
            .createQuery(
                "select processDoc from ProcessDoc processDoc left join fetch processDoc.userGroups where processDoc in :processDocs",
                ProcessDoc.class
            )
            .setParameter(PROCESSDOCS_PARAMETER, processDocs)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
