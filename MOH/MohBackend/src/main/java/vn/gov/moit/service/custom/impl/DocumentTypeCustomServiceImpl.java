package vn.gov.moit.service.custom.impl;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import com.google.common.base.Strings;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.Process;
import vn.gov.moit.repository.BankInfomationRepository;
import vn.gov.moit.repository.DocumentTypeRepository;
import vn.gov.moit.repository.ProcessRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.IDocumentTypeCustomService;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.dto.DocumentTypeDTO;
import vn.gov.moit.service.dto.ProcessDocDTO;
import vn.gov.moit.service.dto.custom.request.search.DocumentTypeSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.mapper.BankInfomationMapper;
import vn.gov.moit.service.mapper.DocumentTypeMapper;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Service
public class DocumentTypeCustomServiceImpl implements IDocumentTypeCustomService {

    DocumentTypeMapper documentTypeMapper;
    BankInfomationMapper bankInfomationMapper;

    DocumentTypeRepository documentTypeRepository;
    BankInfomationRepository bankInfomationRepository;
    ProcessRepository processRepository;

    JwtService jwtService;
    ISearchCustomService searchCustomService;
    FileServerUtil fileServerUtil;

    private final String QR_FOLDER_NAME = "QR_CODE";

    @Transactional(readOnly = true)
    @Override
    public DocumentTypeDTO getByCode(String code) {
        log.debug("getByCode(code: {})", code);
        return this.documentTypeMapper.toDto(this.documentTypeRepository.findByCode(code).orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTypeDTO> getAll() {
        log.debug("getAll(): ");
        return this.documentTypeRepository.findAll().stream().map(this.documentTypeMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DocumentTypeDTO update(DocumentTypeDTO documentTypeDTO) {
        log.debug("update(documentTypeDTO: {}): ", documentTypeDTO);

        DocumentType documentType = documentTypeMapper.toEntity(documentTypeDTO);
        // không cho thay đổi code
        DocumentType oldDocumentType = this.documentTypeRepository.findById(documentType.getId()).orElseThrow();
//                documentType.setCode(oldDocumentType.getCode());

        BankInfomation bankInfomation = null;
        if (documentType.getBankInfo() != null) {
            bankInfomation = documentType.getBankInfo();

            BankInfomation oldBankInfomation = this.bankInfomationRepository.findOneByDocumentType_Id(documentType.getId()).orElse(bankInfomation);

            // lấy lại ID cũ
            bankInfomation.setId(oldBankInfomation.getId());

            if (!Strings.isNullOrEmpty(documentTypeDTO.getBankInfo().getFileBase64Content())) {
                FileDataResponse fileQRDataResponse;
                FileDataDTO fileDataDTO = FileDataDTO.builder()
                    .fileName(bankInfomation.getFileName())
                    .documentType(documentType.getCode())
                    .nswCode(this.QR_FOLDER_NAME)
                    .base64Data(documentTypeDTO.getBankInfo().getFileBase64Content())
                    .isExportToWord(false).build();
                // lưu thông  tin file QR lên fileServer
                if (oldBankInfomation.getIdInFileServer() != null) {      // nếu đã từng lưu lên fileServer thì cần update lại chính file đó
                    fileQRDataResponse = this.fileServerUtil.updateFile(oldBankInfomation.getIdInFileServer(), fileDataDTO);
                } else {      // nếu chưa có thì upload mới
                    fileQRDataResponse = this.fileServerUtil.uploadFile(fileDataDTO);
                }
                bankInfomation.setIdInFileServer(fileQRDataResponse.getId());
            } else {  // nếu ko có dữ liệu file cần truyền lên thì -> xóa file cũ đi
                if (oldBankInfomation.getIdInFileServer() != null) {
                    try {
                        this.fileServerUtil.deleteFile(oldBankInfomation.getIdInFileServer());
                    } catch (Exception ignore) {
                    }
                    bankInfomation.setIdInFileServer(null);
                }
            }
            bankInfomation = this.bankInfomationRepository.save(bankInfomation);
            documentType.setBankInfo(bankInfomation);
        } else {
            // nếu ko chuyền lên và có bankInfomation cũ thì cần xóa đi
            Optional<BankInfomation> bankInfomationOptional = this.bankInfomationRepository.findOneByDocumentType_Id(documentType.getId());
            bankInfomationOptional.ifPresent(infomation -> this.bankInfomationRepository.deleteById(infomation.getId()));
        }

        if (documentType.getProcess() != null) {
            Process process = this.processRepository.findById(documentType.getProcess().getId()).orElse(null);
            documentType.setProcessCode(process.getCode());
            documentType.setProcessName(process.getName());
        } else {
            documentType.setProcessName("");
            documentType.setProcessCode("");
        }
        documentType = documentTypeRepository.save(documentType);
        return documentTypeMapper.toDto(documentType);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(DocumentTypeSearchDto documentTypeSearchDto, Pageable pageable, String... explainFields)
        throws ExecutionException, InterruptedException {
        log.debug("search(documentTypeSearchDto: {}, pageable: {}, explainFields: {}): ", documentTypeSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(
                DocumentType.class,
                documentTypeSearchDto,
                false,
                null,
                DocumentTypeDTO.class,
                pageable,
                explainFields
            );
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAll(DocumentTypeSearchDto documentTypeSearchDto, Pageable pageable, String... explainFields)
        throws ExecutionException, InterruptedException {
        log.debug(
            "searchAll(documentTypeSearchDto: {}, pageable: {}, explainFields: {}): ",
            documentTypeSearchDto,
            pageable,
            explainFields
        );
        return this.searchCustomService.simpleSearch(
                DocumentType.class,
                documentTypeSearchDto,
                true,
                null,
                DocumentTypeDTO.class,
                pageable,
                explainFields
            );
    }

    @Override
    @Transactional
    public DocumentTypeDTO save(DocumentTypeDTO documentTypeDTO) {
        log.debug("Request to save documentType : {}", documentTypeDTO);
        DocumentType documentType = documentTypeMapper.toEntity(documentTypeDTO);

        if(documentType.getBankInfo() != null){
            BankInfomation bankInfomation = documentType.getBankInfo();
            bankInfomation.setId(null);
            // lưu thông  tin file QR lên fileServer
            if(!Strings.isNullOrEmpty(documentTypeDTO.getBankInfo().getFileBase64Content())){
                FileDataResponse fileQRDataResponse = this.fileServerUtil.uploadFile(FileDataDTO.builder()
                    .fileName(bankInfomation.getFileName())
                    .documentType(documentType.getCode())
                    .nswCode(this.QR_FOLDER_NAME)
                    .base64Data(documentTypeDTO.getBankInfo().getFileBase64Content())
                    .isExportToWord(false)
                    .build());
                bankInfomation.setIdInFileServer(fileQRDataResponse.getId());
            }
            bankInfomation = this.bankInfomationRepository.save(bankInfomation);
            documentType.setBankInfo(bankInfomation);
        }

        documentType = documentTypeRepository.save(documentType);
        return documentTypeMapper.toDto(documentType);
    }

    @Override
    @Transactional
    public boolean delete(UUID id) {
        log.debug("delete(id: {}): ", id);
        DocumentType deleteDocumentType =
            this.documentTypeRepository.findById(id).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        User currentUser = this.jwtService.getCurrentUser();
        deleteDocumentType.setDeleted(currentUser);
        deleteDocumentType.setDeletedName(currentUser.getFullName());
        deleteDocumentType.setDeletedDate(Instant.now());
        deleteDocumentType.setIsDeleted(true);

        this.documentTypeRepository.save(deleteDocumentType);
        return true;
    }

    @Override
    @Transactional
    public boolean restore(UUID id) {
        log.debug("restore(id: {}): ", id);
        DocumentType restoreDocumentType =
            this.documentTypeRepository.findById(id).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        restoreDocumentType.setDeleted(null);
        restoreDocumentType.setDeletedName(null);
        restoreDocumentType.setDeletedDate(null);
        restoreDocumentType.setIsDeleted(false);

        this.documentTypeRepository.save(restoreDocumentType);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTypeDTO> getAll(Boolean isDeleted) {
        log.debug("getAll(isDeleted: {}): ", isDeleted);
        if (isDeleted == null) return this.getAll();
        else return this.documentTypeRepository.findAllByIsDeleted(isDeleted).stream().map(this.documentTypeMapper::toDto).toList();
    }
}
