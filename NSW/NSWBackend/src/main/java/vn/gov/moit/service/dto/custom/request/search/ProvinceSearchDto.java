package vn.gov.moit.service.dto.custom.request.search;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProvinceSearchDto implements Serializable {
    private UUID id;

    private Integer stt;

    private String name;

    private String code;

    private String keyword;
}
