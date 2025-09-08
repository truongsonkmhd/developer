package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.ProcessDoc;
import vn.gov.moit.domain.StepDoc;
import vn.gov.moit.domain.User;

/**
 * Spring Data JPA repository for the StepDoc entity.
 *
 * When extending this class, extend StepDocRepositoryWithBagRelationships too.
 * For more information refer to https://github.com/jhipster/generator-jhipster/issues/17990.
 */
@Repository
public interface StepDocRepository extends StepDocRepositoryWithBagRelationships, JpaRepository<StepDoc, UUID> {
    //@Query("select stepDoc from StepDoc stepDoc where stepDoc.defaultUser.login = ?#{authentication.name}")
    //List<StepDoc> findByDefaultUserIsCurrentUser();

    default Optional<StepDoc> findOneWithEagerRelationships(UUID id) {
        return this.fetchBagRelationships(this.findById(id));
    }

    default List<StepDoc> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAll());
    }

    default Page<StepDoc> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAll(pageable));
    }

    List<StepDoc> findAllByProcessDoc_Id(UUID processDocId);

    Optional<StepDoc> findByProcessDocAndSttInProcess(ProcessDoc processDoc, Integer sttInProcess);

    List<StepDoc> findAllByProcessDoc_IdIn(Set<UUID> processDocId);

    @Query("SELECT s.userInStepDocs FROM StepDoc s WHERE s.id = :stepDocId")
    Set<User> findUsersByStepDocId(@Param("stepDocId") UUID stepDocId);

    @Query("SELECT s FROM StepDoc s " +
        "JOIN s.userInStepDocs u " +
        "WHERE s.processDoc.id = :processDocId " +
        "AND u.id = :userId " +
        "AND s.sttInProcess < :currentStep " +
        "ORDER BY s.sttInProcess DESC")
    List<StepDoc> findLastStepBeforeCurrent(
        @Param("processDocId") UUID processDocId,
        @Param("userId") UUID userId,
        @Param("currentStep") Integer currentStep);

    @Query("SELECT s FROM StepDoc s " +
        "JOIN s.userInStepDocs u " +
        "WHERE s.processDoc.id = :processDocId " +
        "AND u.id = :userId " +
        "AND s.sttInProcess > :currentStep " +
        "ORDER BY s.sttInProcess ASC")
    List<StepDoc> findNextStepAfterCurrent(
        @Param("processDocId") UUID processDocId,
        @Param("userId") UUID userId,
        @Param("currentStep") Integer currentStep);


    Set<StepDoc> findAllByIdIn(Set<UUID> stepDocsId);

    @Query("SELECT s FROM StepDoc s " +
        "WHERE s.sttInProcess > :startStep AND s.sttInProcess < :endStep " +
        "ORDER BY s.sttInProcess")
    List<StepDoc> findAllInRangeExclusive(@Param("startStep") Integer startStep, @Param("endStep") Integer endStep);

}
