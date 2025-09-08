package vn.gov.moit.service.dto.custom.ws;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HoSoSuaDto {

    @NotNull(message = "ngày sửa không được để trống")
    private Instant ngay_sua;

    @NotNull(message = "lý do sửa không được để trống")
    @Size(max = 2000, message = "không được quá 2000 ký tự")
    private String ly_do_sua;

    @Valid
    Object hoso;
}
