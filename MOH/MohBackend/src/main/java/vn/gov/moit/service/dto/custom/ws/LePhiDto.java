package vn.gov.moit.service.dto.custom.ws;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LePhiDto {

    private Integer stt;

    private String ten;

    private String ma;

    private Double so_tien;

    private String ghi_chu;
}
