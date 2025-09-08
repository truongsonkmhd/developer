package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.GiveBackRequest;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.GiveBackRequestDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link GiveBackRequest} and its DTO {@link GiveBackRequestDTO}.
 */
@Mapper(componentModel = "spring")
public interface GiveBackRequestMapper extends EntityMapper<GiveBackRequestDTO, GiveBackRequest> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    @Mapping(target = "sender", source = "sender", qualifiedByName = "userId")
    @Mapping(target = "processer", source = "processer", qualifiedByName = "userId")
    GiveBackRequestDTO toDto(GiveBackRequest s);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "nswCode", source = "nswCode")
    DocumentDTO toDtoDocumentId(Document document);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "userName", source = "userName")
    @Mapping(target = "fullName", source = "fullName")
    UserDTO toDtoUserId(User user);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\

    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "sender", source = "sender", qualifiedByName = "userIdEntity")
    @Mapping(target = "processer", source = "processer", qualifiedByName = "userIdEntity")
    GiveBackRequest toEntity(GiveBackRequestDTO giveBackRequestDTO);

    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toDocumentId(DocumentDTO document);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO user);


    default void partialUpdate(GiveBackRequest entity, GiveBackRequestDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "sender", source = "sender", qualifiedByName = "userIdEntity")
    @Mapping(target = "processer", source = "processer", qualifiedByName = "userIdEntity")
    void customPartialUpdate(@MappingTarget GiveBackRequest entity, GiveBackRequestDTO dto);
}
