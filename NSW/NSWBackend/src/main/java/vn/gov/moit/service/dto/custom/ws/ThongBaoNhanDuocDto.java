package vn.gov.moit.service.dto.custom.ws;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ThongBaoNhanDuocDto {

    @NotNull(message = "ngày thông báo không được để trống")
    private Instant ngaythongbao;


}
