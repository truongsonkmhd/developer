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
import vn.gov.moit.domain.StepInProcess;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class StepInProcessRepositoryWithBagRelationshipsImpl implements StepInProcessRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String STEPINPROCESSES_PARAMETER = "stepInProcesses";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<StepInProcess> fetchBagRelationships(Optional<StepInProcess> stepInProcess) {
        return stepInProcess.map(this::fetchUserInSteps);
    }

    @Override
    public Page<StepInProcess> fetchBagRelationships(Page<StepInProcess> stepInProcesses) {
        return new PageImpl<>(
            fetchBagRelationships(stepInProcesses.getContent()),
            stepInProcesses.getPageable(),
            stepInProcesses.getTotalElements()
        );
    }

    @Override
    public List<StepInProcess> fetchBagRelationships(List<StepInProcess> stepInProcesses) {
        return Optional.of(stepInProcesses).map(this::fetchUserInSteps).orElse(Collections.emptyList());
    }

    StepInProcess fetchUserInSteps(StepInProcess result) {
        return entityManager
            .createQuery(
                "select stepInProcess from StepInProcess stepInProcess left join fetch stepInProcess.userInSteps where stepInProcess.id = :id",
                StepInProcess.class
            )
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<StepInProcess> fetchUserInSteps(List<StepInProcess> stepInProcesses) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, stepInProcesses.size()).forEach(index -> order.put(stepInProcesses.get(index).getId(), index));
        List<StepInProcess> result = entityManager
            .createQuery(
                "select stepInProcess from StepInProcess stepInProcess left join fetch stepInProcess.userInSteps where stepInProcess in :stepInProcesses",
                StepInProcess.class
            )
            .setParameter(STEPINPROCESSES_PARAMETER, stepInProcesses)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
