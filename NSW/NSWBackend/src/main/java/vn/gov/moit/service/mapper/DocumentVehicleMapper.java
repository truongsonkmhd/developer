package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentVehicle;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.DocumentVehicleDTO;

/**
 * Mapper for the entity {@link DocumentVehicle} and its DTO {@link DocumentVehicleDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentVehicleMapper extends EntityMapper<DocumentVehicleDTO, DocumentVehicle> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    DocumentVehicleDTO toDto(DocumentVehicle s);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDtoDocumentId(Document document);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    DocumentVehicle toEntity(DocumentVehicleDTO documentVehicleDTO);

    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toDocumentId(DocumentDTO document);

//    @Override
//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    default void partialUpdate(DocumentVehicle entity, DocumentVehicleDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    void customPartialUpdate(@MappingTarget DocumentVehicle entity, DocumentVehicleDTO dto);
}
