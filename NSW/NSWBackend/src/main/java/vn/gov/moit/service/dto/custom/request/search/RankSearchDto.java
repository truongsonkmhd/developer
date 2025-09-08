package vn.gov.moit.service.dto.custom.request.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.gov.moit.service.dto.UserDTO;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RankSearchDto implements Serializable {

    private UUID id;

    private String name;

    private String code;

    @Schema(description = "cờ đánh dấu User có được ký giấy phép hay không: nếu là false thì sẽ là ký thay")
    private Boolean isSign;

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
    private UserDTO created;

    private UserDTO modified;

    private UserDTO deleted;
}
