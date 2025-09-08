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
import vn.gov.moit.domain.Process;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class ProcessRepositoryWithBagRelationshipsImpl implements ProcessRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String PROCESSES_PARAMETER = "processes";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Process> fetchBagRelationships(Optional<Process> process) {
        return process.map(this::fetchUserGroups);
    }

    @Override
    public Page<Process> fetchBagRelationships(Page<Process> processes) {
        return new PageImpl<>(fetchBagRelationships(processes.getContent()), processes.getPageable(), processes.getTotalElements());
    }

    @Override
    public List<Process> fetchBagRelationships(List<Process> processes) {
        return Optional.of(processes).map(this::fetchUserGroups).orElse(Collections.emptyList());
    }

    Process fetchUserGroups(Process result) {
        return entityManager
            .createQuery("select process from Process process left join fetch process.userGroups where process.id = :id", Process.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Process> fetchUserGroups(List<Process> processes) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, processes.size()).forEach(index -> order.put(processes.get(index).getId(), index));
        List<Process> result = entityManager
            .createQuery(
                "select process from Process process left join fetch process.userGroups where process in :processes",
                Process.class
            )
            .setParameter(PROCESSES_PARAMETER, processes)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
