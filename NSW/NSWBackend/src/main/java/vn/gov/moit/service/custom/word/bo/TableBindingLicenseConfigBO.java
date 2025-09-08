package vn.gov.moit.service.custom.word.bo;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)

public class TableBindingLicenseConfigBO implements Serializable {

    /**
     * đường dẫn dữ liệu của table
     */
    String tableDataLink;

    /**
     *  danh sách config các field trong table
     */
    List<TableFieldBindingLicenseConfigBO> listTableFieldConfig = new ArrayList<>();
}
