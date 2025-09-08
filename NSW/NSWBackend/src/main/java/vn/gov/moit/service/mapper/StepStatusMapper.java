package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Step;
import vn.gov.moit.domain.StepStatus;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.StepDTO;
import vn.gov.moit.service.dto.StepStatusDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link StepStatus} and its DTO {@link StepStatusDTO}.
 */
@Mapper(componentModel = "spring")
public interface StepStatusMapper extends EntityMapper<StepStatusDTO, StepStatus> {
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userId")
    StepStatusDTO toDto(StepStatus s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\

    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    StepStatus toEntity(StepStatusDTO stepStatusDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);

    default void partialUpdate(StepStatus entity, StepStatusDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    void customPartialUpdate(@MappingTarget StepStatus entity, StepStatusDTO dto);
}
