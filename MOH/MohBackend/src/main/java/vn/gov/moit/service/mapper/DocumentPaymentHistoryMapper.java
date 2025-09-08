package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.DocumentPaymentHistory;
import vn.gov.moit.domain.DocumentPaymentInfo;
import vn.gov.moit.service.dto.DocumentPaymentHistoryDTO;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;

/**
 * Mapper for the entity {@link DocumentPaymentHistory} and its DTO {@link DocumentPaymentHistoryDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentPaymentHistoryMapper extends EntityMapper<DocumentPaymentHistoryDTO, DocumentPaymentHistory> {
    @Mapping(target = "documentPaymentInfo", source = "documentPaymentInfo", qualifiedByName = "documentPaymentInfoId")
    DocumentPaymentHistoryDTO toDto(DocumentPaymentHistory s);

    @Named("documentPaymentInfoId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentPaymentInfoDTO toDtoDocumentPaymentInfoId(DocumentPaymentInfo documentPaymentInfo);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    @Mapping(target = "documentPaymentInfo", source = "documentPaymentInfo", qualifiedByName = "documentPaymentInfoEntityId")
    DocumentPaymentHistory toEntity(DocumentPaymentHistoryDTO dto);

    @Named("documentPaymentInfoEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentPaymentInfo toEntityDocumentPaymentInfoId(DocumentPaymentInfoDTO dto);

    // DuowngTora \\

    @Override
    default void partialUpdate(DocumentPaymentHistory entity, DocumentPaymentHistoryDTO dto) {
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "documentPaymentInfo", source = "documentPaymentInfo", qualifiedByName = "documentPaymentInfoEntityId")
    void customPartialUpdate(@MappingTarget DocumentPaymentHistory entity, DocumentPaymentHistoryDTO dto);
}
