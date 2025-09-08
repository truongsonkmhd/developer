package vn.gov.moit.service.mapper.custom;

import org.mapstruct.*;
import vn.gov.moit.domain.Organization;
import vn.gov.moit.domain.Rank;
import vn.gov.moit.domain.Role;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.OrganizationDTO;
import vn.gov.moit.service.dto.RankDTO;
import vn.gov.moit.service.dto.RoleDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateUserDto;
import vn.gov.moit.service.mapper.EntityMapper;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserCustomMapper extends EntityMapper<CreateOrUpdateUserDto, User> {

    @Mapping(target = "roles", source = "roles", qualifiedByName = "roleIdSet")
//    @Mapping(target = "organization", source = "organization", qualifiedByName = "organizationId")
    @Mapping(target = "rank", source = "rank", qualifiedByName = "rankId")
    CreateOrUpdateUserDto toDto(User user);

//    User toEntity(CreateOrUpdateUserDto createOrUpdateUserDto);

    @Named("roleId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    RoleDTO toDtoRoleId(Role role);

    @Named("roleIdSet")
    default Set<RoleDTO> toDtoRoleIdSet(Set<Role> role) {
        return role.stream().map(this::toDtoRoleId).collect(Collectors.toSet());
    }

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


    // DuowngTora \\

    @Mapping(target = "roles", source = "roles", qualifiedByName = "roleIdSetEntity")
//    @Mapping(target = "organization", source = "organization", qualifiedByName = "organizationIdEntity")
    @Mapping(target = "rank", source = "rank", qualifiedByName = "rankIdEntity")
    User toEntity(CreateOrUpdateUserDto createOrUpdateUserDto);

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


    @Override
    default void partialUpdate(User entity, CreateOrUpdateUserDto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "roles", source = "roles", qualifiedByName = "roleIdEntity")
//    @Mapping(target = "organization", source = "organization", qualifiedByName = "organizationIdEntity")
    @Mapping(target = "rank", source = "rank", qualifiedByName = "rankIdEntity")
    void customPartialUpdate(@MappingTarget User entity, CreateOrUpdateUserDto dto);
}
