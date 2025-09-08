package vn.gov.moit.service.dto.custom.response.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DashBoardResponseDto {

    /**
     * Số lượng
     */
    private Long quantity;
}
