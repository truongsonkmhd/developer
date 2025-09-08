package vn.gov.moit.service.dto.custom.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ThongTinLoiDto {
    private String ma_loi;

    private List<String> ten_loi;
}
