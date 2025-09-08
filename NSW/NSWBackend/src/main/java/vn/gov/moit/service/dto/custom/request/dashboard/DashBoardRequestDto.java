package vn.gov.moit.service.dto.custom.request.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DashBoardRequestDto {

    private Instant receiveTime;
    private Instant receiveTime_End;
}
