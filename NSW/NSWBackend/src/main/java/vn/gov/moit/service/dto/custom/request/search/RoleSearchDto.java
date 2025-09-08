package vn.gov.moit.service.dto.custom.request.search;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleSearchDto implements Serializable {

    UUID id;

    String name;

    String code;

    Instant createdDate;
    Instant createdDate_End;

    String createdName;

    Instant modifiedDate;
    Instant modifiedDate_End;

    String modifiedName;

    Boolean isDeleted = false;

    Instant deletedDate;
    Instant deletedDate_End;

    String deletedName;

    Boolean isActivated;

    UserSearchDto created;

    UserSearchDto modified;

    UserSearchDto deleted;
}
