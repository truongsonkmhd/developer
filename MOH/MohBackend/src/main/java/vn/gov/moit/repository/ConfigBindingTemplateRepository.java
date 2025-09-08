package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.ConfigBindingTemplate;

/**
 * Spring Data JPA repository for the ConfigBindingTemplate entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ConfigBindingTemplateRepository extends JpaRepository<ConfigBindingTemplate, UUID> {
    List<ConfigBindingTemplate> findAllByTemplateCode(String templateCode);
}
