package vn.gov.moit.domain;

import java.util.UUID;

public class UserTestSamples {

    public static User getUserSample1() {
        return new User()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .userName("userName1")
            .password("password1")
            .fullName("fullName1")
            .email("email1")
            .phoneNumber("phoneNumber1")
            .avatar("avatar1")
            .organizationName("organizationName1")
            .organizationCode("organizationCode1")
            .createdName("createdName1")
            .modifiedName("modifiedName1")
            .deletedName("deletedName1")
            .refreshToken("refreshToken1")
            .adUserInfo("adUserInfo1");
    }

    public static User getUserSample2() {
        return new User()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .userName("userName2")
            .password("password2")
            .fullName("fullName2")
            .email("email2")
            .phoneNumber("phoneNumber2")
            .avatar("avatar2")
            .organizationName("organizationName2")
            .organizationCode("organizationCode2")
            .createdName("createdName2")
            .modifiedName("modifiedName2")
            .deletedName("deletedName2")
            .refreshToken("refreshToken2")
            .adUserInfo("adUserInfo2");
    }

    public static User getUserRandomSampleGenerator() {
        return new User()
            .id(UUID.randomUUID())
            .userName(UUID.randomUUID().toString())
            .password(UUID.randomUUID().toString())
            .fullName(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString())
            .phoneNumber(UUID.randomUUID().toString())
            .avatar(UUID.randomUUID().toString())
            .organizationName(UUID.randomUUID().toString())
            .organizationCode(UUID.randomUUID().toString())
            .createdName(UUID.randomUUID().toString())
            .modifiedName(UUID.randomUUID().toString())
            .deletedName(UUID.randomUUID().toString())
            .refreshToken(UUID.randomUUID().toString())
            .adUserInfo(UUID.randomUUID().toString());
    }
}
