package vn.gov.moit.service.custom.impl;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.repository.*;
import vn.gov.moit.service.custom.IStepDocCustomService;
import vn.gov.moit.service.dto.StepDocDTO;
import vn.gov.moit.service.mapper.ProcessDocMapper;
import vn.gov.moit.service.mapper.StepDocMapper;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class StepDocCustomServiceImpl implements IStepDocCustomService {

    ProcessDocRepository processDocRepository;
    StepDocRepository stepDocRepository;
    DocumentRepository documentRepository;
    RequestEditDocRepository requestEditDocRepository;
    RequestWithdrawDocRepository requestWithdrawDocRepository;

    ProcessDocMapper processDocMapper;
    StepDocMapper stepDocMapper;

    @Override
    @Transactional(readOnly = true)
    public List<StepDocDTO> getAllByDocumentAndLoaiQuyTrinh(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinhEnum) {
        log.debug("getAllByDocument(documentId: {})", documentId);
        Document document = this.documentRepository.findById(documentId).orElseThrow(() -> new RuntimeException("Document not found!"));
        boolean isDocPass = document.getIsDocPass() == null || document.getIsDocPass();
        if (loaiQuyTrinhEnum == null) {
            UUID processDocId = null;
            if (document.getIsProcessingEditLicense() != null && document.getIsProcessingEditLicense()) {
                processDocId = document.getEditLicenseProcess().getId();
            } else if (document.getIsProcessingRetrieveLicense() != null && document.getIsProcessingRetrieveLicense()) {
                processDocId = document.getRetrieveLicenseProcess().getId();
            } else {
                processDocId = document.getProcess().getId();
            }
            return this.stepDocMapper.toDto(
                    this.stepDocRepository.findAllByProcessDoc_Id(processDocId)
                        .stream()
                        .filter(ele -> ele.getIsDocPass() == null || ele.getIsDocPass() == isDocPass)
                        .sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess())
                        .toList()
                );
        } else {
            ProcessDoc processDoc = this.getProcessDocByDocumentAndLoaiQuyTrinh(document, loaiQuyTrinhEnum);
            return this.stepDocRepository.findAllByProcessDoc_Id(processDoc.getId())
                .stream()
                .filter(ele -> ele.getIsDocPass() == null || ele.getIsDocPass() == isDocPass)
                .map(this.stepDocMapper::toDto)
                .sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess())
                .collect(Collectors.toList());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public StepDocDTO getCurrentStepDocOfDocumentAndLoaiQuyTrinh(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinhEnum) {
        log.debug("getCurrentStepDocOfDocument(documentId: {})", documentId);
        Document document = this.documentRepository.findById(documentId).orElseThrow(() -> new RuntimeException("Document not found!"));
        StepDoc currentStepDoc = null;
        if (loaiQuyTrinhEnum == null) {
            UUID processDocId = null;
            if (document.getIsProcessingEditLicense() != null && document.getIsProcessingEditLicense()) {
                processDocId = document.getEditLicenseProcess().getId();
            } else if (document.getIsProcessingRetrieveLicense() != null && document.getIsProcessingRetrieveLicense()) {
                processDocId = document.getRetrieveLicenseProcess().getId();
            } else {
                processDocId = document.getProcess().getId();
            }
            currentStepDoc = this.stepDocRepository.findAllByProcessDoc_Id(processDocId)
                .stream()
                .filter(ele -> ele.getIsProcessing())
                .findFirst()
                .orElse(null);
        } else {
            ProcessDoc processDoc = this.getProcessDocByDocumentAndLoaiQuyTrinh(document, loaiQuyTrinhEnum);
            currentStepDoc = this.stepDocRepository.findAllByProcessDoc_Id(processDoc.getId())
                .stream()
                .filter(ele -> ele.getIsProcessing())
                .findFirst()
                .orElse(null);
        }
        if (
            (document.getIsNswRequestEdit() != null && document.getIsNswRequestEdit()) ||
            (document.getIsNswWithdraw() != null && document.getIsNswWithdraw())
        ) {
            return this.convertStepNoFunction(currentStepDoc);
        }

        return this.stepDocMapper.toDto(currentStepDoc);
    }

    @Override
    @Transactional(readOnly = true)
    public StepDocDTO getNextStepDocOfDocumentAndLoaiQuyTrinh(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinhEnum, Boolean isDocPass) {
        log.debug("getNextStepDocOfDocumentAndLoaiQuyTrinh(documentId: {})", documentId);
        Document document = this.documentRepository.findById(documentId).orElseThrow(() -> new RuntimeException("Document not found!"));

        // nếu không truyền isDocPass -> thì lấy từ Document ra

        if (isDocPass == null) isDocPass = document.getIsDocPass() != null ? document.getIsDocPass() : true;
        Boolean finalIsDocPass = isDocPass;

        if (loaiQuyTrinhEnum == null) {
            UUID processDocId = null;
            if (document.getIsProcessingEditLicense() != null && document.getIsProcessingEditLicense()) {
                processDocId = document.getEditLicenseProcess().getId();
            } else if (document.getIsProcessingRetrieveLicense() != null && document.getIsProcessingRetrieveLicense()) {
                processDocId = document.getRetrieveLicenseProcess().getId();
            } else {
                processDocId = document.getProcess().getId();
            }
            List<StepDoc> stepDocList = this.stepDocRepository.findAllByProcessDoc_Id(processDocId);
            StepDoc currentStepDoc = stepDocList.stream().filter(ele -> ele.getIsProcessing()).findFirst().orElse(null);
            if (currentStepDoc == null) return null;
            int nextStepDocStt = currentStepDoc.getSttInProcess() + 1;
            return this.stepDocMapper.toDto(
                    stepDocList
                        .stream()
                        .filter(
                            ele ->
                                ele.getSttInProcess() == nextStepDocStt &&
                                (ele.getIsDocPass() == null || ele.getIsDocPass() == finalIsDocPass)
                        )
                        .findFirst()
                        .orElse(null)
                );
        } else {
            ProcessDoc processDoc = this.getProcessDocByDocumentAndLoaiQuyTrinh(document, loaiQuyTrinhEnum);
            List<StepDoc> stepDocList = this.stepDocRepository.findAllByProcessDoc_Id(processDoc.getId());
            StepDoc currentStepDoc = stepDocList.stream().filter(ele -> ele.getIsProcessing()).findFirst().orElse(null);
            int nextStepDocStt;
            if (LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(loaiQuyTrinhEnum)) {
                if (currentStepDoc == null) return null;
                nextStepDocStt = currentStepDoc.getSttInProcess() + 1;
            } else {
                if (currentStepDoc == null) nextStepDocStt = 1;
                else nextStepDocStt = currentStepDoc.getSttInProcess() + 1;
            }
            return this.stepDocMapper.toDto(
                    stepDocList
                        .stream()
                        .filter(
                            ele ->
                                ele.getSttInProcess() == nextStepDocStt &&
                                (ele.getIsDocPass() == null || ele.getIsDocPass() == finalIsDocPass)
                        )
                        .findFirst()
                        .orElse(null)
                );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<StepDocDTO> getAllCanBeAssignByRequestEditDoc(UUID requestEditDocId) {
        log.debug("getAllCanBeAssignByRequestEditDoc(requestEditDocId: {}): ", requestEditDocId);
        RequestEditDoc requestEditDoc =
            this.requestEditDocRepository.findById(requestEditDocId).orElseThrow(
                    () ->
                        new RuntimeException("RequestEditDoc: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        Document document =
            this.documentRepository.findById(requestEditDoc.getDocument().getId()).orElseThrow(
                    () -> new RuntimeException("Document: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        List<StepDoc> stepDocList = this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId());
        int stepDocStt = requestEditDoc.getStepDocStt();
        return stepDocList
            .stream()
            .filter(ele -> !ele.getIsProcessing() && ele.getSttInProcess() <= stepDocStt && ele.getIsHandleNswRequestEdit())
            .map(stepDoc -> {
                StepDocDTO stepDocDTO = this.stepDocMapper.toDto(stepDoc);
                if (stepDocDTO.getUserInStepDocs() != null && !stepDocDTO.getUserInStepDocs().isEmpty()) {
                    stepDocDTO.setDefaultUser(stepDocDTO.getUserInStepDocs().stream().findFirst().orElse(null));
                }
                stepDocDTO.setUserInStepDocs(Set.of());
                return stepDocDTO;
            })
            .sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess())
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StepDocDTO> getAllCanBeAssignByRequestWithdrawDoc(UUID requestWithdrawDocId) {
        log.debug("getAllCanBeAssignByRequestWithdrawDoc(requestWithdrawDocId: {}): ", requestWithdrawDocId);
        RequestWithdrawDoc requestWithdrawDoc =
            this.requestWithdrawDocRepository.findById(requestWithdrawDocId).orElseThrow(
                    () ->
                        new RuntimeException(
                            "RequestWithdrawDoc: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND
                        )
                );
        Document document =
            this.documentRepository.findById(requestWithdrawDoc.getDocument().getId()).orElseThrow(
                    () -> new RuntimeException("Document: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        List<StepDoc> stepDocList = this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId());
        int stepDocStt = requestWithdrawDoc.getStepDocStt() + 1;
        return stepDocList
            .stream()
            .filter(ele -> !ele.getIsProcessing() && ele.getSttInProcess() <= stepDocStt)
            .map(stepDoc -> {
                StepDocDTO stepDocDTO = this.stepDocMapper.toDto(stepDoc);
                if (stepDocDTO.getUserInStepDocs() != null && !stepDocDTO.getUserInStepDocs().isEmpty()) {
                    stepDocDTO.setDefaultUser(stepDocDTO.getUserInStepDocs().stream().findFirst().orElse(null));
                }
                stepDocDTO.setUserInStepDocs(Set.of());
                return stepDocDTO;
            })
            .sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess())
            .collect(Collectors.toList());
    }

    // utils \\

    /**
     * Clone thông tin StepDoc sang StepDocDto ko clone các chức năng (isRefuseNSWDoc, isReceiveNSWDoc, ...)
     * @param stepDoc
     * @return
     */
    private final List<String> LIST_FIELD_NAME_IS_FUNCTION = Arrays.stream(StepDoc.class.getDeclaredFields())
        .map(ele -> ele.getName())
        .filter(ele -> ele.startsWith("is") && ele.endsWith("Doc"))
        .toList();

    private StepDocDTO convertStepNoFunction(StepDoc stepDoc) {
        if (stepDoc == null) return null;
        StepDocDTO stepDocDTO = new StepDocDTO();
        BeanUtils.copyProperties(stepDoc, stepDocDTO, LIST_FIELD_NAME_IS_FUNCTION.toArray(new String[LIST_FIELD_NAME_IS_FUNCTION.size()]));
        return stepDocDTO;
    }

    /**
     * lấy ProcessDoc qua Document và LoaiQuyTrinh
     * @param document
     * @param loaiQuyTrinhEnum
     * @return
     */
    private ProcessDoc getProcessDocByDocumentAndLoaiQuyTrinh(Document document, LoaiQuyTrinhEnum loaiQuyTrinhEnum) {
        if (LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(loaiQuyTrinhEnum)) {
            return this.processDocRepository.findById(document.getProcess().getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        } else if (LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep.equals(loaiQuyTrinhEnum)) {
            return this.processDocRepository.findById(document.getEditLicenseProcess().getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        } else if (LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep.equals(loaiQuyTrinhEnum)) {
            return this.processDocRepository.findById(document.getRetrieveLicenseProcess().getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        } else {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IS_NOT_DEFINE);
        }
    }
}
