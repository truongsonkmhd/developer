package vn.gov.moit.service.mapper.custom;

import org.mapstruct.*;
import vn.gov.moit.domain.*;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.LicenseBorderGateDTO;
import vn.gov.moit.service.dto.LicenseDrugPrecursorDTO;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.custom.response.LicenseCustomResponseDto;
import vn.gov.moit.service.mapper.EntityMapper;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface LicenseCustomResponseMapper extends EntityMapper<LicenseCustomResponseDto, License> {

    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userId")
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    @Mapping(target = "borderGateLists", source = "borderGateLists", qualifiedByName = "borderGateIdSet")
    @Mapping(target = "drugPrecursorLists", source = "drugPrecursorLists", qualifiedByName = "drugPrecursorIdSet")
    LicenseCustomResponseDto toDto(License s);

//    @Mapping(target = "removeBorderGateList", ignore = true)
//    License toEntity(LicenseCustomResponseDto licenseDTO);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDtoDocumentId(Document document);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("borderGateId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseBorderGateDTO toDtoBorderGateId(LicenseBorderGate licenseBorderGate);

    @Named("drugPrecursorId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseDrugPrecursorDTO toDtoDrugPrecursor(LicenseDrugPrecursor licenseDrugPrecursor);

    @Named("borderGateIdSet")
    default List<LicenseBorderGateDTO> toDtoBorderGateIdSet(Set<LicenseBorderGate> borderGate) {
        return borderGate.stream().map(this::toDtoBorderGateId).collect(Collectors.toList());
    }

    @Named("drugPrecursorIdSet")
    default List<LicenseDrugPrecursorDTO> toDtoDrugPrecursorIdSet(Set<LicenseDrugPrecursor> licenseDrugPrecursors) {
        return licenseDrugPrecursors.stream().map(this::toDtoDrugPrecursor).collect(Collectors.toList());
    }

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userIdEntity")
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "borderGateLists", source = "borderGateLists", qualifiedByName = "borderGateIdSetEntity")
    @Mapping(target = "drugPrecursorLists", source = "drugPrecursorLists", qualifiedByName = "drugPrecursorIdSetEntity")
    @Mapping(target = "removeBorderGateList", ignore = true)
    License toEntity(LicenseCustomResponseDto licenseDTO);


    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toDocumentId(DocumentDTO documentDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toDtoUserId(UserDTO userDTO);

    @Named("borderGateIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseBorderGate toBorderGateId(LicenseBorderGateDTO licenseBorderGateDTO);

    @Named("drugPrecursorIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseDrugPrecursor toDrugPrecursor(LicenseDrugPrecursorDTO licenseDrugPrecursorDTO);

    @Named("borderGateIdSetEntity")
    default Set<LicenseBorderGate> toBorderGateIdSet(List<LicenseBorderGateDTO> licenseBorderGateDTOS) {
        return licenseBorderGateDTOS.stream().map(this::toBorderGateId).collect(Collectors.toSet());
    }

    @Named("drugPrecursorIdSetEntity")
    default Set<LicenseDrugPrecursor> toDrugPrecursorIdSet(List<LicenseDrugPrecursorDTO> licenseDrugPrecursorsDtos) {
        return licenseDrugPrecursorsDtos.stream().map(this::toDrugPrecursor).collect(Collectors.toSet());
    }


    @Override
    default void partialUpdate(License entity, LicenseCustomResponseDto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userIdEntity")
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "borderGateLists", source = "borderGateLists", qualifiedByName = "borderGateIdSetEntity")
    @Mapping(target = "drugPrecursorLists", source = "drugPrecursorLists", qualifiedByName = "drugPrecursorIdSetEntity")
    @Mapping(target = "removeBorderGateList", ignore = true)
    void customPartialUpdate(@MappingTarget License entity, LicenseCustomResponseDto dto);
}
