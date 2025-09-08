package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.BankInfomation;
import vn.gov.moit.domain.DocumentType;
import vn.gov.moit.domain.Process;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.BankInfomationDTO;
import vn.gov.moit.service.dto.DocumentTypeDTO;
import vn.gov.moit.service.dto.ProcessDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link DocumentType} and its DTO {@link DocumentTypeDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentTypeMapper extends EntityMapper<DocumentTypeDTO, DocumentType> {
//    @Mapping(target = "bankInfo", source = "bankInfo", qualifiedByName = "bankInfomationId")
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userId")
    @Mapping(target = "process", source = "process", qualifiedByName = "processId")
    @Mapping(target = "editLicenseProcess", source = "editLicenseProcess", qualifiedByName = "processId")
    @Mapping(target = "retrieveLicenseProcess", source = "retrieveLicenseProcess", qualifiedByName = "processId")
    DocumentTypeDTO toDto(DocumentType s);

//    @Named("bankInfomationId")
//    @BeanMapping(ignoreByDefault = true)
//    @Mapping(target = "id", source = "id")
//    BankInfomationDTO toDtoBankInfomationId(BankInfomation bankInfomation);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("processId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "code", source = "code")
    ProcessDTO toDtoProcessId(Process process);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    @Mapping(target = "process", source = "process", qualifiedByName = "processIdEntity")
    @Mapping(target = "editLicenseProcess", source = "editLicenseProcess", qualifiedByName = "processIdEntity")
    @Mapping(target = "retrieveLicenseProcess", source = "retrieveLicenseProcess", qualifiedByName = "processIdEntity")
    DocumentType toEntity(DocumentTypeDTO documentTypeDTO);


    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);

    @Named("processIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "code", source = "code")
    Process toProcessId(ProcessDTO processDTO);

    @Override
    default void partialUpdate(DocumentType entity, DocumentTypeDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    @Mapping(target = "process", source = "process", qualifiedByName = "processIdEntity")
    @Mapping(target = "editLicenseProcess", source = "editLicenseProcess", qualifiedByName = "processIdEntity")
    @Mapping(target = "retrieveLicenseProcess", source = "retrieveLicenseProcess", qualifiedByName = "processIdEntity")
    void customPartialUpdate(@MappingTarget DocumentType entity, DocumentTypeDTO dto);
}
