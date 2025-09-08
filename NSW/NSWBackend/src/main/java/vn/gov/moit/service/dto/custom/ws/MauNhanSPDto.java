package vn.gov.moit.service.dto.custom.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MauNhanSPDto {

    private String ten;

    @ToString.Exclude
    private String noi_dung;

    private String link;
}
