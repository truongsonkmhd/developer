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

public class CustomListBindingLicenseConfigBO implements Serializable {

    /**
     * đường dẫn dữ liệu của CustomList
     */
    String customListDataLink;

    /**
     * template binding dữ liệu thành chuỗi (VD: "Chất ${englistName} ${soLuong}" )
     */
    String bindingTemplate;

    /**
     *  danh sách config các element trong customlist
     */
    List<CustomListElementBindingLicenseConfigBO> listElementBindingLicenseConfig = new ArrayList<>();
}
