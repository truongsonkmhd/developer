package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.Terms;
import vn.gov.moit.domain.User;
import vn.gov.moit.repository.TermsRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.ITermsCustomService;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.dto.TermsDTO;
import vn.gov.moit.service.dto.custom.request.search.TermsSearchDTO;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.mapper.TermsMapper;
import vn.gov.moit.util.ws.NswUtil;
import vn.gov.moit.util.ws.common.sendMessage.MoitSendResponseDto;
import vn.gov.moit.util.ws.constant.MoitWebServiceConstant;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@Slf4j
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)

@Service
public class TermsCustomServiceImpl implements ITermsCustomService {

    TermsRepository termsRepository;
    TermsMapper termsMapper;

    ISearchCustomService searchCustomService;

    JwtService jwtService;
    NswUtil nswUtil;

    @Override
    @Transactional
    public TermsDTO create(TermsDTO termsDTO) {
        log.debug("create(termsDto: {}): ", termsDTO);
        Terms terms = termsMapper.toEntity(termsDTO);

        User currentUser = this.jwtService.getCurrentUser();
        Instant now = Instant.now();

        terms.setIsApplyInNSW(false);
        terms.setSyncNSWUserName(null);
        terms.setSyncNSWTime(null);

        terms.setCreated(currentUser);
        terms.setCreatedName(currentUser.getFullName());
        terms.setCreatedDate(now);
        terms.setDeleted(currentUser);
        terms.setDeletedName(currentUser.getFullName());
        terms.setDeletedDate(now);

        terms = termsRepository.save(terms);
        return termsMapper.toDto(terms);
    }

    @Override
    @Transactional
    public TermsDTO update(TermsDTO termsDTO) {
        log.debug("update(termsDto: {}): ", termsDTO);

        Terms oldTerms = this.termsRepository.findById(termsDTO.getId())
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        // nếu đã từng đồng bộ sang NSW -> không cho phép sửa
        if(oldTerms.getSyncNSWTime() != null)
            throw new RuntimeException("Cannot update because the data has already been synchronized to NSW.");

        Terms terms = termsMapper.toEntity(termsDTO);

        // lấy lại các thông tin ko thể được phép thay đổi
        if(oldTerms.getCreated() != null){
            terms.setCreated(oldTerms.getCreated());
            terms.setCreatedName(oldTerms.getCreated().getFullName());
            terms.setCreatedDate(oldTerms.getCreatedDate());
        }
        if(oldTerms.getDeleted() != null){
            terms.setDeleted(oldTerms.getDeleted());
            terms.setDeletedDate(oldTerms.getDeletedDate());
            terms.setDeletedName(oldTerms.getDeleted().getFullName());
        }
        terms.setIsDeleted(oldTerms.getIsDeleted());
        terms.setIsActivated(oldTerms.getIsActivated());
        terms.setIsApplyInNSW(oldTerms.getIsApplyInNSW());
        terms.setSyncNSWUserName(oldTerms.getSyncNSWUserName());
        terms.setSyncNSWTime(oldTerms.getSyncNSWTime());

        User currentUser = this.jwtService.getCurrentUser();
        terms.setModified(currentUser);
        terms.setModifiedName(currentUser.getFullName());
        terms.setModifiedDate(Instant.now());

        terms = termsRepository.save(terms);
        return termsMapper.toDto(terms);
    }

    @Override
    @Transactional
    public boolean syncToNSW(UUID termsId) {
        log.debug("syncToNSW(termsId: {})", termsId);

        // kiểm tra xem có thông tin điều khoản muốn đồng bộ hay không
        Terms termsSync = this.termsRepository.findById(termsId)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        // đồng bộ thành công chuyển cờ isApplyInNSW của bản ghi đang đồng bộ về true và tất cả các bản ghi còn lại về false (chỉ có điều khoản được áp dụng ở phía NSW)
        User currentUser = this.jwtService.getCurrentUser();
        termsSync.setIsApplyInNSW(true);
        termsSync.setSyncNSWUser(currentUser);
        termsSync.setSyncNSWUserName(currentUser.getFullName());
        termsSync.setSyncNSWTime(Instant.now());
        this.termsRepository.save(termsSync);

        // lấy các bản ghi còn lại
        List<Terms> termsExceptTermsSync = this.termsRepository.findAll().stream().filter(ele -> ele.getId() != termsId).toList();
        termsExceptTermsSync.forEach(ele -> {
            ele.setIsApplyInNSW(false);
        });
        this.termsRepository.saveAll(termsExceptTermsSync);

        // gửi dữ liệu sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        try {
            Document document = new Document();
            document.setDocumentTypeCode(MoitWebServiceConstant.MoitConstant.MOIT_07_DOCUMENTTYPE);
            sendMessageResponse = this.nswUtil.sendSyncTermsToNSW(document, termsId);
        }catch (InstantiationException | IllegalAccessException ex){
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        // nếu thất bại rollback lại dữ liệu
        if(sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()){
            // throw runTimeException để rollback lại trnạg thái của dữ liệu  trong DB
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.SYNC_DATA_TO_NSW_FAIL);
        }

        return true;
    }

    @Override
    @Transactional
    public boolean delete(UUID id) {
        log.debug("delete(id: {}): ", id);
        Terms terms = this.termsRepository.findById(id)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        if(terms.getSyncNSWTime() != null)
            throw new RuntimeException("Cannot update because the data has already been synchronized to NSW.");

        this.termsRepository.deleteById(id);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public TermsDTO getApplyNSW() {
        log.debug("getApplyNSW(): ");
        Terms terms = this.termsRepository.findByIsApplyInNSW(true).orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        return this.termsMapper.toDto(terms);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TermsDTO> getAll() {
        log.debug("getAll(): ");
        List<Terms> terms = termsRepository.findAll();
        terms.sort((e1, e2) -> e1.getModifiedDate().compareTo(e2.getModifiedDate()));
        return this.termsMapper.toDto(terms);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseMessage search(TermsSearchDTO termsSearchDTO, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(termsSearchDTO: {}, pageable: {}, explainFields: {}): ", termsSearchDTO, pageable, explainFields);
        return this.searchCustomService.simpleSearch(Terms.class, termsSearchDTO, false, null, TermsDTO.class, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseMessage searchAll(TermsSearchDTO termsSearchDTO, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("searchAll(termsSearchDTO: {}, pageable: {}, explainFields: {}): ", termsSearchDTO, pageable, explainFields);
        return this.searchCustomService.simpleSearch(Terms.class, termsSearchDTO, true, null, TermsDTO.class, pageable, explainFields);
    }
}
