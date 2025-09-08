package vn.gov.moit.service.custom.word.bo;

import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.gov.moit.domain.enumeration.ConfigBindingLicenseTypeEnum;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)

public class TableFieldBindingLicenseConfigBO implements Serializable {

    /**
     *  ký hiệu binding
     */
    String symbol;

    /**
     * đường dẫn đến dữ liệu (VD: document.nswCode): theo format: entityName.fieldName[_format dữ liệu (vd: Instant: document.receive_DD)].fieldName
     */
    String dataLink;

    /**
     * loại dữ liệu binding
     */
    ConfigBindingLicenseTypeEnum bindingType;
}
