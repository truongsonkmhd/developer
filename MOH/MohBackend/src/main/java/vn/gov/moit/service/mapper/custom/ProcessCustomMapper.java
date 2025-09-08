package vn.gov.moit.service.mapper.custom;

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
import vn.gov.moit.service.dto.custom.request.CreateUpdateProcessDto;
import vn.gov.moit.service.mapper.EntityMapper;

@Mapper(componentModel = "spring")
public interface ProcessCustomMapper extends EntityMapper<CreateUpdateProcessDto, Process> {
    //    @Mapping(target = "stepInProcesses", ignore = true)
    //    @Mapping(target = "userGroups", source = "userGroups", qualifiedByName = "userGroupIdSet")
    @Mapping(target = "initStepStatus", source = "initStepStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "initNSWWithDrawStatus", source = "initNSWWithDrawStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "approveNSWWithDrawStatus", source = "approveNSWWithDrawStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "initNSWEditStatus", source = "initNSWEditStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "approveNSWEditStatus", source = "approveNSWEditStatus", qualifiedByName = "stepStatusId")
    @Mapping(target = "recievePaidInfoNswStatus", source = "recievePaidInfoNswStatus", qualifiedByName = "stepStatusId")
    CreateUpdateProcessDto toDto(Process process);

    //    //    @Mapping(target = "stepInProcesses", ignore = true)
    //    @Mapping(target = "removeUserGroups", ignore = true)
    //    @Mapping(target = "userGroups", ignore = true)
    //    Process toEntity(CreateUpdateProcessDto createUpdateProcessDto);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("userGroupId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserGroupDTO toDtoUserGroupId(UserGroup userGroup);

    @Named("userGroupIdSet")
    default Set<UserGroupDTO> toDtoUserGroupIdSet(Set<UserGroup> userGroup) {
        return userGroup.stream().map(this::toDtoUserGroupId).collect(Collectors.toSet());
    }

    @Named("stepStatusId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "code", source = "code")
    StepStatusDTO toDtoStepStatusId(StepStatus stepStatus);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora

    @Mapping(target = "removeUserGroups", ignore = true)
    @Mapping(target = "userGroups", ignore = true)
    @Mapping(target = "initStepStatus", source = "initStepStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "initNSWWithDrawStatus", source = "initNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWWithDrawStatus", source = "approveNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "initNSWEditStatus", source = "initNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWEditStatus", source = "approveNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "recievePaidInfoNswStatus", source = "recievePaidInfoNswStatus", qualifiedByName = "stepStatusIdEntity")
    Process toEntity(CreateUpdateProcessDto createUpdateProcessDto);

    @Named("stepStatusIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    //    @Mapping(target = "name", source = "name")
    //    @Mapping(target = "code", source = "code")
    StepStatus toStepStatusId(StepStatusDTO stepStatusDTO);

    @Override
    default void partialUpdate(Process entity, CreateUpdateProcessDto dto) {
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "removeUserGroups", ignore = true)
    @Mapping(target = "userGroups", ignore = true)
    @Mapping(target = "initStepStatus", source = "initStepStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "initNSWWithDrawStatus", source = "initNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWWithDrawStatus", source = "approveNSWWithDrawStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "initNSWEditStatus", source = "initNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "approveNSWEditStatus", source = "approveNSWEditStatus", qualifiedByName = "stepStatusIdEntity")
    @Mapping(target = "recievePaidInfoNswStatus", source = "recievePaidInfoNswStatus", qualifiedByName = "stepStatusIdEntity")
    void customPartialUpdate(@MappingTarget Process entity, CreateUpdateProcessDto dto);
}
