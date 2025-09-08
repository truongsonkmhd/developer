package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.mapstruct.*;
import vn.gov.moit.domain.Organization;
import vn.gov.moit.domain.Rank;
import vn.gov.moit.domain.Role;
import vn.gov.moit.domain.Step;
import vn.gov.moit.domain.StepDoc;
import vn.gov.moit.domain.StepInProcess;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.UserGroup;
import vn.gov.moit.service.dto.OrganizationDTO;
import vn.gov.moit.service.dto.RankDTO;
import vn.gov.moit.service.dto.RoleDTO;
import vn.gov.moit.service.dto.StepDTO;
import vn.gov.moit.service.dto.StepDocDTO;
import vn.gov.moit.service.dto.StepInProcessDTO;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.UserGroupDTO;

/**
 * Mapper for the entity {@link User} and its DTO {@link UserDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserMapper extends EntityMapper<UserDTO, User> {
    @Mapping(target = "organization", source = "organization", qualifiedByName = "organizationId")
    @Mapping(target = "rank", source = "rank", qualifiedByName = "rankId")
    @Mapping(target = "userGroups", source = "userGroups", qualifiedByName = "userGroupIdSet")
    @Mapping(target = "roles", source = "roles", qualifiedByName = "roleIdSet")
//    @Mapping(target = "steps", source = "steps", qualifiedByName = "stepIdSet")
//    @Mapping(target = "stepInProcesses", source = "stepInProcesses", qualifiedByName = "stepInProcessIdSet")
//    @Mapping(target = "stepDocs", source = "stepDocs", qualifiedByName = "stepDocIdSet")
    @Mapping(target = "steps", ignore = true)
    @Mapping(target = "stepInProcesses", ignore = true)
    @Mapping(target = "stepDocs", ignore = true)
    UserDTO toDto(User s);

//    @Mapping(target = "removeUserGroups", ignore = true)
//    @Mapping(target = "removeRoles", ignore = true)
//    @Mapping(target = "steps", ignore = true)
//    @Mapping(target = "removeSteps", ignore = true)
//    @Mapping(target = "stepInProcesses", ignore = true)
//    @Mapping(target = "removeStepInProcesses", ignore = true)
//    @Mapping(target = "stepDocs", ignore = true)
//    @Mapping(target = "removeStepDocs", ignore = true)
//    User toEntity(UserDTO userDTO);

    @Named("organizationId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrganizationDTO toDtoOrganizationId(Organization organization);

    @Named("rankId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "textDeligateSign", source = "textDeligateSign")
    @Mapping(target = "textRankSign", source = "textRankSign")
    RankDTO toDtoRankId(Rank rank);

    @Named("userGroupId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserGroupDTO toDtoUserGroupId(UserGroup userGroup);

    @Named("userGroupIdSet")
    default Set<UserGroupDTO> toDtoUserGroupIdSet(Set<UserGroup> userGroup) {
        return userGroup.stream().map(this::toDtoUserGroupId).collect(Collectors.toSet());
    }

    @Named("roleId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    RoleDTO toDtoRoleId(Role role);

    @Named("roleIdSet")
    default Set<RoleDTO> toDtoRoleIdSet(Set<Role> role) {
        return role.stream().map(this::toDtoRoleId).collect(Collectors.toSet());
    }

    @Named("stepId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StepDTO toDtoStepId(Step step);

    @Named("stepIdSet")
    default Set<StepDTO> toDtoStepIdSet(Set<Step> step) {
        return step.stream().map(this::toDtoStepId).collect(Collectors.toSet());
    }

    @Named("stepInProcessId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StepInProcessDTO toDtoStepInProcessId(StepInProcess stepInProcess);

    @Named("stepInProcessIdSet")
    default Set<StepInProcessDTO> toDtoStepInProcessIdSet(Set<StepInProcess> stepInProcess) {
        return stepInProcess.stream().map(this::toDtoStepInProcessId).collect(Collectors.toSet());
    }

    @Named("stepDocId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StepDocDTO toDtoStepDocId(StepDoc stepDoc);

    @Named("stepDocIdSet")
    default Set<StepDocDTO> toDtoStepDocIdSet(Set<StepDoc> stepDoc) {
        return stepDoc.stream().map(this::toDtoStepDocId).collect(Collectors.toSet());
    }

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\

    @Mapping(target = "roles", source = "roles", qualifiedByName = "roleIdSetEntity")
    @Mapping(target = "organization", source = "organization", qualifiedByName = "organizationIdEntity")
    @Mapping(target = "rank", source = "rank", qualifiedByName = "rankIdEntity")
    @Mapping(target = "userGroups", source = "userGroups", qualifiedByName = "userGroupIdSetEntity")
//    @Mapping(target = "steps", source = "steps", qualifiedByName = "stepIdSetEntity")
//    @Mapping(target = "stepInProcesses", source = "stepInProcesses", qualifiedByName = "stepInProcessIdSetEntity")
//    @Mapping(target = "stepDocs", source = "stepDocs", qualifiedByName = "stepDocIdSetEntity")
    @Mapping(target = "removeUserGroups", ignore = true)
    @Mapping(target = "removeRoles", ignore = true)
    @Mapping(target = "steps", ignore = true)
    @Mapping(target = "removeSteps", ignore = true)
    @Mapping(target = "stepInProcesses", ignore = true)
    @Mapping(target = "removeStepInProcesses", ignore = true)
    @Mapping(target = "stepDocs", ignore = true)
    @Mapping(target = "removeStepDocs", ignore = true)
    User toEntity(UserDTO userDTO);


    @Named("roleIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Role toRoleId(RoleDTO roleDTO);


    @Named("roleIdSetEntity")
    default Set<Role> toRoleIdSet(Set<RoleDTO> roleDTOS) {
        return roleDTOS.stream().map(this::toRoleId).collect(Collectors.toSet());
    }

    @Named("organizationIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Organization toOrganizationId(OrganizationDTO organizationDTO);

    @Named("rankIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Rank toRankId(RankDTO rank);

    @Named("userGroupIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserGroup toUserGroupId(UserGroupDTO userGroupDTO);

    @Named("userGroupIdSetEntity")
    default Set<UserGroup> toUserGroupIdSet(Set<UserGroupDTO> userGroupDTOS) {
        return userGroupDTOS.stream().map(this::toUserGroupId).collect(Collectors.toSet());
    }

    @Named("stepIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Step toStepId(StepDTO stepDTO);

    @Named("stepIdSetEntity")
    default Set<Step> toStepIdSet(Set<StepDTO> stepDTOS) {
        return stepDTOS.stream().map(this::toStepId).collect(Collectors.toSet());
    }

    @Named("stepInProcessIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StepInProcess toStepInProcessId(StepInProcessDTO stepInProcessDTO);

    @Named("stepInProcessIdSetEntity")
    default Set<StepInProcess> toStepInProcessIdSet(Set<StepInProcessDTO> stepInProcessDTOS) {
        return stepInProcessDTOS.stream().map(this::toStepInProcessId).collect(Collectors.toSet());
    }

    @Named("stepDocIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StepDoc toStepDocId(StepDocDTO stepDocDTO);

    @Named("stepDocIdSetEntity")
    default Set<StepDoc> toStepDocIdSet(Set<StepDocDTO> stepDocDTOS) {
        return stepDocDTOS.stream().map(this::toStepDocId).collect(Collectors.toSet());
    }


    @Override
    default void partialUpdate(User entity, UserDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "roles", source = "roles", qualifiedByName = "roleIdEntity")
    @Mapping(target = "organization", source = "organization", qualifiedByName = "organizationIdEntity")
    @Mapping(target = "userGroups", source = "userGroups", qualifiedByName = "userGroupIdSetEntity")
//    @Mapping(target = "steps", source = "steps", qualifiedByName = "stepIdSetEntity")
//    @Mapping(target = "stepInProcesses", source = "stepInProcesses", qualifiedByName = "stepInProcessIdSetEntity")
//    @Mapping(target = "stepDocs", source = "stepDocs", qualifiedByName = "stepDocIdSetEntity")
    @Mapping(target = "removeUserGroups", ignore = true)
    @Mapping(target = "steps", ignore = true)
    @Mapping(target = "removeSteps", ignore = true)
    @Mapping(target = "stepInProcesses", ignore = true)
    @Mapping(target = "removeStepInProcesses", ignore = true)
    @Mapping(target = "stepDocs", ignore = true)
    @Mapping(target = "removeStepDocs", ignore = true)
    void customPartialUpdate(@MappingTarget User entity, UserDTO dto);
}
