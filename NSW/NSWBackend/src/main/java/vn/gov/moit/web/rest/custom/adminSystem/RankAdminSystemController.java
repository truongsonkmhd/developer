package vn.gov.moit.web.rest.custom.adminSystem;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.repository.RankRepository;
import vn.gov.moit.service.RankService;
import vn.gov.moit.service.custom.IRankCustomService;
import vn.gov.moit.service.dto.RankDTO;
import vn.gov.moit.service.dto.custom.request.search.RankSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.ResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.Rank}.
 */
@RestController
@RequestMapping("/api/admin-system/ranks")
public class RankAdminSystemController {

    private final Logger log = LoggerFactory.getLogger(RankAdminSystemController.class);

    private static final String ENTITY_NAME = "bctBackendRank";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final RankService rankService;

    private final RankRepository rankRepository;

    private final IRankCustomService rankCustomService;

    public RankAdminSystemController(RankService rankService, RankRepository rankRepository, IRankCustomService rankCustomService) {
        this.rankService = rankService;
        this.rankRepository = rankRepository;
        this.rankCustomService = rankCustomService;
    }

    /**
     * {@code POST  /ranks} : Create a new rank.
     *
     * @param rankDTO the rankDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new rankDTO, or with status {@code 400 (Bad Request)} if the rank has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createRank(@RequestBody RankDTO rankDTO) throws URISyntaxException {
        log.debug("REST request to save Rank : {}", rankDTO);
        if (rankDTO.getId() != null) {
            throw new BadRequestAlertException("A new rank cannot already have an ID", ENTITY_NAME, "idexists");
        }
        rankDTO = this.rankCustomService.createRank(rankDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, rankDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(rankDTO));
    }

    /**
     * {@code PUT  /ranks/:id} : Updates an existing rank.
     *
     * @param id the id of the rankDTO to save.
     * @param rankDTO the rankDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated rankDTO,
     * or with status {@code 400 (Bad Request)} if the rankDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the rankDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateRank(@PathVariable(value = "id", required = false) final UUID id, @RequestBody RankDTO rankDTO)
        throws URISyntaxException {
        log.debug("REST request to update Rank : {}, {}", id, rankDTO);
        if (rankDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, rankDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!rankRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        rankDTO = this.rankCustomService.updateRank(rankDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, rankDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(rankDTO));
    }

    /**
     * {@code PATCH  /ranks/:id} : Partial updates given fields of an existing rank, field will ignore if it is null
     *
     * @param id the id of the rankDTO to save.
     * @param rankDTO the rankDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated rankDTO,
     * or with status {@code 400 (Bad Request)} if the rankDTO is not valid,
     * or with status {@code 404 (Not Found)} if the rankDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the rankDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateRank(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody RankDTO rankDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update Rank partially : {}, {}", id, rankDTO);
        if (rankDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, rankDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!rankRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<RankDTO> result = rankService.partialUpdate(rankDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, rankDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElseThrow()) :
                ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /ranks} : get all the ranks.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of ranks in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllRanks(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Ranks");
        Page<RankDTO> page = rankService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /ranks/:id} : get the "id" rank.
     *
     * @param id the id of the rankDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the rankDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getRank(@PathVariable("id") UUID id) {
        log.debug("REST request to get Rank : {}", id);
        Optional<RankDTO> rankDTO = rankService.findOne(id);
        return ResponseEntity.ok().body(rankDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(rankDTO.orElseThrow()) :
            ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /ranks/:id} : delete the "id" rank.
     *
     * @param id the id of the rankDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteRank(@PathVariable("id") UUID id) {
        log.debug("REST request to delete Rank : {}", id);

        // kiểm tra xem rank có đăng sử dụng hay không \\
        if(this.rankCustomService.checkRankIsUse(id)){
            return ResponseEntity.ok().body(ResponseMessage.builder()
                    .status(false)
                    .statusCode(AppConstant.ResponseConstant.StatusCode.ERROR_DATA_IN_USE)
                    .message(AppConstant.ResponseConstant.MessageConstant.ErrorMessage.DATA_IN_USE)
                .build());
        }

        boolean result = this.rankCustomService.deleteRank(id);
        return ResponseEntity.ok().body(SuccessResponseMessage.DeletedSuccess(result));
    }

    @PostMapping("/restore/{id}")
    public ResponseEntity<IResponseMessage> restoreRank(@PathVariable("id") UUID id){
        log.debug("REST request to restoreRank(id : {}): ", id);
        boolean result = this.rankCustomService.restoreRank(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(result));
    }

    // chỉ lấy ra những chức danh đã bị xóa
    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to getAll(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            this.rankCustomService.getAll().stream().filter(ele -> !ele.getIsDeleted()).toList()
        ));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody RankSearchDto rankSearchDto, Pageable pageable,
                                                   @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to search(rankSearchDto : {}, pageable : {}, explainFields : {}): ", rankSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.rankCustomService.search(rankSearchDto, pageable, explainFields));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody RankSearchDto rankSearchDto, Pageable pageable,
                                                   @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchAll(rankSearchDto : {}, pageable : {}, explainFields : {}): ", rankSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.rankCustomService.searchAll(rankSearchDto, pageable, explainFields));
    }
}
