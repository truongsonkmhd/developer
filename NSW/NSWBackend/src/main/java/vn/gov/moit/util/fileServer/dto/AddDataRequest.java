package vn.gov.moit.util.fileServer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddDataRequest {
    private String[][] data1; // Dữ liệu bảng thứ nhất
    private String[][] data2; // Dữ liệu bảng thứ hai
    private String day1;
    private String month1;
    private String year1;
    private String day2;
    private String month2;
    private String year2;
    private String documentNumber;
    private String quyenHanKy;
    private String textRank;
    private String userKy;
}
