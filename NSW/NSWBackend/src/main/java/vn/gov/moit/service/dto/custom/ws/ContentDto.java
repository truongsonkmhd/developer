package vn.gov.moit.service.dto.custom.ws;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ContentDto {

    @Valid
    Object hoso;

    @Valid
    ThongBaoNhanDuocDto Thongbao;

    @Valid
    ValidationDto Thongtin_Loi;

    @Valid
    HoSoSuaDto hoso_sua;

    @Valid
    YCBSDto ycbs;

    @Valid
    YCNopPhiDto yc_nop_phi;

    @Valid
    DNNopPhiDto dn_nop_phi;

    @Valid
    TiepNhanDto tiep_nhan;

    @Valid
    HenLaiNgayTraKQDto hen_tra_kq;

    @Valid
    TuChoiDto tu_choi;

    @Valid
    ThongBaoKQDto thong_bao_kq;

    @Valid
    YCKhacPhucDto yc_khac_phuc;

}
