package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.mapstruct.*;
import vn.gov.moit.domain.Process;
import vn.gov.moit.domain.StepStatus;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.UserGroup;
import vn.gov.moit.service.dto.ProcessDTO;
import vn.gov.moit.service.dto.StepStatusDTO;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.UserGroupDTO;

/**
 * Mapper for the entity {@link Process} and its DTO {@link ProcessDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProcessMapper extends EntityMapper<ProcessDTO, Process> {
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userId")
    @Mapping(target = "initStepStatus", source = "initStepStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "initNSWWithDrawStatus", source = "initNSWWithDrawStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "approveNSWWithDrawStatus", source = "approveNSWWithDrawStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "initNSWEditStatus", source = "initNSWEditStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "approveNSWEditStatus", source = "approveNSWEditStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "recievePaidInfoNswStatus", source = "recievePaidInfoNswStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "userGroupList", source = "userGroups", qualifiedByName = "userGroupIdSet")
    ProcessDTO toDto(Process s);

    //    @Mapping(target = "removeUserGroups", ignore = true)
    //    Process toEntity(ProcessDTO processDTO);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("stepStatusId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "code", source = "code")
    StepStatusDTO toDtoStepStatusId(StepStatus stepStatus);

    @Named("userGroupId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    UserGroupDTO toDtoUserGroupId(UserGroup userGroup);

    @Named("userGroupIdSet")
    default Set<UserGroupDTO> toDtoUserGroupIdSet(Set<UserGroup> userGroup) {
        return userGroup.stream().map(this::toDtoUserGroupId).collect(Collectors.toSet());
    }

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\

    @Mapping(target = "removeUserGroups", ignore = true)
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    @Mapping(target = "initStepStatus", source = "initStepStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "initNSWWithDrawStatus", source = "initNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWWithDrawStatus", source = "approveNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "initNSWEditStatus", source = "initNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWEditStatus", source = "approveNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "recievePaidInfoNswStatus", source = "recievePaidInfoNswStatus", qualifiedByName = "stepStatusIdEntity")
    //    @Mapping(target = "userGroupList", source = "userGroups", qualifiedByName = "userGroupIdSet")
    Process toEntity(ProcessDTO processDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);

    @Named("stepStatusIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    //    @Mapping(target = "name", source = "name")
    //    @Mapping(target = "code", source = "code")
    StepStatus toStepStatusId(StepStatusDTO stepStatusDTO);

    @Named("userGroupIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    UserGroup toUserGroupId(UserGroupDTO userGroupDTO);

    @Named("userGroupIdSetEntity")
    default Set<UserGroup> toUserGroupIdSet(Set<UserGroupDTO> userGroupDTOS) {
        return userGroupDTOS.stream().map(this::toUserGroupId).collect(Collectors.toSet());
    }

    @Override
    default void partialUpdate(Process entity, ProcessDTO dto) {
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    @Mapping(target = "initStepStatus", source = "initStepStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "initNSWWithDrawStatus", source = "initNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWWithDrawStatus", source = "approveNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "initNSWEditStatus", source = "initNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWEditStatus", source = "approveNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "recievePaidInfoNswStatus", source = "recievePaidInfoNswStatus", qualifiedByName = "stepStatusIdEntity")
    void customPartialUpdate(@MappingTarget Process entity, ProcessDTO dto);
}
