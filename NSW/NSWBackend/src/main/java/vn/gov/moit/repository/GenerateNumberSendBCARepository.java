package vn.gov.moit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.GenerateNumberSendBCA;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GenerateNumberSendBCARepository extends JpaRepository<GenerateNumberSendBCA, UUID> {

    Optional<GenerateNumberSendBCA> findByYearAndDocumentTypeCode(Integer year, String documentTypeCode);
}
