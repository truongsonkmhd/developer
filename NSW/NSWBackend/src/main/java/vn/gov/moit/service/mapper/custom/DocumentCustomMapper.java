package vn.gov.moit.service.mapper.custom;

import org.mapstruct.*;
import vn.gov.moit.domain.*;
import vn.gov.moit.service.dto.*;

import vn.gov.moit.service.dto.custom.response.DocumentCustomResponseDTO;
import vn.gov.moit.service.mapper.EntityMapper;

import java.util.Objects;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface DocumentCustomMapper extends EntityMapper<DocumentCustomResponseDTO, Document> {

    @Mapping(target = "process", source = "process", qualifiedByName = "processDocId")
//    @Mapping(target = "editLicenseProcess", source = "editLicenseProcess", qualifiedByName = "processDocId")
//    @Mapping(target = "retrieveLicenseProcess", source = "retrieveLicenseProcess", qualifiedByName = "processDocId")
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseId")
    @Mapping(target = "documentType", source = "documentType", qualifiedByName = "documentTypeId")
//    @Mapping(target = "expert", source = "expert", qualifiedByName = "userId")
//    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userId")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusId")
    @Mapping(target = "nswStatus", source = "nswStatus", qualifiedByName = "nswStatusId")
    @Mapping(target = "province", source = "province", qualifiedByName = "provinceId")
    @Mapping(target = "district", source = "district", qualifiedByName = "districtId")
    @Mapping(target = "ward", source = "ward", qualifiedByName = "wardId")
    @Mapping(target = "productionProvince", source = "productionProvince", qualifiedByName = "provinceId")
    @Mapping(target = "productionDistrict", source = "productionDistrict", qualifiedByName = "districtId")
    @Mapping(target = "productionWard", source = "productionWard", qualifiedByName = "wardId")
    @Mapping(target = "borderGateLists", ignore = true)
    @Mapping(target = "customFormalityLists", ignore = true)
    @Mapping(target = "vehicleLists", ignore = true)
    @Mapping(target = "drugPrecursorLists", ignore = true)
//    @Mapping(target = "documentAttachmentLists", ignore = true)   // khác tên trường -> ko cần ignore
    DocumentCustomResponseDTO toDto(Document s);

//    @Mapping(target = "borderGateLists", ignore = true)
//    @Mapping(target = "customFormalityLists", ignore = true)
//    @Mapping(target = "vehicleLists", ignore = true)
//    @Mapping(target = "drugPrecursorLists", ignore = true)
////    @Mapping(target = "documentAttachmentLists", ignore = true)   // khác tên trường -> ko cần ignore
//    Document toEntity(WsDocumentDto wsDocumentDto);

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
    StatusDTO toDtoStatusId(Status status);

    @Named("nswStatusId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    NswStatusDTO toDtoNswStatusId(NswStatus nswStatus);

    @Named("provinceId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProvinceDTO toDtoProvinceId(Province province);

    @Named("districtId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DistrictDTO toDtoDistrictId(District district);

    @Named("wardId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    WardDTO toDtoWardId(Ward ward);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\

    @Mapping(target = "process", source = "process", qualifiedByName = "processDocIdEntity")
//    @Mapping(target = "editLicenseProcess", source = "editLicenseProcess", qualifiedByName = "processDocIdEntity")
//    @Mapping(target = "retrieveLicenseProcess", source = "retrieveLicenseProcess", qualifiedByName = "processDocIdEntity")
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseIdEntity")
    @Mapping(target = "documentType", source = "documentType", qualifiedByName = "documentTypeIdEntity")
//    @Mapping(target = "expert", source = "expert", qualifiedByName = "userIdEntity")
//    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userIdEntity")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusIdEntity")
    @Mapping(target = "nswStatus", source = "nswStatus", qualifiedByName = "nswStatusIdEntity")
    @Mapping(target = "province", source = "province", qualifiedByName = "provinceIdEntity")
    @Mapping(target = "district", source = "district", qualifiedByName = "districtIdEntity")
    @Mapping(target = "ward", source = "ward", qualifiedByName = "wardIdEntity")
    @Mapping(target = "productionProvince", source = "productionProvince", qualifiedByName = "provinceIdEntity")
    @Mapping(target = "productionDistrict", source = "productionDistrict", qualifiedByName = "districtIdEntity")
    @Mapping(target = "productionWard", source = "productionWard", qualifiedByName = "wardIdEntity")
    @Mapping(target = "borderGateLists", ignore = true)
    @Mapping(target = "customFormalityLists", ignore = true)
    @Mapping(target = "vehicleLists", ignore = true)
    @Mapping(target = "drugPrecursorLists", ignore = true)
//    @Mapping(target = "documentAttachmentLists", ignore = true)   // khác tên trường -> ko cần ignore
    Document toEntity(DocumentCustomResponseDTO dto);


    @Named("processDocIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProcessDoc toProcessDocId(ProcessDocDTO processDocDTO);

    @Named("licenseIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    License toLicenseId(LicenseDTO licenseDTO);

    @Named("documentTypeIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentType toDocumentTypeId(DocumentTypeDTO documentTypeDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);

    @Named("statusIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Status toStatusId(StatusDTO statusDTO);

    @Named("nswStatusIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    NswStatus toNswStatusId(NswStatusDTO nswStatusDTO);

    @Named("provinceIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Province toProvinceId(ProvinceDTO provinceDTO);

    @Named("districtIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    District toDistrictId(DistrictDTO districtDTO);

    @Named("wardIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Ward toWardId(WardDTO wardDTO);


    @Override
    default void partialUpdate(Document entity, DocumentCustomResponseDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "process", source = "process", qualifiedByName = "processDocIdEntity")
//    @Mapping(target = "editLicenseProcess", source = "editLicenseProcess", qualifiedByName = "processDocIdEntity")
//    @Mapping(target = "retrieveLicenseProcess", source = "retrieveLicenseProcess", qualifiedByName = "processDocIdEntity")
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseIdEntity")
    @Mapping(target = "documentType", source = "documentType", qualifiedByName = "documentTypeIdEntity")
//    @Mapping(target = "expert", source = "expert", qualifiedByName = "userIdEntity")
//    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userIdEntity")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusIdEntity")
    @Mapping(target = "nswStatus", source = "nswStatus", qualifiedByName = "nswStatusIdEntity")
    @Mapping(target = "province", source = "province", qualifiedByName = "provinceIdEntity")
    @Mapping(target = "district", source = "district", qualifiedByName = "districtIdEntity")
    @Mapping(target = "ward", source = "ward", qualifiedByName = "wardIdEntity")
    @Mapping(target = "productionProvince", source = "productionProvince", qualifiedByName = "provinceIdEntity")
    @Mapping(target = "productionDistrict", source = "productionDistrict", qualifiedByName = "districtIdEntity")
    @Mapping(target = "productionWard", source = "productionWard", qualifiedByName = "wardIdEntity")
    @Mapping(target = "borderGateLists", ignore = true)
    @Mapping(target = "customFormalityLists", ignore = true)
    @Mapping(target = "vehicleLists", ignore = true)
    @Mapping(target = "drugPrecursorLists", ignore = true)
    void customPartialUpdate(@MappingTarget Document entity, DocumentCustomResponseDTO dto);
}
