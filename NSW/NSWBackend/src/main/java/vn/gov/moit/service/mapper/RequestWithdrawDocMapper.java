package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.RequestWithdrawDoc;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.RequestWithdrawDocDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link RequestWithdrawDoc} and its DTO {@link RequestWithdrawDocDTO}.
 */
@Mapper(componentModel = "spring")
public interface RequestWithdrawDocMapper extends EntityMapper<RequestWithdrawDocDTO, RequestWithdrawDoc> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    @Mapping(target = "processor", source = "processor", qualifiedByName = "userId")
    RequestWithdrawDocDTO toDto(RequestWithdrawDoc s);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDtoDocumentId(Document document);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "processor", source = "processor", qualifiedByName = "userIdEntity")
    RequestWithdrawDoc toEntity(RequestWithdrawDocDTO requestWithdrawDocDTO);

    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toDocumentId(DocumentDTO document);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO user);

//    @Override
//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
//    @Mapping(target = "processor", source = "processor", qualifiedByName = "userIdEntity")
    default void partialUpdate(RequestWithdrawDoc entity, RequestWithdrawDocDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "processor", source = "processor", qualifiedByName = "userIdEntity")
    void customPartialUpdate(@MappingTarget RequestWithdrawDoc entity, RequestWithdrawDocDTO dto);
}
