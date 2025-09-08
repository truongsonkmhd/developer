package vn.gov.moit.service.dto.custom.request.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TermsSearchDTO {
    UUID id;
    String content;

    @Schema(description = "ghi chú ví dụ thời gian áp dụng, theo nghị định nào, ...")
    String description;

    @Schema(description = "cờ đánh dấu đã đồng bộ sang NSW và đang sử dụng trên NSW hay không")
    Boolean isApplyInNSW;

    @Schema(description = "tên người bấm đông bộ sang NSW")
    String syncNSWUserName;

    @Schema(description = "thời gian đồng bộ sang NSW có thời gian đồng nghĩa là đã từng đồng bộ sang NSW rồi")
    Instant syncNSWTime;

    @Schema(description = "lịch đồng bộ sang NSW")
    Instant syncNSWScheduleTime;

    Instant createdDate;

    Instant createdDate_End;

    String createdName;

    Instant modifiedDate;

    Instant modifiedDate_End;

    String modifiedName;

    Boolean isDeleted;

    Instant deletedDate;

    Instant deletedDate_End;

    String deletedName;

    Boolean isActivated;

    UserSearchDto created;

    UserSearchDto modified;

    UserSearchDto deleted;

    UserSearchDto syncNSWUser;
}
