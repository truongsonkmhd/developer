package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentDrugPrecursor;
import vn.gov.moit.domain.OriginCountry;
import vn.gov.moit.domain.QuantityUnit;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.DocumentDrugPrecursorDTO;
import vn.gov.moit.service.dto.OriginCountryDTO;
import vn.gov.moit.service.dto.QuantityUnitDTO;

/**
 * Mapper for the entity {@link DocumentDrugPrecursor} and its DTO {@link DocumentDrugPrecursorDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentDrugPrecursorMapper extends EntityMapper<DocumentDrugPrecursorDTO, DocumentDrugPrecursor> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    @Mapping(target = "originCountry", source = "originCountry", qualifiedByName = "originCountryId")
    @Mapping(target = "quantityUnit", source = "quantityUnit", qualifiedByName = "quantityUnitId")
    DocumentDrugPrecursorDTO toDto(DocumentDrugPrecursor s);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDtoDocumentId(Document document);

    @Named("originCountryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OriginCountryDTO toDtoOriginCountryId(OriginCountry originCountry);

    @Named("quantityUnitId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    QuantityUnitDTO toDtoQuantityUnitId(QuantityUnit quantityUnit);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "originCountry", source = "originCountry", qualifiedByName = "originCountryIdEntity")
    @Mapping(target = "quantityUnit", source = "quantityUnit", qualifiedByName = "quantityUnitIdEntity")
    DocumentDrugPrecursor toEntity(DocumentDrugPrecursorDTO documentDrugPrecursorDTO);


    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toDtoDocumentId(DocumentDTO documentDTO);

    @Named("originCountryIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OriginCountry toDtoOriginCountryId(OriginCountryDTO originCountryDTO);

    @Named("quantityUnitIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    QuantityUnit toDtoQuantityUnitId(QuantityUnitDTO quantityUnitDTO);

//    @Override
//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
//    @Mapping(target = "originCountry", source = "originCountry", qualifiedByName = "originCountryIdEntity")
//    @Mapping(target = "quantityUnit", source = "quantityUnit", qualifiedByName = "quantityUnitIdEntity")
    default void partialUpdate(DocumentDrugPrecursor entity, DocumentDrugPrecursorDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "originCountry", source = "originCountry", qualifiedByName = "originCountryIdEntity")
    @Mapping(target = "quantityUnit", source = "quantityUnit", qualifiedByName = "quantityUnitIdEntity")
    void customPartialUpdate(@MappingTarget DocumentDrugPrecursor entity, DocumentDrugPrecursorDTO dto);
}
