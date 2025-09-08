package vn.gov.moit.domain.enumeration;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum LoaiThuTucEnum {
    ThuTuc01("1.001422","Đăng ký bản công bố sản phẩm sản xuất trong nước đối với thực phẩm bảo vệ sức khỏe, Phụ gia thực phẩm hỗn hợp có công dụng mới, phụ gia thực phẩm không thuộc trong danh mục phụ gia được phép sử dụng trong thực phẩm hoặc không đúng đối tượng sử dụng do Bộ Y tế quy định"),
    ThuTuc02("2.000948","Chỉ định cơ sở kiểm nghiệm thực phẩm phục vụ quản lý nhà nước"),
    ThuTuc03("1.006424","Đăng ký nội dung quảng cáo thực phẩm bảo vệ sức khỏe" ),
    ThuTuc04("1.008435","Cấp, cấp lại giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm đạt yêu cầu thực hành sản xuất tốt (GMP) thực phẩm bảo vệ sức khỏe" ),
    ThuTuc05("1.013423","Cấp giấy chứng nhận đối với thực phẩm xuất khẩu (Giấy chứng nhận y tế hoặc giấy chứng nhận khác có liên quan) thuộc phạm vi quản lý của Bộ Y tế" ),
    ThuTuc06("2.001017","Đăng ký nội dung quảng cáo đối với các sản phẩm dinh dưỡng y học, thực phẩm dùng cho chế độ ăn đặc biệt, sản phẩm dinh dưỡng dùng cho trẻ đến 36 tháng tuổi (trong trường hợp tổ chức, cá nhân lựa chọn nộp hồ sơ đăng ký bản công bố sản phẩm đến Bộ Y tế theo quy định tại Khoản 1 Điều 27 của Nghị định 15/2018/NĐ-CP )" ),
    ThuTuc07("1.001872","Đăng ký bản công bố sản phẩm sản xuất trong nước đối với thực phẩm dinh dưỡng y học, thực phẩm dùng cho chế độ ăn đặc biệt, sản phẩm dinh dưỡng dùng cho trẻ đến 36 tháng tuổi" ),
    ThuTuc08("2.001024","Đăng ký bản công bố sản phẩm sản xuất trong nước đối với thực phẩm dinh dưỡng y học, thực phẩm dùng cho chế độ ăn đặc biệt, sản phẩm dinh dưỡng dùng cho trẻ đến 36 tháng tuổi (trong trường hợp tổ chức, cá nhân lựa chọn theo quy định tại Điểm C Khoản 1 Điều 8 Nghị định số 15/2018/NĐ-CP ngày 02/02/2018 của Chính Phủ)" ),
    ThuTuc09("1.001411","Đăng ký bản công bố sản phẩm nhập khẩu đối với thực phẩm bảo vệ sức khỏe, Phụ gia thực phẩm hỗn hợp có công dụng mới, phụ gia thực phẩm không thuộc trong danh mục phụ gia được phép sử dụng trong thực phẩm hoặc không đúng đối tượng sử dụng do Bộ Y tế quy định" ),
    ThuTuc10("2.000014","Chỉ định cơ sở kiểm nghiệm thực đã được tổ chức công nhận hợp pháp của Việt Nam hoặc tổ chức công nhận nước ngoài là thành viên tham gia thỏa thuận lẫn nhau của Hiệp hội công nhận phòng thí nghiệm Quốc tế, Hiệp hội công nhận phòng thí nghiệm Châu Á- Thái Bình Dương đánh giá và cấp chứng chỉ công nhận theo Tiêu chuẩn quốc gia TCVN ISO/IEC 17025:2007 hoặc Tiêu chuẩn quốc tế ISO/IEC 17025:2005" ),
    ThuTuc11("1.002158","Đăng ký gia hạn chỉ định cơ sở kiểm nghiệm thực phẩm phục vụ quản lý nhà nước" ),
    ThuTuc12("2.000008","Miễn kiểm tra giám sát đối với cơ sở kiểm nghiệm thực phẩm đã được tổ chức công nhận hợp pháp của Việt Nam hoặc tổ chức công nhận nước ngoài là thành viên tham gia thỏa thuận lẫn nhau của Hiệp hội công nhận phòng thí nghiệm Quốc tế, Hiệp hội công nhận phòng thí nghiệm Châu Á- Thái Bình Dương đánh giá và cấp chứng chỉ công nhận theo Tiêu chuẩn quốc gia TCVN ISO/IEC 17025: 2007 hoặc Tiêu chuẩn quốc tế ISO/IEC 17025:2005" ),
    ThuTuc13("1.002122","Thay đổi, bổ sung phạm vi chỉ định cơ sở kiểm nghiệm thực phẩm phục vụ quản lý nhà nước" ),
    ThuTuc14("1.005438","Cấp giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm đối với các cơ sở sản xuất thực phẩm thuộc thẩm quyền Bộ Y tế (GMP)" ),
    ;

    private String ma;
    private String ten;

    private static Map map = new HashMap();

    private LoaiThuTucEnum(String ma, String ten){
        this.ma = ma;
        this.ten = ten;
    }

    static {
        for (LoaiThuTucEnum loaiThuTucEnum : LoaiThuTucEnum.values()) {
            map.put(loaiThuTucEnum.ma, loaiThuTucEnum);
        }
    }

    public static LoaiThuTucEnum fromValue(String value) {
        return (LoaiThuTucEnum) map.get(value);
    }

}
