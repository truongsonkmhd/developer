package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.mapstruct.*;
import vn.gov.moit.domain.Step;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.StepDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link Step} and its DTO {@link StepDTO}.
 */
@Mapper(componentModel = "spring")
public interface StepMapper extends EntityMapper<StepDTO, Step> {
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userId")
    @Mapping(target = "userInSteps", source = "userInSteps", qualifiedByName = "userIdSet")
    StepDTO toDto(Step s);

//    @Mapping(target = "removeUserInSteps", ignore = true)
//    Step toEntity(StepDTO stepDTO);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    UserDTO toDtoUserId(User user);

    @Named("userIdSet")
    default Set<UserDTO> toDtoUserIdSet(Set<User> user) {
        return user.stream().map(this::toDtoUserId).collect(Collectors.toSet());
    }

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\

    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    @Mapping(target = "removeUserInSteps", ignore = true)
    Step toEntity(StepDTO stepDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    User toUserId(UserDTO userDTO);

    @Named("userIdSetEntity")
    default Set<User> toUserIdSet(Set<UserDTO> userDTOS) {
        return userDTOS.stream().map(this::toUserId).collect(Collectors.toSet());
    }


    @Override
    default void partialUpdate(Step entity, StepDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    @Mapping(target = "removeUserInSteps", ignore = true)
    void customPartialUpdate(@MappingTarget Step entity, StepDTO dto);
}
