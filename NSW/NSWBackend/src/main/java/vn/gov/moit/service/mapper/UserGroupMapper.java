package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.mapstruct.*;
import vn.gov.moit.domain.Process;
import vn.gov.moit.domain.ProcessDoc;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.UserGroup;
import vn.gov.moit.service.dto.ProcessDTO;
import vn.gov.moit.service.dto.ProcessDocDTO;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.UserGroupDTO;

/**
 * Mapper for the entity {@link UserGroup} and its DTO {@link UserGroupDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserGroupMapper extends EntityMapper<UserGroupDTO, UserGroup> {
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userId")
    @Mapping(target = "users", source = "users", qualifiedByName = "userIdSet")
//    @Mapping(target = "processes", source = "processes", qualifiedByName = "processIdSet")
//    @Mapping(target = "processDocs", source = "processDocs", qualifiedByName = "processDocIdSet")
    @Mapping(target = "processes", ignore = true)
    @Mapping(target = "processDocs", ignore = true)
    UserGroupDTO toDto(UserGroup s);

//    @Mapping(target = "users", ignore = true)
//    @Mapping(target = "removeUsers", ignore = true)
//    @Mapping(target = "processes", ignore = true)
//    @Mapping(target = "removeProcess", ignore = true)
//    @Mapping(target = "processDocs", ignore = true)
//    @Mapping(target = "removeProcessDoc", ignore = true)
//    UserGroup toEntity(UserGroupDTO userGroupDTO);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "avatar", source = "avatar")
    @Mapping(target = "phoneNumber", source = "phoneNumber")
    UserDTO toDtoUserId(User user);

    @Named("userIdSet")
    default Set<UserDTO> toDtoUserIdSet(Set<User> user) {
        return user.stream().map(this::toDtoUserId).collect(Collectors.toSet());
    }

    @Named("processId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProcessDTO toDtoProcessId(Process process);

    @Named("processIdSet")
    default Set<ProcessDTO> toDtoProcessIdSet(Set<Process> process) {
        return process.stream().map(this::toDtoProcessId).collect(Collectors.toSet());
    }

    @Named("processDocId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProcessDocDTO toDtoProcessDocId(ProcessDoc processDoc);

    @Named("processDocIdSet")
    default Set<ProcessDocDTO> toDtoProcessDocIdSet(Set<ProcessDoc> processDoc) {
        return processDoc.stream().map(this::toDtoProcessDocId).collect(Collectors.toSet());
    }

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
//    @Mapping(target = "users", source = "users", qualifiedByName = "userIdSetEntity")
//    @Mapping(target = "processes", source = "processes", qualifiedByName = "processIdSetEntity")
//    @Mapping(target = "processDocs", source = "processDocs", qualifiedByName = "processDocIdSetEntity")
    @Mapping(target = "users", ignore = true)
    @Mapping(target = "removeUsers", ignore = true)
    @Mapping(target = "processes", ignore = true)
    @Mapping(target = "removeProcess", ignore = true)
    @Mapping(target = "processDocs", ignore = true)
    @Mapping(target = "removeProcessDoc", ignore = true)
    UserGroup toEntity(UserGroupDTO userGroupDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);

    @Named("userIdSetEntity")
    default Set<User> toUserIdSet(Set<UserDTO> user) {
        return user.stream().map(this::toUserId).collect(Collectors.toSet());
    }

    @Named("processIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Process toProcessId(ProcessDTO processDTO);

    @Named("processIdSetEntity")
    default Set<Process> toProcessIdSet(Set<ProcessDTO> processDTOS) {
        return processDTOS.stream().map(this::toProcessId).collect(Collectors.toSet());
    }

    @Named("processDocIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProcessDoc toProcessDocId(ProcessDocDTO processDocDTO);

    @Named("processDocIdSetEntity")
    default Set<ProcessDoc> toProcessDocIdSet(Set<ProcessDocDTO> processDoc) {
        return processDoc.stream().map(this::toProcessDocId).collect(Collectors.toSet());
    }


    @Override
    default void partialUpdate(UserGroup entity, UserGroupDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
//    @Mapping(target = "users", source = "users", qualifiedByName = "userIdSetEntity")
//    @Mapping(target = "processes", source = "processes", qualifiedByName = "processIdSetEntity")
//    @Mapping(target = "processDocs", source = "processDocs", qualifiedByName = "processDocIdSetEntity")
    @Mapping(target = "users", ignore = true)
    @Mapping(target = "removeUsers", ignore = true)
    @Mapping(target = "processes", ignore = true)
    @Mapping(target = "removeProcess", ignore = true)
    @Mapping(target = "processDocs", ignore = true)
    @Mapping(target = "removeProcessDoc", ignore = true)
    void customPartialUpdate(@MappingTarget UserGroup entity, UserGroupDTO dto);

}
