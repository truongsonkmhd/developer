package vn.gov.moit.service.dto.custom.request.auth;

import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.gov.moit.service.dto.ProvinceDTO;
import vn.gov.moit.service.dto.WardDTO;

import java.io.Serializable;
import java.util.Set;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class AuthenticationUser implements Serializable {

    UUID id;
    String email;
    String name;
    String avatar;
    String companyAddress;
    String companyName;
    String companyCode;
    String companyEmail;
    String companyPhoneNumber;
    String companyFax;
    String taxCode;
    ProvinceDTO province;
    WardDTO ward;
    Boolean isSupperUser;
    Set<String> roles;
}
