package vn.gov.moit.service.custom.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.LoaiThuTucEnum;
import vn.gov.moit.domain.interfaces.HasDetailAttachment;
import vn.gov.moit.repository.*;
import vn.gov.moit.repository.documentDetail.AbstractDocumentDetail;
import vn.gov.moit.repository.documentDetail.DocumentDetailAttachmentsRepository;
import vn.gov.moit.repository.documentDetail.IAbstractDocumentDetailRepository;
import vn.gov.moit.security.SecurityUtils;
import vn.gov.moit.service.custom.IDocumentDetailService;
import vn.gov.moit.service.custom.ws.constant.ServiceMessageConstant;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.RequestEditDocDTO;
import vn.gov.moit.service.dto.custom.*;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.dto.custom.response.documentDetail.DocumentDetailDto;
import vn.gov.moit.service.mapper.DocumentAttachmentMapper;
import vn.gov.moit.service.mapper.DocumentMapper;
import vn.gov.moit.service.mapper.EntityMapper;
import vn.gov.moit.service.mapper.RequestEditDocMapper;
import vn.gov.moit.service.mapper.custom.*;
import vn.gov.moit.util.GenerateLicenseNumberUtil;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;
import vn.gov.moit.util.ws.MOHUtil;
import vn.gov.moit.util.ObjectDiffUtil;

import javax.print.Doc;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DocumentDetailServiceImpl implements IDocumentDetailService {
    private final ApplicationContext applicationContext;
    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final DocumentDetailAttachmentsRepository documentDetailAttachmentsRepository;
    private final DocumentDetailAttachmentsMapper documentDetailAttachmentsMapper;
    private final ProvinceRepository provinceRepository;
    private final WardRepository wardRepository;
    private final StatusRepository statusRepository;
    @Value("${file-server-util.call-api.base-url}")
    private String BASE_URL_FILE_SERVICE;

    private final DocumentAttachmentMapper documentAttachmentMapper;
    private final FileServerUtil fileServerUtil;
    private final DocumentAttachmentRepository documentAttachmentRepository;
    private final DocumentHistoryRepository documentHistoryRepository;
    private final DocumentResultRepository documentResultRepository;
    private final GenerateLicenseNumberUtil generateLicenseNumberUtil;
    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;
    private final RequestEditDocRepository requestEditDocRepository;
    private final MOHUtil mohUtil;
    private final RequestEditDocMapper requestEditDocMapper;
    private final ObjectDiffUtil objectDiffUtil;

    private String DOCUMENT_03 = "1.006424";

    // map lưu thông tin tên bean tương ứng với từng loại thủ tục
    Map<String, String> Map_DocumentType__BeanName = Map.ofEntries(
        Map.entry("1.001422", "document01Repository"),
        Map.entry("1.006424", "document03Repository"),
        Map.entry("1.008435", "document04Repository"),
        Map.entry("1.001411", "document09Repository")
    );

    // map lưu thông tin class tương ứng với từng loại thủ tục
    Map<String, Class<? extends AbstractDocumentDetail>> DOCUMENT_TYPE_TO_CLASS = Map.ofEntries(
        Map.entry("1.001422", Document01.class),
        Map.entry("1.006424", Document03.class),
        Map.entry("1.008435", Document04.class),
        Map.entry("1.001411", Document09.class)
    );

    // map lưu thông tin dto tương ứng với từng loại thủ tục
    Map<String, Class<?>> DOCUMENT_TYPE_TO_DTO = Map.ofEntries(
        Map.entry("1.001422", Document01Dto.class),
        Map.entry("1.006424", Document03Dto.class),
        Map.entry("1.008435", Document04Dto.class),
        Map.entry("1.001411", Document09Dto.class)
    );

    // map lưu thông tin class mapper tương ứng với từng loại thủ tục
    Map<String, Class<? extends EntityMapper<?, ?>>> DOCUMENT_TYPE_TO_CLASS_MAPPER = Map.ofEntries(
        Map.entry("1.001422", Document01Mapper.class),
        Map.entry("1.006424", Document03Mapper.class),
        Map.entry("1.008435", Document04Mapper.class),
        Map.entry("1.001411", Document09Mapper.class)
    );

    // map lưu thông tin class mapper tương ứng với từng loại thủ tục
    Map<String, String> DOCUMENT_TYPE_TO_NSW_CODE = Map.ofEntries(
        Map.entry("1.001422", "01"),
        Map.entry("2.000948", "02"),
        Map.entry("1.006424", "03"),
        Map.entry("1.008435", "04"),
        Map.entry("1.013423", "05"),
        Map.entry("2.001017", "06"),
        Map.entry("1.001872", "07"),
        Map.entry("2.001024", "08"),
        Map.entry("1.001411", "09"),
        Map.entry("2.000014", "10"),
        Map.entry("1.002158", "11"),
        Map.entry("2.000008", "12"),
        Map.entry("1.002122", "13"),
        Map.entry("1.005438", "14")
    );

    // map lưu thông tin bean tương ứng với từng loại thủ tục (tránh phải tìm bean trong context mỗi lần gọi)
    @NonFinal
    Map<String, IAbstractDocumentDetailRepository<?>> MAP_DocumentType__Bean = new HashMap<>(); // key: mã thủ tục | value: bean tương ứng

    @Override
    @Transactional(readOnly = true)
    public PageResponseMessage searchDocument(DocumentProcessorDto documentProcessorDto, Instant receiveDate, Instant reciveDateEnd, Pageable pageable) {
        String username = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new UsernameNotFoundException("User không tồn tại"));
        String tenThuTuc = documentProcessorDto.getTenThuTuc() == null ? null : "%" + documentProcessorDto.getTenThuTuc().toUpperCase() + "%";
        String maHoSo = documentProcessorDto.getNswCode();
        String maThuTuc = documentProcessorDto.getLoaiThuTuc();
        String companyName = documentProcessorDto.getCompanyName() == null ? null : "%" + documentProcessorDto.getCompanyName().toUpperCase() + "%";
        String address = documentProcessorDto.getAddress() == null ? null : "%" + documentProcessorDto.getAddress().toUpperCase() + "%";
        String statusName = documentProcessorDto.getStatus().getName() == null ? null : "%" + documentProcessorDto.getStatus().getName().toUpperCase() + "%";
        Page<Document> documentPage = documentRepository.searchThuTuc(
            username,
            tenThuTuc,
            maHoSo,
            maThuTuc,
            companyName,
            address,
            receiveDate == null ? Instant.EPOCH : receiveDate,
            reciveDateEnd == null ? Instant.now() : reciveDateEnd,
            statusName,
            pageable
        );
        return new PageResponseMessage(documentPage.getPageable().getPageNumber(), documentPage.getPageable().getPageSize(), documentPage.getTotalElements(), checkResultEachDocument(documentPage));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseMessage searchDocumentNormal(String keyword, Pageable pageable) {
        String username = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new UsernameNotFoundException("User không tồn tại"));
        String k = (keyword == null || keyword.trim().isEmpty())
            ? null
            : "%" + keyword.trim().toUpperCase() + "%";
        Page<Document> documentPage = documentRepository.searchThuTucSimple(username, k, pageable);
        return new PageResponseMessage(documentPage.getPageable().getPageNumber(), documentPage.getPageable().getPageSize(), documentPage.getTotalElements(), checkResultEachDocument(documentPage));
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDetailDto getDetail(String documentTypeCode, UUID documentId) {
        log.debug("getDetail(documentTypeCode: {}, documentId: {}): ", documentTypeCode, documentId);
        Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new RuntimeException("Document " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        Class<? extends AbstractDocumentDetail> detailClass = DOCUMENT_TYPE_TO_CLASS.get(documentTypeCode);
        if (detailClass == null) {
            throw new RuntimeException("Không tìm thấy entity class cho loại: " + documentTypeCode);
        }

        IAbstractDocumentDetailRepository<?> bean = getBeanRepo(documentTypeCode);

        AbstractDocumentDetail rawDetail = bean
            .findOneByDocument_Id(documentId)
            .orElseThrow(() -> new RuntimeException("Document " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        Object detailDto;
        if (detailClass.isInstance(rawDetail)) {
            Object typeDetail = detailClass.cast(rawDetail);
            detailDto = mapToDto(documentTypeCode, typeDetail);

            if (typeDetail instanceof HasDetailAttachment detailAttachment && detailDto instanceof HasDetailAttachmentDto detailAttachmentDto) {
                List<DocumentDetailAttachments> documentDetailAttachments = documentDetailAttachmentsRepository.findByOwnerId(detailAttachment.getId());
                detailAttachmentDto.setDocumentDetailAttachmentsDto(documentDetailAttachmentsMapper.toDto(documentDetailAttachments));
            }
        } else {
            throw new RuntimeException("Dữ liệu không đúng kiểu. Mong muốn: " + detailClass + ", nhân được: " + rawDetail.getClass());
        }

        DocumentProcessorDto documentProcessorDto = documentMapper.toDtoProcessor(document);
        documentProcessorDto.setDocAttachmentLists(new HashSet<>(this.documentAttachmentMapper.toDto(document.getDocAttachmentLists().stream().toList())));

        return DocumentDetailDto.builder()
            .document(documentProcessorDto)
            .detailData(detailDto)
            .build();
    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public DocumentDetailDto addOrUpdate(String documentTypeCode, DocumentDetailDto documentDetailDto) throws JsonProcessingException, InstantiationException, IllegalAccessException {
        RequestEditDoc requestEditDoc = new RequestEditDoc();
        boolean isReqEdiDoc = false;
        Class<?> typeDto = DOCUMENT_TYPE_TO_DTO.get(documentTypeCode);
        Object rawData = documentDetailDto.getDetailData();
        Object typedDto = rawData;
        if (rawData instanceof LinkedHashMap) {
            typedDto = objectMapper.convertValue(rawData, typeDto);
        }

        //Valid
        Set<ConstraintViolation<Object>> violations = validator.validate(typedDto);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        AbstractDocumentDetail entityClass = mapToEntity(documentTypeCode, typedDto);
        Map<Integer, DocumentAttachment> oldAttachmentsByStt = new HashMap<>();
        Map<Integer, DocumentDetailAttachments> oldDetailAttachmentsByStt = new HashMap<>();
        String code = DOCUMENT_TYPE_TO_NSW_CODE.get(documentTypeCode);
        Document oldDoc1 = new Document();
        Document newDoc1 = new Document();
        UUID documentMOHID = null;

        if (documentDetailDto.getDocument().getId() == null) {
            Document newDoc = documentMapper.toEntityFromProcessor(documentDetailDto.getDocument());
            setMoreField(newDoc, documentTypeCode);
            if (documentDetailDto.getDocument().getProvince() != null) {
                newDoc.setProvince(provinceRepository.findById(documentDetailDto.getDocument().getProvince().getId()).orElseThrow(() -> new EntityNotFoundException("Tỉnh / thành phố không tồn tại")));
            }
            if (documentDetailDto.getDocument().getWard() != null) {
                newDoc.setWard(wardRepository.findById(documentDetailDto.getDocument().getWard().getId()).orElseThrow(() -> new EntityNotFoundException("Phường / xã không tồn tại")));
            }
            if (documentDetailDto.getDocument().getProductionProvince() != null) {
                newDoc.setProductionProvince(provinceRepository.findById(documentDetailDto.getDocument().getProductionProvince().getId()).orElseThrow(() -> new EntityNotFoundException("Tỉnh / thành phố không tồn tại")));
            }
            if (documentDetailDto.getDocument().getProductionWard() != null) {
                newDoc.setProductionWard(wardRepository.findById(documentDetailDto.getDocument().getProductionWard().getId()).orElseThrow(() -> new EntityNotFoundException("Phường / xã không tồn tại")));
            }

            Document savedNewDoc = documentRepository.save(newDoc);
            saveHistory(
                savedNewDoc,
                ProcessActionDocEnum.WAIT_FOR_APPROVE.name(),
                "Doanh nghiệp lưu thủ tục số " + code,
                "Doanh nghiệp lưu thủ tục số " + code,
                "",
                true,
                true
            );
            entityClass.setDocument(savedNewDoc);
        } else {
            if (entityClass instanceof HasDetailAttachment detailAttachmentEntity) {
                List<DocumentDetailAttachments> documentDetailAttachments = documentDetailAttachmentsRepository.findByOwnerId(detailAttachmentEntity.getId());
                oldDetailAttachmentsByStt = documentDetailAttachments.stream()
                    .collect(Collectors.toMap(DocumentDetailAttachments::getStt, detailAttachment -> detailAttachment));
            }

            Document oldDoc = documentRepository.findById(documentDetailDto.getDocument().getId()).orElseThrow(() -> new EntityNotFoundException("Id doc không hợp lệ"));

            //Thanhqn: Lấy thông tin doc cũ
            // giữ lại thông tin doc cũ để sau so sánh với doc mới sửa
            if (oldDoc.getStatus() != null && oldDoc.getStatus().getCode().equals(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.name())) {
                isReqEdiDoc = true;
            }


            String action = null;
            if (isReqEdiDoc) {
                oldDoc1 = objectMapper.readValue(
                    objectMapper.writeValueAsString(oldDoc),
                    Document.class
                );
                documentMOHID = mohUtil.getDocByNSWCode(oldDoc.getNswCode());

                DocumentDTO documentDTO = documentMapper.toDto(oldDoc);
                documentDTO.setId(documentMOHID);

                String jsonOldDoc = objectMapper.writeValueAsString(documentDTO);
                requestEditDoc.setDocData(jsonOldDoc);

                action = ProcessActionDocEnum.AMENDED_PENDING_ACCEPTANCE.name();
            } else {
                action = ProcessActionDocEnum.WAIT_FOR_APPROVE.name();
            }

            oldAttachmentsByStt = oldDoc.getDocAttachmentLists().stream()
                .collect(Collectors.toMap(DocumentAttachment::getStt, attachment -> attachment));
            documentMapper.customPartialUpdate(oldDoc, documentDetailDto.getDocument());
            if (documentDetailDto.getDocument().getProvince() != null) {
                oldDoc.setProvince(provinceRepository.findById(documentDetailDto.getDocument().getProvince().getId()).orElseThrow(() -> new EntityNotFoundException("Tỉnh / thành phố không tồn tại")));
            }
            if (documentDetailDto.getDocument().getWard() != null) {
                oldDoc.setWard(wardRepository.findById(documentDetailDto.getDocument().getWard().getId()).orElseThrow(() -> new EntityNotFoundException("Phường / xã không tồn tại")));
            }
            if (documentDetailDto.getDocument().getProductionProvince() != null) {
                oldDoc.setProductionProvince(provinceRepository.findById(documentDetailDto.getDocument().getProductionProvince().getId()).orElseThrow(() -> new EntityNotFoundException("Tỉnh / thành phố không tồn tại")));
            }
            if (documentDetailDto.getDocument().getProductionWard() != null) {
                oldDoc.setProductionWard(wardRepository.findById(documentDetailDto.getDocument().getProductionWard().getId()).orElseThrow(() -> new EntityNotFoundException("Phường / xã không tồn tại")));
            }

            Document savedCurrentDoc = documentRepository.save(oldDoc);
            saveHistory(
                savedCurrentDoc,
                action,
                "Doanh nghiệp cập nhật thủ tục số " + code,
                "Doanh nghiệp cập nhật thủ tục số " + code,
                "",
                true,
                true
            );
            entityClass.setDocument(savedCurrentDoc);

        }

        List<DocumentDetailAttachments> updatedDetailAttachments = new ArrayList<>();
        List<DocumentDetailAttachmentsDto> documentDetailAttachmentsDtos = new ArrayList<>();
        entityClass = saveTypedDetail(documentTypeCode, entityClass);
        try {
            if (typedDto instanceof HasDetailAttachmentDto detailAttachmentDto && entityClass instanceof HasDetailAttachment detailAttachment) {
                if (detailAttachmentDto.getDocumentDetailAttachmentsDto() != null && !detailAttachmentDto.getDocumentDetailAttachmentsDto().isEmpty()) {
                    int maxSttDetail = oldDetailAttachmentsByStt.keySet().stream()
                        .mapToInt(Integer::intValue)
                        .max()
                        .orElse(0);
                    AtomicInteger sttAtomic = new AtomicInteger(maxSttDetail + 1);

                    for (DocumentDetailAttachmentsDto dto : detailAttachmentDto.getDocumentDetailAttachmentsDto()) {
                        DocumentDetailAttachments updatedDetailAttachment;
                        // có stt => cập nhật không có stt => thêm mới
                        if (dto.getStt() != null) {
                            int stt = dto.getStt();
                            updatedDetailAttachment = processDocumentDetailAttachment(dto, sttAtomic, documentTypeCode, entityClass.getDocument().getNswCode());
                            updatedDetailAttachment.setStt(stt);
                            oldDetailAttachmentsByStt.remove(stt);
                        } else {
                            updatedDetailAttachment = processDocumentDetailAttachment(dto, sttAtomic, documentTypeCode, entityClass.getDocument().getNswCode());
                        }

                        updatedDetailAttachments.add(updatedDetailAttachment);
                    }

                    updatedDetailAttachments.addAll(oldDetailAttachmentsByStt.values());
                    //lưu id của thủ tục có DetailAttachment bên trong như: 01,09
                    detailAttachment.addDetailAttachment(updatedDetailAttachments);
                    documentDetailAttachmentsDtos = documentDetailAttachmentsMapper.toDto(updatedDetailAttachments);

                } else {
                    List<DocumentDetailAttachments> documentDetailAttachments = documentDetailAttachmentsRepository.findByOwnerId(detailAttachment.getId());
                    documentDetailAttachmentsDtos = documentDetailAttachmentsMapper.toDto(documentDetailAttachments);
                }
            }

            if (documentDetailDto.getDocument().getDocAttachmentLists() != null && !documentDetailDto.getDocument().getDocAttachmentLists().isEmpty()) {
                int maxSttAttachment = oldAttachmentsByStt.keySet().stream()
                    .mapToInt(Integer::intValue)
                    .max()
                    .orElse(0);
                AtomicInteger sttAtomic = new AtomicInteger(maxSttAttachment + 1);

                Set<DocumentAttachment> updatedAttachments = new HashSet<>();

                for (DocumentAttachmentDTO dto : documentDetailDto.getDocument().getDocAttachmentLists()) {
                    DocumentAttachment updatedAttachment;
                    if (dto.getStt() != null) {
                        int stt = dto.getStt();
                        updatedAttachment = processDocumentAttachment(dto, sttAtomic, documentTypeCode, entityClass.getDocument().getNswCode());
                        updatedAttachment.setStt(stt);
                        // Xóa stt đã xử lý khỏi file cũ
                        oldAttachmentsByStt.remove(stt);
                    } else {
                        updatedAttachment = processDocumentAttachment(dto, sttAtomic, documentTypeCode, entityClass.getDocument().getNswCode());
                    }
                    updatedAttachments.add(updatedAttachment);
                }

                updatedAttachments.addAll(oldAttachmentsByStt.values());

                entityClass.getDocument().setDocAttachmentLists(updatedAttachments);

            } else {
                List<DocumentAttachment> documentAttachments = documentAttachmentRepository.findAllByDocument_Id(entityClass.getDocument().getId());
                entityClass.getDocument().setDocAttachmentLists(new HashSet<>(documentAttachments));
            }

            if (isReqEdiDoc) {
                newDoc1 = objectMapper.readValue(
                    objectMapper.writeValueAsString(entityClass.getDocument()),
                    Document.class
                );

                Map<String, Object> changes = objectDiffUtil.diffObjects(oldDoc1, newDoc1);
                //Xóa những trường không cần thiết
                changes.remove("histories");
                requestEditDoc.setChangeInfo(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(changes));


                DocumentDTO documentDTO = documentMapper.toDto(entityClass.getDocument());
                documentDTO.setId(documentMOHID);

                String jsonNewDoc = objectMapper.writeValueAsString(documentDTO);
                requestEditDoc.setDocDataEdit(jsonNewDoc);

                //Thanhqn: Gọi sang MOH để lưu thoông tin sự thay đổi document trạng thái yêu cầu sửa đổi bổ sung
                requestEditDoc.setDocument(entityClass.getDocument());
                requestEditDocRepository.save(requestEditDoc);

                RequestEditDocDTO requestEditDocDTO = requestEditDocMapper.toDto(requestEditDoc);
                requestEditDocDTO.getDocument().setId(documentMOHID);

                if (!mohUtil.sendReqEditDoctoMOH(requestEditDocDTO)) {
                    throw new IllegalStateException("Gửi request Edit Document tới MOH thất bại!");
                }
            }

            //Datpt: Lưu ảnh chữ ký form
            if(documentDetailDto.getDocument().getSignatureFileBase64Content() != null){
                FileDataDTO fileDataDTO = FileDataDTO.builder()
                    .documentType("signature")
                    .nswCode(entityClass.getDocument().getNswCode())
                    .fileName("signature_"+entityClass.getDocument().getNswCode())
                    .base64Data(documentDetailDto.getDocument().getSignatureFileBase64Content())
                    .build();
                FileDataResponse fileDataResponse;
                if(documentDetailDto.getDocument().getSignatureIdInFileServer() != null){
                    fileDataResponse = fileServerUtil.updateFile(documentDetailDto.getDocument().getSignatureIdInFileServer(), fileDataDTO);
                }else{
                    fileDataResponse = fileServerUtil.uploadFile(fileDataDTO);
                }
                entityClass.getDocument().setSignatureIdInFileServer(fileDataResponse.getId());
            }
        } catch (Exception e) {
            if (entityClass.getDocument().getId() != null) {
                saveHistory(
                    entityClass.getDocument(),
                    ProcessActionDocEnum.REFUSE.name(),
                    "Thủ tục số " + code,
                    "Lỗi thủ tục số " + code,
                    e.getMessage(),
                    false,
                    false
                );
            }
            throw new IllegalArgumentException(e.getMessage());
        }

//        Map<String, Object> attachmentChanges = objectDiffUtil.diffObjects(
//            oldDoc1.getDocAttachmentLists(),
//            entityClass.getDocument().getDocAttachmentLists()
//        );

        Class<?> typeEntity = DOCUMENT_TYPE_TO_CLASS.get(documentTypeCode);
        Object detailDto = mapToDto(documentTypeCode, typeEntity.cast(entityClass));

        // Lấy base64 của DetailAttachment
        if (typedDto instanceof HasDetailAttachmentDto detailAttachmentDtoRequest && detailDto instanceof HasDetailAttachmentDto detailAttachmentDtoResponse) {
            if (detailAttachmentDtoRequest.getDocumentDetailAttachmentsDto().isEmpty()) {
                for (DocumentDetailAttachmentsDto attachmentsDto : documentDetailAttachmentsDtos) {
                    UUID idFile = attachmentsDto.getIdInFileServer();
                    attachmentsDto.setFileBase64Content(getBase64File(idFile));
                }
                detailAttachmentDtoResponse.setDocumentDetailAttachmentsDto(documentDetailAttachmentsDtos);
            }

            if (!detailAttachmentDtoRequest.getDocumentDetailAttachmentsDto().isEmpty()) {
                List<DocumentDetailAttachmentsDto> detailAttachmentsDtosRequest = detailAttachmentDtoRequest.getDocumentDetailAttachmentsDto();

                Map<Integer, DocumentDetailAttachmentsDto> mapDtoByStt = detailAttachmentsDtosRequest.stream()
                    .filter(dto -> dto.getStt() != null)
                    .collect(Collectors.toMap(DocumentDetailAttachmentsDto::getStt, dto -> dto));

                for (DocumentDetailAttachmentsDto attachmentsDto : documentDetailAttachmentsDtos) {
                    Integer stt = attachmentsDto.getStt();
                    if (stt != null && mapDtoByStt.containsKey(stt)) {
                        String newBase64 = mapDtoByStt.get(stt).getFileBase64Content();
                        if (newBase64 != null) {
                            attachmentsDto.setFileBase64Content(newBase64);
                        }
                    } else {
                        attachmentsDto.setFileBase64Content(getBase64File(attachmentsDto.getIdInFileServer()));
                    }
                }
                detailAttachmentDtoResponse.setDocumentDetailAttachmentsDto(documentDetailAttachmentsDtos);
            }
        }

        DocumentProcessorDto document = documentMapper.toDtoProcessor(entityClass.getDocument());
        List<DocumentAttachmentDTO> listAttachment = this.documentAttachmentMapper.toDto(entityClass.getDocument().getDocAttachmentLists().stream().toList());
        //Nếu đã có file trong db
        if (!listAttachment.isEmpty()) {
            //Nếu không upload file mới
            if (documentDetailDto.getDocument().getDocAttachmentLists().isEmpty()) {
                for (DocumentAttachmentDTO attachmentDTO : listAttachment) {
                    UUID idFile = attachmentDTO.getIdInFileServer();
                    attachmentDTO.setFileBase64Content(getBase64File(idFile));
                }
            }
            //Nếu upload file mới
            if (!documentDetailDto.getDocument().getDocAttachmentLists().isEmpty()) {
                List<DocumentAttachmentDTO> listAttachmentDto = documentDetailDto.getDocument().getDocAttachmentLists().stream().toList();

                Map<Integer, DocumentAttachmentDTO> mapDtoByStt = listAttachmentDto.stream()
                    .filter(dto -> dto.getStt() != null)
                    .collect(Collectors.toMap(DocumentAttachmentDTO::getStt, dto -> dto));

                for (DocumentAttachmentDTO attachmentDTO : listAttachment) {
                    Integer stt = attachmentDTO.getStt();
                    if (stt != null && mapDtoByStt.containsKey(stt)) {
                        String newBase64 = mapDtoByStt.get(stt).getFileBase64Content();
                        if (newBase64 != null) {
                            attachmentDTO.setFileBase64Content(newBase64);
                        }
                    } else {
                        attachmentDTO.setFileBase64Content(getBase64File(attachmentDTO.getIdInFileServer()));
                    }
                }
            }

            document.setDocAttachmentLists(new HashSet<>(listAttachment));
        }
//        //TODO: Datpt: kiểm tra đã ký chưa (đính kèm ảnh chữ ký)
//        if(documentDetailDto.getDocument().getSignatureFileBase64Content() != null){
//            if(documentDetailDto.getDocument().getSignatureIdInFileServer() == null){
//                document.setSignatureFileBase64Content(documentDetailDto.getDocument().getSignatureFileBase64Content());
//            }
//        }

        return DocumentDetailDto.builder()
            .detailData(detailDto)
            .document(document)
            .build();
    }


    //ThanhQn: 12/8/2025
    @Override
    @Transactional
    public DocumentDetailDto duplicateDocument(UUID originalId) {
        Document newDoc = new Document();
        Object detailDto = null;
        DocumentProcessorDto res = new DocumentProcessorDto();
        try {
            //Duplicate document
            Document originalDocument = documentRepository.findById(originalId)
                .orElseThrow(() -> new RuntimeException("Document " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

            String documentTypeCode = originalDocument.getLoaiThuTuc();
            String code = DOCUMENT_TYPE_TO_NSW_CODE.get(documentTypeCode);

            newDoc.setLoaiThuTuc(originalDocument.getLoaiThuTuc());
            newDoc.setAddress(originalDocument.getAddress());
            newDoc.setCompanyName(originalDocument.getCompanyName());
            newDoc.setCompanyCode(originalDocument.getCompanyCode());
            newDoc.setRepresentativeName(originalDocument.getRepresentativeName());
            newDoc.setProductionAddress(originalDocument.getProductionAddress());
            newDoc.setTenThuTuc(originalDocument.getTenThuTuc());
            newDoc.setStatus(null);
            newDoc.setProvince(originalDocument.getProvince());
            newDoc.setWard(originalDocument.getWard());
            newDoc.setProductionProvince(originalDocument.getProductionProvince());
            newDoc.setProductionWard(originalDocument.getProductionWard());
            newDoc.setCompanyEmail(originalDocument.getCompanyEmail());
            newDoc.setCompanyPhoneNumber(originalDocument.getCompanyPhoneNumber());
            newDoc.setCompanyNameSymbol(originalDocument.getCompanyNameSymbol());
            newDoc.setSignPlace(originalDocument.getSignPlace());

            setMoreField(newDoc, documentTypeCode);

            Document savedNewDoc = documentRepository.save(newDoc);
            saveHistory(
                savedNewDoc,
                ProcessActionDocEnum.WAIT_FOR_APPROVE.name(),
                "Doanh nghiệp lưu thủ tục số " + code,
                "Doanh nghiệp lưu thủ tục số " + code,
                "",
                true,
                true
            );

            //Duplicate document_01,04...
            //Lấy class tương ứng Document Type
            Class<? extends AbstractDocumentDetail> detailClass = DOCUMENT_TYPE_TO_CLASS.get(documentTypeCode);
            if (detailClass == null) {
                throw new RuntimeException("Không tìm thấy entity class cho loại: " + documentTypeCode);
            }
            IAbstractDocumentDetailRepository<?> bean = getBeanRepo(documentTypeCode);

            //Tìm kiếm Document type theo repo tương ứng
            AbstractDocumentDetail rawDetail = bean
                .findOneByDocument_Id(originalDocument.getId())
                .orElseThrow(() -> new RuntimeException("Document " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

            if (!detailClass.isInstance(rawDetail)) {
                throw new RuntimeException("Dữ liệu không đúng kiểu. Mong muốn: " + detailClass + ", nhận được: " + rawDetail.getClass());
            } else {
                Object typeDetail = detailClass.cast(rawDetail);
                detailDto = mapToDto(documentTypeCode, typeDetail);
            }

            AbstractDocumentDetail newDetail = detailClass.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(rawDetail, newDetail, "id", "document");

            newDetail.setDocument(savedNewDoc);

            saveTypedDetail(documentTypeCode, newDetail);

            // Duplicate Attachments
            List<DocumentAttachment> attachments = documentAttachmentRepository.findAllByDocument_Id(originalDocument.getId());
            List<DocumentAttachment> newAttachments = attachments.stream().map(att -> {
                DocumentAttachment newAtt = new DocumentAttachment();
                BeanUtils.copyProperties(att, newAtt, "id", "document");
                newAtt.setDocument(savedNewDoc);
                return newAtt;
            }).toList();

            documentAttachmentRepository.saveAll(newAttachments);
            res = documentMapper.toDtoProcessor(newDoc);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return DocumentDetailDto.builder()
            .detailData(detailDto)
            .document(res)
            .build();
    }

    //Thanhqn 13/08/2025
    @Override
    @Transactional
    public Boolean deleteDocument(UUID documentId) {
        Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new RuntimeException(
                "Document " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND
            ));

        if (document.getSignDate() != null) {
            throw new RuntimeException(
                "Document " + AppConstant.ResponseConstant.MessageConstant.ErrorMessage.CANT_DELETE_DOC
            );
        }

        // Xóa history
        documentHistoryRepository.deleteAllByDocument_Id(documentId);

        // Xóa attachment
        documentAttachmentRepository.deleteAllByDocument_Id(documentId);

        // Xóa detail theo loại thủ tục
        IAbstractDocumentDetailRepository<?> bean = getBeanRepo(document.getLoaiThuTuc());
        bean.deleteAllByDocument_Id(documentId);

        // Xóa document chính
        documentRepository.delete(document);

        return true;
    }

    @SuppressWarnings("unchecked")
    private <T extends AbstractDocumentDetail> T saveTypedDetail(String documentTypeCode, AbstractDocumentDetail instance) {
        IAbstractDocumentDetailRepository<T> repo = getBeanRepo(documentTypeCode);
        return repo.save((T) instance);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void saveHistory(Document document, String action, String title, String content, String reason, Boolean isCallNsw, Boolean isSuccess) {
        DocumentHistory documentHistory = new DocumentHistory();
        documentHistory.setDocument(document);
        documentHistory.setAction(action);
        documentHistory.setTitle(title);
        documentHistory.setContent(content);
        documentHistory.setReason(reason);
        documentHistory.setIsCallNsw(isCallNsw);
        documentHistory.setIsSuccess(isSuccess);
        documentHistory.setProcessingTime(Instant.now());
        documentHistory.setProcessorName(ServiceMessageConstant.NSW_NAME);
        documentHistoryRepository.save(documentHistory);
    }

    private void setMoreField(Document newDoc, String documentTypeCode) {
        String username = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new UsernameNotFoundException("User không tồn tại"));

        newDoc.setRepresentativeName(username);
        newDoc.setNswCode(generateLicenseNumberUtil.generateNumber("ATTP", "000.00.11.G18-${YY}${MM}${DD}-${STT}"));
        LoaiThuTucEnum loaiThuTucEnum = LoaiThuTucEnum.fromValue(documentTypeCode);
        if (loaiThuTucEnum != null) {
            newDoc.setTenThuTuc(loaiThuTucEnum.getTen());
            newDoc.setLoaiThuTuc(documentTypeCode);
        } else {
            throw new RuntimeException("Không có mã hồ sơ");
        }
        newDoc.setLastModifiedTime(Instant.now());
        newDoc.setModifiedDate(Instant.now());
    }

    @SuppressWarnings("unchecked")
    private <T extends AbstractDocumentDetail> IAbstractDocumentDetailRepository<T> getBeanRepo(String documentTypeCode) {
        IAbstractDocumentDetailRepository<T> bean;
        if (MAP_DocumentType__Bean.containsKey(documentTypeCode)) {
            bean = (IAbstractDocumentDetailRepository<T>) MAP_DocumentType__Bean.get(documentTypeCode);
        } else {
            bean = (IAbstractDocumentDetailRepository<T>) applicationContext.getBean(Map_DocumentType__BeanName.get(documentTypeCode), IAbstractDocumentDetailRepository.class);
            MAP_DocumentType__Bean.put(documentTypeCode, bean);
        }
        return bean;
    }

    private <D, E> D mapToDto(String documentTypeCode, E entity) {
        EntityMapper<D, E> mapper = getMapper(documentTypeCode);
        return mapper.toDto(entity);
    }

    private <D, E> E mapToEntity(String documentTypeCode, D dto) {
        EntityMapper<D, E> mapper = getMapper(documentTypeCode);
        return mapper.toEntity(dto);
    }

    @SuppressWarnings("unchecked")
    private <D, E> EntityMapper<D, E> getMapper(String documentTypeCode) {
        Class<? extends EntityMapper<?, ?>> mapperClass = DOCUMENT_TYPE_TO_CLASS_MAPPER.get(documentTypeCode);
        if (mapperClass == null) {
            throw new IllegalArgumentException("Không tìm thấy mapper cho loại: " + documentTypeCode);
        }

        return (EntityMapper<D, E>) applicationContext.getBean(mapperClass);
    }

    private DocumentDetailAttachments processDocumentDetailAttachment(DocumentDetailAttachmentsDto dto, AtomicInteger sttAtomic, String documentTypeCode, String nswCode) {
        DocumentDetailAttachments detailAttachments;

        if (dto.getId() != null) {
            detailAttachments = documentDetailAttachmentsRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("DocumentDetailAttachments không tồn tại"));

            if (dto.getFileBase64Content() != null) {
                FileDataDTO fileDataDTO = FileDataDTO.builder()
                    .documentType(documentTypeCode)
                    .nswCode(nswCode)
                    .base64Data(dto.getFileBase64Content())
                    .fileName(dto.getFileName())
                    .build();
                FileDataResponse fileDataResponse = fileServerUtil.updateFile(dto.getIdInFileServer(), fileDataDTO);
                detailAttachments.setFileName(dto.getFileName());
                detailAttachments.setExtension(FileNameUtils.getExtension(dto.getFileName()));
                detailAttachments.setIdInFileServer(fileDataResponse.getId());
            }
        } else {
            detailAttachments = documentDetailAttachmentsMapper.toEntity(dto);
            detailAttachments.setExtension(FileNameUtils.getExtension(dto.getFileName()));
            detailAttachments.setStt(sttAtomic.getAndIncrement());

            FileDataDTO fileDataDTO = FileDataDTO.builder()
                .documentType(documentTypeCode)
                .nswCode(nswCode)
                .base64Data(dto.getFileBase64Content())
                .fileName(dto.getFileName())
                .build();
            FileDataResponse fileDataResponse = fileServerUtil.uploadFile(fileDataDTO);
            detailAttachments.setExtension(FileNameUtils.getExtension(dto.getFileName()));
            detailAttachments.setIdInFileServer(fileDataResponse.getId());
        }

        return documentDetailAttachmentsRepository.save(detailAttachments);
    }

    private DocumentAttachment processDocumentAttachment(DocumentAttachmentDTO dto, AtomicInteger sttAtomic, String documentTypeCode, String nswCode) {
        DocumentAttachment attachment;

        if (dto.getId() != null) {
            // Cập nhật DocumentAttachment hiện có
            attachment = documentAttachmentRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("DocumentAttachment không tồn tại"));
            if (dto.getFileBase64Content() != null) {
                FileDataDTO fileDataDTO = FileDataDTO.builder()
                    .documentType(documentTypeCode)
                    .nswCode(nswCode)
                    .base64Data(dto.getFileBase64Content())
                    .fileName(dto.getFileName())
                    .build();
                FileDataResponse fileDataResponse = fileServerUtil.updateFile(dto.getIdInFileServer(), fileDataDTO);
                attachment.setFileName(dto.getFileName());
                attachment.setExtension(FileNameUtils.getExtension(dto.getFileName()));
                attachment.setLink(BASE_URL_FILE_SERVICE + "/files/get?id=" + fileDataResponse.getId());
                attachment.setIdInFileServer(fileDataResponse.getId());
            }
        } else {
            // Tạo mới DocumentAttachment
            attachment = documentAttachmentMapper.toEntity(dto);
            attachment.setExtension(FileNameUtils.getExtension(dto.getFileName()));
            attachment.setStt(sttAtomic.getAndIncrement());
            attachment.setDocAttachmentTypeCode(dto.getDocAttachmentTypeCode());

            FileDataDTO fileDataDTO = FileDataDTO.builder()
                .documentType(documentTypeCode)
                .nswCode(nswCode)
                .base64Data(dto.getFileBase64Content())
                .fileName(dto.getFileName())
                .build();
            FileDataResponse fileDataResponse = fileServerUtil.uploadFile(fileDataDTO);
            attachment.setLink(BASE_URL_FILE_SERVICE + "/files/get?id=" + fileDataResponse.getId());
            attachment.setIdInFileServer(fileDataResponse.getId());
        }

        return documentAttachmentRepository.save(attachment);
    }

    private String getBase64File(UUID idFileServer) {
        return fileServerUtil.base64File(idFileServer);
    }

    private List<DocumentProcessorDto> checkResultEachDocument(Page<Document> documentPage) {
        List<UUID> documentIdHasDocumentResult = this.documentResultRepository.getAllDocumentIdByDocumentIds(
            documentPage.getContent().stream().map(Document::getId).collect(Collectors.toSet())
        );

        return documentPage.getContent().stream().map(ele -> {
            DocumentProcessorDto element = this.documentMapper.toDtoProcessor(ele);
            if (documentIdHasDocumentResult.contains(ele.getId()))
                element.setIsHasDocumentResult(true);
            return element;
        }).toList();
    }
}
