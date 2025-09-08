package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.mapstruct.*;
import vn.gov.moit.domain.ProcessDoc;
import vn.gov.moit.domain.StepStatus;
import vn.gov.moit.domain.UserGroup;
import vn.gov.moit.service.dto.ProcessDocDTO;
import vn.gov.moit.service.dto.StepStatusDTO;
import vn.gov.moit.service.dto.UserGroupDTO;

/**
 * Mapper for the entity {@link ProcessDoc} and its DTO {@link ProcessDocDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProcessDocMapper extends EntityMapper<ProcessDocDTO, ProcessDoc> {
    @Mapping(target = "initStepStatus", source = "initStepStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "initNSWWithDrawStatus", source = "initNSWWithDrawStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "approveNSWWithDrawStatus", source = "approveNSWWithDrawStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "initNSWEditStatus", source = "initNSWEditStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "approveNSWEditStatus", source = "approveNSWEditStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "recievePaidInfoNswStatus", source = "recievePaidInfoNswStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "userGroupList", source = "userGroups", qualifiedByName = "userGroupIdSet")
    ProcessDocDTO toDto(ProcessDoc s);

    //    @Mapping(target = "removeUserGroups", ignore = true)
    //    ProcessDoc toEntity(ProcessDocDTO processDocDTO);

    @Named("stepStatusId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StepStatusDTO toDtoStepStatusId(StepStatus stepStatus);

    @Named("userGroupId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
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
    @Mapping(target = "initStepStatus", source = "initStepStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "initNSWWithDrawStatus", source = "initNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWWithDrawStatus", source = "approveNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "initNSWEditStatus", source = "initNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWEditStatus", source = "approveNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "recievePaidInfoNswStatus", source = "recievePaidInfoNswStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "userGroups", source = "userGroupList", qualifiedByName = "userGroupIdSetEntity")
    ProcessDoc toEntity(ProcessDocDTO processDocDTO);

    @Named("stepStatusIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    StepStatus toStepStatusId(StepStatusDTO stepStatusDTO);

    @Named("userGroupIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserGroup toUserGroupId(UserGroupDTO userGroupDTO);

    @Named("userGroupIdSetEntity")
    default Set<UserGroup> toUserGroupIdSet(Set<UserGroupDTO> userGroup) {
        return userGroup.stream().map(this::toUserGroupId).collect(Collectors.toSet());
    }

    default void partialUpdate(ProcessDoc entity, ProcessDocDTO dto) {
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "removeUserGroups", ignore = true)
    @Mapping(target = "initStepStatus", source = "initStepStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "userGroups", source = "userGroupList", qualifiedByName = "userGroupIdSetEntity")
    @Mapping(target = "initNSWWithDrawStatus", source = "initNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWWithDrawStatus", source = "approveNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "initNSWEditStatus", source = "initNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "recievePaidInfoNswStatus", source = "recievePaidInfoNswStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWEditStatus", source = "approveNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    void customPartialUpdate(@MappingTarget ProcessDoc entity, ProcessDocDTO dto);
}
