package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentPaymentInfo;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;

/**
 * Mapper for the entity {@link DocumentPaymentInfo} and its DTO {@link DocumentPaymentInfoDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentPaymentInfoMapper extends EntityMapper<DocumentPaymentInfoDTO, DocumentPaymentInfo> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    DocumentPaymentInfoDTO toDto(DocumentPaymentInfo s);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDtoDocumentId(Document document);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    @Mapping(target = "document", source = "document", qualifiedByName = "documentEntityId")
    DocumentPaymentInfo toEntity(DocumentPaymentInfoDTO dto);

    @Named("documentEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toEntityDocumentId(DocumentDTO dto);

    // DuowngTora \\

    @Override
    default void partialUpdate(DocumentPaymentInfo entity, DocumentPaymentInfoDTO dto) {
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentEntityId")
    void customPartialUpdate(@MappingTarget DocumentPaymentInfo entity, DocumentPaymentInfoDTO dto);
}
