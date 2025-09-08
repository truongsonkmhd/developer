package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.*;
import vn.gov.moit.service.dto.*;
import vn.gov.moit.service.dto.custom.DocumentProcessorDto;
import vn.gov.moit.service.dto.custom.response.dvc.DocumentSyncDvcDto;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Mapper for the entity {@link Document} and its DTO {@link DocumentDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentMapper extends EntityMapper<DocumentDTO, Document> {
    @Mapping(target = "process", source = "process", qualifiedByName = "processDocId")
    @Mapping(target = "editLicenseProcess", source = "editLicenseProcess", qualifiedByName = "processDocId")
    @Mapping(target = "retrieveLicenseProcess", source = "retrieveLicenseProcess", qualifiedByName = "processDocId")
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseId")
    @Mapping(target = "documentType", source = "documentType", qualifiedByName = "documentTypeId")
    @Mapping(target = "expert", source = "expert", qualifiedByName = "userId")
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userId")
    @Mapping(target = "requestEditLicenseUser", source = "requestEditLicenseUser", qualifiedByName = "userId")
    @Mapping(target = "approveEditLicenseUser", source = "approveEditLicenseUser", qualifiedByName = "userId")
    @Mapping(target = "requestRetrieveLicenseUser", source = "requestRetrieveLicenseUser", qualifiedByName = "userId")
    @Mapping(target = "approveRetrieveLicenseUser", source = "approveRetrieveLicenseUser", qualifiedByName = "userId")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusId")
    @Mapping(target = "nswStatus", source = "nswStatus", qualifiedByName = "nswStatusId")
    @Mapping(target = "province", source = "province", qualifiedByName = "provinceId")
    @Mapping(target = "district", source = "district", qualifiedByName = "districtId")
    @Mapping(target = "ward", source = "ward", qualifiedByName = "wardId")
    @Mapping(target = "productionProvince", source = "productionProvince", qualifiedByName = "provinceId")
    @Mapping(target = "productionDistrict", source = "productionDistrict", qualifiedByName = "districtId")
    @Mapping(target = "productionWard", source = "productionWard", qualifiedByName = "wardId")
    @Mapping(target = "stepStatus", source = "stepStatus", qualifiedByName = "stepStatusId")
    DocumentDTO toDto(Document s);

    @Named("processDocId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProcessDocDTO toDtoProcessDocId(ProcessDoc processDoc);

    @Named("licenseId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseDTO toDtoLicenseId(License license);

    @Named("documentTypeId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentTypeDTO toDtoDocumentTypeId(DocumentType documentType);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("statusId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
//    @Mapping(target = "name", source = "name")
//    @Mapping(target = "code", source = "code")
    StatusDTO toDtoStatusId(Status status);

    @Named("nswStatusId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
//    @Mapping(target = "name", source = "name")
//    @Mapping(target = "code", source = "code")
    NswStatusDTO toDtoNswStatusId(NswStatus nswStatus);

    @Named("provinceId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
//    @Mapping(target = "name", source = "name")
//    @Mapping(target = "code", source = "code")
    ProvinceDTO toDtoProvinceId(Province province);

    @Named("districtId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
//    @Mapping(target = "name", source = "name")
//    @Mapping(target = "code", source = "code")
    DistrictDTO toDtoDistrictId(District district);

    @Named("wardId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
//    @Mapping(target = "name", source = "name")
//    @Mapping(target = "code", source = "code")
    WardDTO toDtoWardId(Ward ward);

    @Named("stepStatusId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StepStatusDTO toDtoStepStatusId(StepStatus stepStatus);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\

    @Mapping(target = "process", source = "process", qualifiedByName = "processDocIdEntity")
    @Mapping(target = "editLicenseProcess", source = "editLicenseProcess", qualifiedByName = "processDocIdEntity")
    @Mapping(target = "retrieveLicenseProcess", source = "retrieveLicenseProcess", qualifiedByName = "processDocIdEntity")
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseIdEntity")
    @Mapping(target = "documentType", source = "documentType", qualifiedByName = "documentTypeIdEntity")
    @Mapping(target = "expert", source = "expert", qualifiedByName = "userIdEntity")
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userIdEntity")
    @Mapping(target = "requestEditLicenseUser", source = "requestEditLicenseUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "approveEditLicenseUser", source = "approveEditLicenseUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "requestRetrieveLicenseUser", source = "requestRetrieveLicenseUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "approveRetrieveLicenseUser", source = "approveRetrieveLicenseUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusIdEntity")
    @Mapping(target = "nswStatus", source = "nswStatus", qualifiedByName = "nswStatusIdEntity")
    @Mapping(target = "province", source = "province", qualifiedByName = "provinceIdEntity")
    @Mapping(target = "district", source = "district", qualifiedByName = "districtIdEntity")
    @Mapping(target = "ward", source = "ward", qualifiedByName = "wardIdEntity")
    @Mapping(target = "productionProvince", source = "productionProvince", qualifiedByName = "provinceIdEntity")
    @Mapping(target = "productionDistrict", source = "productionDistrict", qualifiedByName = "districtIdEntity")
    @Mapping(target = "productionWard", source = "productionWard", qualifiedByName = "wardIdEntity")
    @Mapping(target = "stepStatus", source = "stepStatus", qualifiedByName = "stepStatusIdEntity")
    Document toEntity(DocumentDTO dto);

    @Named("processDocIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProcessDoc toProcessDocId(ProcessDocDTO processDocDTO);

    @Named("licenseIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    License toDtoLicenseId(LicenseDTO licenseDTO);

    @Named("documentTypeIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentType toDtoDocumentTypeId(DocumentTypeDTO documentTypeDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toDtoUserId(UserDTO userDTO);

    @Named("statusIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
//    @Mapping(target = "name", source = "name")
//    @Mapping(target = "code", source = "code")
    Status toDtoStatusId(StatusDTO statusDTO);

    @Named("nswStatusIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
//    @Mapping(target = "name", source = "name")
//    @Mapping(target = "code", source = "code")
    NswStatus toDtoNswStatusId(NswStatusDTO nswStatusDTO);

    @Named("provinceIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
//    @Mapping(target = "name", source = "name")
//    @Mapping(target = "code", source = "code")
    Province toDtoProvinceId(ProvinceDTO provinceDTO);

    @Named("districtIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
//    @Mapping(target = "name", source = "name")
//    @Mapping(target = "code", source = "code")
    District toDtoDistrictId(DistrictDTO districtDTO);

    @Named("wardIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
//    @Mapping(target = "name", source = "name")
//    @Mapping(target = "code", source = "code")
    Ward toDtoWardId(WardDTO wardDTO);

    @Named("stepStatusIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StepStatus toStepStatusId(StepStatusDTO stepStatusDTO);

    @Override
    default void partialUpdate(Document entity, DocumentDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "process", source = "process", qualifiedByName = "processDocIdEntity")
    @Mapping(target = "editLicenseProcess", source = "editLicenseProcess", qualifiedByName = "processDocIdEntity")
    @Mapping(target = "retrieveLicenseProcess", source = "retrieveLicenseProcess", qualifiedByName = "processDocIdEntity")
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseIdEntity")
    @Mapping(target = "documentType", source = "documentType", qualifiedByName = "documentTypeIdEntity")
    @Mapping(target = "expert", source = "expert", qualifiedByName = "userIdEntity")
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userIdEntity")
    @Mapping(target = "requestEditLicenseUser", source = "requestEditLicenseUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "approveEditLicenseUser", source = "approveEditLicenseUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "requestRetrieveLicenseUser", source = "requestRetrieveLicenseUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "approveRetrieveLicenseUser", source = "approveRetrieveLicenseUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusIdEntity")
    @Mapping(target = "nswStatus", source = "nswStatus", qualifiedByName = "nswStatusIdEntity")
    @Mapping(target = "province", source = "province", qualifiedByName = "provinceIdEntity")
    @Mapping(target = "district", source = "district", qualifiedByName = "districtIdEntity")
    @Mapping(target = "ward", source = "ward", qualifiedByName = "wardIdEntity")
    @Mapping(target = "productionProvince", source = "productionProvince", qualifiedByName = "provinceIdEntity")
    @Mapping(target = "productionDistrict", source = "productionDistrict", qualifiedByName = "districtIdEntity")
    @Mapping(target = "productionWard", source = "productionWard", qualifiedByName = "wardIdEntity")
    @Mapping(target = "stepStatus", source = "stepStatus", qualifiedByName = "stepStatusIdEntity")
    void customPartialUpdate(@MappingTarget Document entity, DocumentDTO dto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "companyName", source = "companyName")
    @Mapping(target = "companyCode", source = "companyCode")
    @Mapping(target = "companyFax", source = "companyFax")
    @Mapping(target = "companyPhoneNumber", source = "companyPhoneNumber")
    @Mapping(target = "companyEmail", source = "companyEmail")
    @Mapping(target = "companyNameSymbol", source = "companyNameSymbol")
    @Mapping(target = "address", source = "address")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "nswCode", source = "nswCode")
    @Mapping(target = "tenThuTuc", source = "tenThuTuc")
    @Mapping(target = "loaiThuTuc", source = "loaiThuTuc")
    @Mapping(target = "receiveTime", source = "receiveTime")
    @Mapping(target = "processDeadlineTime", source = "processDeadlineTime")
    @Mapping(target = "lastModifiedTime", source = "lastModifiedTime")
    @Mapping(target = "isCompleted", source = "isCompleted")
    @Mapping(target = "completedTime", source = "completedTime")
    @Mapping(target = "signer", source = "signer")
    @Mapping(target = "signPlace", source = "signPlace")
    @Mapping(target = "signerPosition", source = "signerPosition")
    @Mapping(target = "signDate", source = "signDate")
    @Mapping(target = "signatureIdInFileServer", source = "signatureIdInFileServer")
    @Mapping(target = "productionAddress", source = "productionAddress")
    @Mapping(target = "province", source = "province")
    @Mapping(target = "ward", source = "ward")
    @Mapping(target = "productionProvince", source = "productionProvince")
    @Mapping(target = "productionWard", source = "productionWard")
    @Mapping(target = "docAttachmentLists", ignore = true)
    DocumentProcessorDto toDtoProcessor(Document s);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "docAttachmentLists", ignore = true)
    @Mapping(target = "province", ignore = true)
    @Mapping(target = "ward", ignore = true)
    @Mapping(target = "productionProvince", ignore = true)
    @Mapping(target = "productionWard", ignore = true)
    Document toEntityFromProcessor(DocumentProcessorDto dto);

//    @Named("documentAttachmentEntity")
//    @IterableMapping(qualifiedByName = "singleDocumentAttachmentEntity")
//    Set<DocumentAttachment> toEntity(Set<DocumentAttachmentDTO> dtos);
//
//    @Named("singleDocumentAttachmentEntity")
//    @BeanMapping(ignoreByDefault = true)
//    @Mapping(target = "id", source = "id")
//    @Mapping(target = "fileName", source = "fileName")
//    @Mapping(target = "extension", source = "extension")
//    @Mapping(target = "idInFileServer", source = "idInFileServer")
//    @Mapping(target = "docAttachmentTypeName", source = "docAttachmentTypeName")
//    @Mapping(target = "docAttachmentTypeCode", source = "docAttachmentTypeCode")
//    DocumentAttachment toEntity(DocumentAttachmentDTO dto);

    DocumentSyncDvcDto toDocumentSyncDvcDto(Document document);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    @Mapping(target = "docAttachmentLists", source = "docAttachmentLists", qualifiedByName = "documentAttachmentEntity")
    @Mapping(target = "docAttachmentLists", ignore = true)
    @Mapping(target = "province", ignore = true)
    @Mapping(target = "ward", ignore = true)
    @Mapping(target = "productionProvince", ignore = true)
    @Mapping(target = "productionWard", ignore = true)
    void customPartialUpdate(@MappingTarget Document e, DocumentProcessorDto dto);
}
