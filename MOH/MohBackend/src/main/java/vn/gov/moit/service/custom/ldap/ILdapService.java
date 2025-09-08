package vn.gov.moit.service.custom.ldap;

import vn.gov.moit.service.custom.ldap.bo.LdapUserInfo;

import java.util.List;

public interface ILdapService {

    List<LdapUserInfo> getAllUser();
    LdapUserInfo getByUsername(String username);
    boolean authenticationWithAD(String userName, String password);
}
