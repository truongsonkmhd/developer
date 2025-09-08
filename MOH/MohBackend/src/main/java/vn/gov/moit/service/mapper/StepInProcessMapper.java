package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.mapstruct.*;
import vn.gov.moit.domain.Process;
import vn.gov.moit.domain.StepInProcess;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.UserGroup;
import vn.gov.moit.service.dto.ProcessDTO;
import vn.gov.moit.service.dto.StepInProcessDTO;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.UserGroupDTO;

/**
 * Mapper for the entity {@link StepInProcess} and its DTO {@link StepInProcessDTO}.
 */
@Mapper(componentModel = "spring")
public interface StepInProcessMapper extends EntityMapper<StepInProcessDTO, StepInProcess> {
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userId")
    @Mapping(target = "process", source = "process", qualifiedByName = "processId")
    @Mapping(target = "defaultUser", source = "defaultUser", qualifiedByName = "userId")
    @Mapping(target = "userGroup", source = "userGroup", qualifiedByName = "userGroupId")
    @Mapping(target = "userInSteps", source = "userInSteps", qualifiedByName = "userIdSet")
//    @Mapping(target = "isApprove", source = "isApprove")
    StepInProcessDTO toDto(StepInProcess s);

//    @Mapping(target = "removeUserInSteps", ignore = true)
//    StepInProcess toEntity(StepInProcessDTO stepInProcessDTO);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    UserDTO toDtoUserId(User user);

    @Named("userIdSet")
    default Set<UserDTO> toDtoUserIdSet(Set<User> user) {
        return user.stream().map(this::toDtoUserId).collect(Collectors.toSet());
    }

    @Named("processId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProcessDTO toDtoProcessId(Process process);

    @Named("userGroupId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    UserGroupDTO toDtoUserGroupId(UserGroup userGroup);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\

    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    @Mapping(target = "process", source = "process", qualifiedByName = "processIdEntity")
    @Mapping(target = "defaultUser", source = "defaultUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "userGroup", source = "userGroup", qualifiedByName = "userGroupIdEntity")
    @Mapping(target = "userInSteps", source = "userInSteps", qualifiedByName = "userIdSetEntity")
    @Mapping(target = "rootStepId", source = "rootStepId")
    @Mapping(target = "removeUserInSteps", ignore = true)
    StepInProcess toEntity(StepInProcessDTO stepInProcessDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);

    @Named("userIdSetEntity")
    default Set<User> toUserIdSet(Set<UserDTO> userDTOS) {
        return userDTOS.stream().map(this::toUserId).collect(Collectors.toSet());
    }

    @Named("processIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Process toProcessId(ProcessDTO processDTO);

    @Named("userGroupIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserGroup toUserGroupId(UserGroupDTO userGroupDTO);


    @Override
    default void partialUpdate(StepInProcess entity, StepInProcessDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    @Mapping(target = "process", source = "process", qualifiedByName = "processIdEntity")
    @Mapping(target = "defaultUser", source = "defaultUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "userGroup", source = "userGroup", qualifiedByName = "userGroupIdEntity")
    @Mapping(target = "userInSteps", source = "userInSteps", qualifiedByName = "userIdSetEntity")
    @Mapping(target = "removeUserInSteps", ignore = true)
    void customPartialUpdate(@MappingTarget StepInProcess entity, StepInProcessDTO dto);
}
