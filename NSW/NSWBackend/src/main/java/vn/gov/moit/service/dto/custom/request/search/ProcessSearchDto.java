package vn.gov.moit.service.dto.custom.request.search;

import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class ProcessSearchDto implements Serializable {
    UUID id;

    String name;

    String code;

    LoaiQuyTrinhEnum loaiQuyTrinh;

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
}
