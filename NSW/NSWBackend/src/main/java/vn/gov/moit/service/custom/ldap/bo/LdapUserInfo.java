package vn.gov.moit.service.custom.ldap.bo;

import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.custom.ldap.impl.LdapServiceImpl;

import javax.naming.directory.Attributes;
import javax.naming.directory.BasicAttributes;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class LdapUserInfo {

    String sAMAccountName;
    String cn;
    String sn;
    String fullName;
    String email;
    String phoneNumber;
//    UUID objectGUID;

    public Attributes toAttributes(){
        Attributes attributes = new BasicAttributes();
        attributes.put(LdapServiceImpl.ADUSER_KEY_SAMACCOUNTNAME, sAMAccountName);
        attributes.put(LdapServiceImpl.ADUSER_KEY_CN, cn);
        attributes.put(LdapServiceImpl.ADUSER_KEY_SN, sn);
        attributes.put(LdapServiceImpl.ADUSER_KEY_FULLNAME, fullName);
        attributes.put(LdapServiceImpl.ADUSER_KEY_EMAIL, email);
        attributes.put(LdapServiceImpl.ADUSER_KEY_PHONENUMBER, phoneNumber);
//        attributes.put("objectGUID", objectGUID);
        return attributes;
    }

    public User convertToUser(){
        User user = new User();
        user.setUserName(this.sAMAccountName);
        user.setFullName(this.fullName);
        user.setEmail(this.email);
        user.setPhoneNumber(this.phoneNumber);
        return user;
    }

    public void mapToUser(User user){
        user.setUserName(this.sAMAccountName);
        user.setFullName(this.fullName);
        user.setEmail(this.email);
        user.setPhoneNumber(this.phoneNumber);
    }
}
