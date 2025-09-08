package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.ProcessDoc;
import vn.gov.moit.domain.StepDoc;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.repository.*;
import vn.gov.moit.service.custom.IProcessDocCustomService;
import vn.gov.moit.service.dto.ProcessDocDTO;
import vn.gov.moit.service.dto.StepDocDTO;
import vn.gov.moit.service.dto.UserDTO;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)

@Service
public class ProcessDocCustomServiceImpl implements IProcessDocCustomService {

    DocumentRepository documentRepository;
    ProcessDocRepository processDocRepository;
    StepDocRepository stepDocRepository;
    RequestRetrieveLicenseRepository requestRetrieveLicenseRepository;
    RequestEditLicenseRepository requestEditLicenseRepository;

    @Override
    @Transactional(readOnly = true)
    public ProcessDocDTO getCurrentProcessDocByDocumentAndLoaiQuyTrinh(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinh) {
        log.debug("getCurrentProcessDocByDocumentAndLoaiQuyTrinh(documentId: {})", documentId);
        Document document = this.documentRepository.findById(documentId).orElseThrow(() -> new RuntimeException("Document not found!"));

        ProcessDoc processDoc;
        List<StepDoc> stepDocList;
        if(loaiQuyTrinh == null){
            UUID processDocId = null;
            if(document.getIsProcessingEditLicense() != null && document.getIsProcessingEditLicense()){
                loaiQuyTrinh = LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep;
                processDocId = document.getEditLicenseProcess().getId();
            }else if(document.getIsProcessingRetrieveLicense() != null && document.getIsProcessingRetrieveLicense()){
                loaiQuyTrinh = LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep;
                processDocId = document.getRetrieveLicenseProcess().getId();
            }else{
                loaiQuyTrinh = LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo;
                processDocId = document.getProcess().getId();
            }
            processDoc = this.processDocRepository.findById(processDocId)
                .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        }else{
            processDoc = this.getProcessDocByDocumentAndLoaiQuyTrinh(document, loaiQuyTrinh);
        }
        stepDocList = this.stepDocRepository.findAllByProcessDoc_Id(processDoc.getId())
            .stream().sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess()).toList();
        // nếu là quy trình thu hồi hoặc điều chỉnh giấy phép thì cần thêm 1 bước phía trước
        if(LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep.equals(loaiQuyTrinh) || LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep.equals(loaiQuyTrinh)){
            stepDocList.add(0, this.initStepDocSendRequestEditRetrieveLicense(documentId, loaiQuyTrinh));
        }

        // lấy một số thông tin trong processDoc và StepDoc để tạo kết quả
        ProcessDocDTO result = new ProcessDocDTO();
        BeanUtils.copyProperties(processDoc, result, "userGroupList");
        result.setStepInProcesses(
            stepDocList.stream().map(stepDoc -> {
                StepDocDTO stepDocDTO = new StepDocDTO();
                stepDocDTO.setId(stepDoc.getId());
                stepDocDTO.setName(stepDoc.getName());
                stepDocDTO.setCode(stepDoc.getCode());
                stepDocDTO.setSttInProcess(stepDoc.getSttInProcess());
                stepDocDTO.setIsProcessing(stepDoc.getIsProcessing());
                if(stepDoc.getIsProcessing()){
                    stepDocDTO.setUserInStepDocs(stepDoc.getUserInStepDocs().stream().map(user -> {
                        UserDTO userDTO = new UserDTO();
                        userDTO.setId(user.getId());
                        userDTO.setUserName(user.getUserName());
                        userDTO.setFullName(user.getFullName());
                        userDTO.setEmail(user.getEmail());
                        return userDTO;
                    }).collect(Collectors.toSet()));
                }
                return stepDocDTO;
            }).toList()
        );
        return result;
    }


    // utils \\

    /**
     * lấy ProcessDoc qua Document và LoaiQuyTrinh
     * @param document
     * @param loaiQuyTrinhEnum
     * @return
     */
    private ProcessDoc getProcessDocByDocumentAndLoaiQuyTrinh(Document document, LoaiQuyTrinhEnum loaiQuyTrinhEnum){
        if(LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(loaiQuyTrinhEnum)){
            return this.processDocRepository.findById(document.getProcess().getId())
                .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        }else if(LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep.equals(loaiQuyTrinhEnum)){
            return this.processDocRepository.findById(document.getEditLicenseProcess().getId())
                .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        }else if(LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep.equals(loaiQuyTrinhEnum)){
            return this.processDocRepository.findById(document.getRetrieveLicenseProcess().getId())
                .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        }else{
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IS_NOT_DEFINE);
        }
    }

    private StepDoc initStepDocSendRequestEditRetrieveLicense(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinh){
        StepDoc stepDoc = new StepDoc();
        stepDoc.setIsProcessing(false);
        stepDoc.setSttInProcess(0);
        stepDoc.setCode(loaiQuyTrinh.name());

        if(LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep.equals(loaiQuyTrinh)){
            stepDoc.setName("Đề xuất thu hồi kết quả");
        }else if(LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep.equals(loaiQuyTrinh)){
            stepDoc.setName("Đề xuất điều chỉnh kết quả");
        }
        return stepDoc;
    }
}
