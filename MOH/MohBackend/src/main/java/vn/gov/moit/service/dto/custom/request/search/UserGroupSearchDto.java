package vn.gov.moit.service.dto.custom.request.search;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserGroupSearchDto implements Serializable {

    private UUID id;

    private String name;

    private String code;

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

    @JsonIgnoreProperties(
        value = { "role", "organization", "userGroups", "steps", "stepInProcesses", "stepDocs", "stepInProcess", "stepDoc" },
        allowSetters = true
    )
    private UserSearchDto created;

    @JsonIgnoreProperties(
        value = { "role", "organization", "userGroups", "steps", "stepInProcesses", "stepDocs", "stepInProcess", "stepDoc" },
        allowSetters = true
    )
    private UserSearchDto modified;

    @JsonIgnoreProperties(
        value = { "role", "organization", "userGroups", "steps", "stepInProcesses", "stepDocs", "stepInProcess", "stepDoc" },
        allowSetters = true
    )
    private UserSearchDto deleted;

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "userGroups")
    @JsonIgnoreProperties(
        value = { "role", "organization", "userGroups", "steps", "stepInProcesses", "stepDocs", "stepInProcess", "stepDoc" },
        allowSetters = true
    )
    private Set<UserSearchDto> users = new HashSet<>();
}
