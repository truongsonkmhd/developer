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
import vn.gov.moit.domain.License;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class LicenseRepositoryWithBagRelationshipsImpl implements LicenseRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String LICENSES_PARAMETER = "licenses";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<License> fetchBagRelationships(Optional<License> license) {
        return license.map(this::fetchBorderGateLists);
    }

    @Override
    public Page<License> fetchBagRelationships(Page<License> licenses) {
        return new PageImpl<>(fetchBagRelationships(licenses.getContent()), licenses.getPageable(), licenses.getTotalElements());
    }

    @Override
    public List<License> fetchBagRelationships(List<License> licenses) {
        return Optional.of(licenses).map(this::fetchBorderGateLists).orElse(Collections.emptyList());
    }

    License fetchBorderGateLists(License result) {
        return entityManager
            .createQuery(
                "select license from License license left join fetch license.borderGateLists where license.id = :id",
                License.class
            )
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<License> fetchBorderGateLists(List<License> licenses) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, licenses.size()).forEach(index -> order.put(licenses.get(index).getId(), index));
        List<License> result = entityManager
            .createQuery(
                "select license from License license left join fetch license.borderGateLists where license in :licenses",
                License.class
            )
            .setParameter(LICENSES_PARAMETER, licenses)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
