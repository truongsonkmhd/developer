package vn.gov.moit.service.dto.custom.request.search;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import vn.gov.moit.service.dto.RoleDTO;
import vn.gov.moit.service.dto.OrganizationDTO;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class UserSearchDto implements Serializable {

    private UUID id;

    private String userName;

    private String fullName;

    private String email;

    private String phoneNumber;

    private String avatar;

    private String organizationName;

    private String organizationCode;

    private Instant createdDate;
    private Instant createdDate_End;

    private String createdName;

    private Instant modifiedDate;
    private Instant modifiedDate_End;

    private String modifiedName;

    private Boolean isDeleted = false;

    private Instant deletedDate;
    private Instant deletedDate_End;

    private String deletedName;

    private Boolean isActivated;

    @JsonIgnoreProperties(value = { "created", "modified", "deleted" }, allowSetters = true)
    private Set<RoleDTO> roles;

    @JsonIgnoreProperties(value = { "created", "modified", "deleted" }, allowSetters = true)
    private OrganizationDTO organization;

    @JsonIgnoreProperties(value = { "created", "modified", "deleted", "users", "stepInProcess", "stepDoc" }, allowSetters = true)
    private Set<UserGroupSearchDto> userGroups = new HashSet<>();

}
