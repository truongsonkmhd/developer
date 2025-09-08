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
import vn.gov.moit.domain.Step;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class StepRepositoryWithBagRelationshipsImpl implements StepRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String STEPS_PARAMETER = "steps";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Step> fetchBagRelationships(Optional<Step> step) {
        return step.map(this::fetchUserInSteps);
    }

    @Override
    public Page<Step> fetchBagRelationships(Page<Step> steps) {
        return new PageImpl<>(fetchBagRelationships(steps.getContent()), steps.getPageable(), steps.getTotalElements());
    }

    @Override
    public List<Step> fetchBagRelationships(List<Step> steps) {
        return Optional.of(steps).map(this::fetchUserInSteps).orElse(Collections.emptyList());
    }

    Step fetchUserInSteps(Step result) {
        return entityManager
            .createQuery("select step from Step step left join fetch step.userInSteps where step.id = :id", Step.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Step> fetchUserInSteps(List<Step> steps) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, steps.size()).forEach(index -> order.put(steps.get(index).getId(), index));
        List<Step> result = entityManager
            .createQuery("select step from Step step left join fetch step.userInSteps where step in :steps", Step.class)
            .setParameter(STEPS_PARAMETER, steps)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
