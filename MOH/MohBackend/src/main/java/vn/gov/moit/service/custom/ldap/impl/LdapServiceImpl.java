package vn.gov.moit.service.custom.ldap.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.service.custom.ldap.ILdapService;
import vn.gov.moit.service.custom.ldap.bo.LdapUserInfo;

import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class LdapServiceImpl implements ILdapService {

    LdapTemplate ldapTemplate;

    Environment environment;

//    private final String BASE_DN = "CN=Users,DC=2bs,DC=system,DC=vn";

    @NonFinal
    @Value("${ad-authentication.ldap.base-dn:CN=Users,DC=2bs,DC=system,DC=vn}")
    private String BASE_DN;

    @NonFinal
//    @Value("${ad-authentication.ldap.user-info-mapping.cn:cn}")
    public static String ADUSER_KEY_CN;
    @NonFinal
//    @Value("${ad-authentication.ldap.user-info-mapping.sn:sn}")
    public static String ADUSER_KEY_SN;
    @NonFinal
//    @Value("${ad-authentication.ldap.user-info-mapping.fullName:name}")
    public static String ADUSER_KEY_FULLNAME;
    @NonFinal
//    @Value("${ad-authentication.ldap.user-info-mapping.email:mail}")
    public static String ADUSER_KEY_EMAIL;
    @NonFinal
//    @Value("${ad-authentication.ldap.user-info-mapping.phoneNumber:phone}")
    public static String ADUSER_KEY_PHONENUMBER;
    @NonFinal
//    @Value("${ad-authentication.ldap.user-info-mapping.sAMAccountName:sAMAccountName}")
    public static String ADUSER_KEY_SAMACCOUNTNAME;

    public String getAduserKeyCn() {
        return ADUSER_KEY_CN;
    }

    @Value("${ad-authentication.ldap.user-info-mapping.cn:cn}")
    public void setAduserKeyCn(String cn) {
        ADUSER_KEY_CN = cn;
    }

    public String getAduserKeySn() {
        return ADUSER_KEY_SN;
    }

    @Value("${ad-authentication.ldap.user-info-mapping.sn:sn}")
    public void setAduserKeySn(String sn) {
        ADUSER_KEY_SN = sn;
    }

    public String getAduserKeyFullname() {
        return ADUSER_KEY_FULLNAME;
    }

    @Value("${ad-authentication.ldap.user-info-mapping.fullName:name}")
    public void setAduserKeyFullname(String fullName) {
        ADUSER_KEY_FULLNAME = fullName;
    }

    public String getAduserKeyEmail() {
        return ADUSER_KEY_EMAIL;
    }

    @Value("${ad-authentication.ldap.user-info-mapping.email:mail}")
    public void setAduserKeyEmail(String email) {
        ADUSER_KEY_EMAIL = email;
    }

    public String getAduserKeyPhonenumber() {
        return ADUSER_KEY_PHONENUMBER;
    }

    @Value("${ad-authentication.ldap.user-info-mapping.phoneNumber:phone}")
    public void setAduserKeyPhonenumber(String phoneNumber) {
        ADUSER_KEY_PHONENUMBER = phoneNumber;
    }

    public String getAduserKeySamaccountname() {
        return ADUSER_KEY_SAMACCOUNTNAME;
    }

    @Value("${ad-authentication.ldap.user-info-mapping.sAMAccountName:sAMAccountName}")
    public void setAduserKeySamaccountname(String sAMAccountName) {
        ADUSER_KEY_SAMACCOUNTNAME = sAMAccountName;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LdapUserInfo> getAllUser() {
        log.debug("getAllUser()");
        return ldapTemplate.search(BASE_DN, "(objectClass=organizationalPerson)", this.mapLdapUserInfoFromAttributes());
    }

    @Override
    @Transactional(readOnly = true)
    public LdapUserInfo getByUsername(String userName) {
        log.debug("getByUsername(userName: {}) ", userName);
        List<LdapUserInfo> ldapUserInfos = ldapTemplate.search(BASE_DN, "(sAMAccountName=" + userName + ")", this.mapLdapUserInfoFromAttributes());
        if(ldapUserInfos.isEmpty()) return null;
        return ldapUserInfos.get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean authenticationWithAD(String userName, String password) {
        log.debug("authenticationWithAD(userName: {}, password: {}): ", userName, password);
        return ldapTemplate.authenticate(BASE_DN, "(sAMAccountName=" + userName + ")", password);
    }

    // utils \\

    private AttributesMapper<LdapUserInfo> mapLdapUserInfoFromAttributes(){
        return (AttributesMapper<LdapUserInfo>) attributes -> {
            try{
                LdapUserInfo ldapUserInfo = new LdapUserInfo();
                ldapUserInfo.setSAMAccountName(this.getValueFromAttribute(attributes, LdapServiceImpl.ADUSER_KEY_SAMACCOUNTNAME));
                ldapUserInfo.setSn(this.getValueFromAttribute(attributes, LdapServiceImpl.ADUSER_KEY_SN));
                ldapUserInfo.setCn(this.getValueFromAttribute(attributes, LdapServiceImpl.ADUSER_KEY_CN));
                ldapUserInfo.setFullName(this.getValueFromAttribute(attributes, LdapServiceImpl.ADUSER_KEY_FULLNAME));
                ldapUserInfo.setEmail(this.getValueFromAttribute(attributes, LdapServiceImpl.ADUSER_KEY_EMAIL));
                ldapUserInfo.setPhoneNumber(this.getValueFromAttribute(attributes, LdapServiceImpl.ADUSER_KEY_PHONENUMBER));
//                ldapUserInfo.setObjectGUID(this.getValueFromAttribute(attributes, "objectGUID"));
                return ldapUserInfo;
            }catch (Exception ex){
                log.error(ex.getMessage(), ex);
                return null;
            }
        };
    }

    private <T> T getValueFromAttribute(Attributes attributes, String attrID) throws NamingException {
        Attribute attributeValue = attributes.get(attrID);
        if(attributeValue == null){
            log.debug("attrID: {} not found in Attributes: {}", attrID, attributes);
            return null;
        }
        Object attrValue = attributeValue.get();
        if(attrValue == null) return null;
        return (T) attrValue;
    }
}
