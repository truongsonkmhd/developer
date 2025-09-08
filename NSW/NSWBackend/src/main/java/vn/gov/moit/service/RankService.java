package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.RankDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.Rank}.
 */
public interface RankService {
    /**
     * Save a rank.
     *
     * @param rankDTO the entity to save.
     * @return the persisted entity.
     */
    RankDTO save(RankDTO rankDTO);

    /**
     * Updates a rank.
     *
     * @param rankDTO the entity to update.
     * @return the persisted entity.
     */
    RankDTO update(RankDTO rankDTO);

    /**
     * Partially updates a rank.
     *
     * @param rankDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<RankDTO> partialUpdate(RankDTO rankDTO);

    /**
     * Get all the ranks.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<RankDTO> findAll(Pageable pageable);

    /**
     * Get the "id" rank.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<RankDTO> findOne(UUID id);

    /**
     * Delete the "id" rank.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
