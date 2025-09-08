package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import vn.gov.moit.domain.User;

public interface UserRepositoryWithBagRelationships {
    Optional<User> fetchBagRelationships(Optional<User> user);

    List<User> fetchBagRelationships(List<User> users);

    Page<User> fetchBagRelationships(Page<User> users);
}
