package vn.gov.moit.service.dto.custom.request.search;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.gov.moit.domain.enumeration.LoaiHoSoEnum;

import java.io.Serializable;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DocumentStatisticDTO implements Serializable {

    private Instant imExportStartDate;

    private Instant imExportEndDate;

}
