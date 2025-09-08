package vn.gov.moit.service.dto.custom.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TepTinDto {

    private String loai;

    @ToString.Exclude
    private String noi_dung;

    private String ten;

    private String ten_loai;

    private String link;

    private UUID idFileServer;
}
