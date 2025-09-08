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
import vn.gov.moit.domain.StepDoc;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class StepDocRepositoryWithBagRelationshipsImpl implements StepDocRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String STEPDOCS_PARAMETER = "stepDocs";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<StepDoc> fetchBagRelationships(Optional<StepDoc> stepDoc) {
        return stepDoc.map(this::fetchUserInStepDocs);
    }

    @Override
    public Page<StepDoc> fetchBagRelationships(Page<StepDoc> stepDocs) {
        return new PageImpl<>(fetchBagRelationships(stepDocs.getContent()), stepDocs.getPageable(), stepDocs.getTotalElements());
    }

    @Override
    public List<StepDoc> fetchBagRelationships(List<StepDoc> stepDocs) {
        return Optional.of(stepDocs).map(this::fetchUserInStepDocs).orElse(Collections.emptyList());
    }

    StepDoc fetchUserInStepDocs(StepDoc result) {
        return entityManager
            .createQuery("select stepDoc from StepDoc stepDoc left join fetch stepDoc.userInStepDocs where stepDoc.id = :id", StepDoc.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<StepDoc> fetchUserInStepDocs(List<StepDoc> stepDocs) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, stepDocs.size()).forEach(index -> order.put(stepDocs.get(index).getId(), index));
        List<StepDoc> result = entityManager
            .createQuery(
                "select stepDoc from StepDoc stepDoc left join fetch stepDoc.userInStepDocs where stepDoc in :stepDocs",
                StepDoc.class
            )
            .setParameter(STEPDOCS_PARAMETER, stepDocs)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
