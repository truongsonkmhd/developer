package vn.gov.moit.service.dto.custom.request.search;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StepStatusSearchDto {

    private UUID id;

    private String name;

    private String code;

    private Instant createdDate;
    private Instant createdDate_End;

    private String createdName;

    private Instant modifiedDate;
    private Instant modifiedDate_End;

    private String modifiedName;

    private Boolean isDeleted;

    private Instant deletedDate;
    private Instant deletedDate_End;

    private String deletedName;

    private Boolean isActivated;

    private UserSearchDto created;

    private UserSearchDto modified;

    private UserSearchDto deleted;
}
