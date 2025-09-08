package vn.gov.moit.security.jwt;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import vn.gov.moit.domain.Rank;
import vn.gov.moit.domain.Role;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.enumeration.UserTypeEnum;
import vn.gov.moit.security.AuthoritiesConstants;
import vn.gov.moit.service.dto.custom.response.auth.UserBytResponse;

import java.io.Serializable;
import java.time.Instant;
import java.util.*;
import java.util.stream.Stream;

//@Builder
public class MyUserDetail implements UserDetails, Serializable {

    private UUID id;

    private String userName;

    private String password;

    private String fullName;

    private String email;

    private String phoneNumber;

    private String avatar;

    private Instant createdDate;

    private String createdName;

    private Instant modifiedDate;

    private String modifiedName;

    private Boolean isDeleted;

    private Instant deletedDate;

    private String deletedName;

    private Boolean isActivated;

    private String refreshToken;

    private Instant refreshTokenExpirationTime;

    private UserTypeEnum userType;

    private String adUserInfo;

    private Set<Role> roles;

    private Rank rank;

    Collection<? extends GrantedAuthority> authorities;


    public MyUserDetail() {
    }

    public MyUserDetail(User user){
        this.id = user.getId();
        this.userName = user.getUserName();
        this.password = user.getPassword();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.phoneNumber = user.getPhoneNumber();
        this.avatar = user.getAvatar();
        this.createdDate = user.getCreatedDate();
        this.createdName = user.getCreatedName();
        this.modifiedDate = user.getModifiedDate();
        this.modifiedName = user.getModifiedName();
        this.isDeleted = user.getIsDeleted();
        this.deletedDate = user.getDeletedDate();
        this.deletedName = user.getDeletedName();
        this.isActivated = user.getIsActivated();
        this.userType = user.getUserType();
        this.adUserInfo = user.getAdUserInfo();
        this.roles = user.getRoles();
        this.rank = user.getRank();
        this.authorities = this.roles.stream().map(role -> new SimpleGrantedAuthority(role.getCode())).toList();
    }

    public MyUserDetail(UUID id, String userName, String password, String fullName, String email, String phoneNumber, String avatar, Instant createdDate, String createdName, Instant modifiedDate, String modifiedName, Boolean isDeleted, Instant deletedDate, String deletedName, Boolean isActivated, String refreshToken, Instant refreshTokenExpirationTime, UserTypeEnum userType, String adUserInfo, Rank rank, Set<Role> roles, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.userName = userName;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.avatar = avatar;
        this.createdDate = createdDate;
        this.createdName = createdName;
        this.modifiedDate = modifiedDate;
        this.modifiedName = modifiedName;
        this.isDeleted = isDeleted;
        this.deletedDate = deletedDate;
        this.deletedName = deletedName;
        this.isActivated = isActivated;
        this.refreshToken = refreshToken;
        this.refreshTokenExpirationTime = refreshTokenExpirationTime;
        this.userType = userType;
        this.adUserInfo = adUserInfo;
        this.rank = rank;
        this.roles = roles;
        this.authorities = authorities;
    }

    public MyUserDetail(UserBytResponse userBytResponse){
        this.userName = userBytResponse.getUsername();
        this.fullName = userBytResponse.getTen();
        this.email = userBytResponse.getEmail();
        this.phoneNumber = userBytResponse.getDienthoai();
        this.userType =  UserTypeEnum.EIDUser;
        this.isDeleted = false;
        this.isActivated = true;
        this.authorities = Stream.of(AuthoritiesConstants.NORMAL_USER).map(SimpleGrantedAuthority::new).toList();
    }

    public User convertToUser(){
        User user = new User();

        user.setId(this.id);
        user.setUserName(this.userName);
        user.setPassword(this.password);
        user.setFullName(this.fullName);
        user.setEmail(this.email);
        user.setPhoneNumber(this.phoneNumber);
        user.setAvatar(this.avatar);
        user.setCreatedDate(this.createdDate);
        user.setCreatedName(this.createdName);
        user.setModifiedDate(this.modifiedDate);
        user.setModifiedName(this.modifiedName);
        user.setIsDeleted(this.isDeleted);
        user.setDeletedDate(this.deletedDate);
        user.setDeletedName(this.deletedName);
        user.setIsActivated(this.isActivated);
        user.setUserType(this.userType);
        user.setAdUserInfo(this.adUserInfo);
        user.setRank(this.rank);
        user.setRoles(this.roles);
        return user;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return createdName;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return modifiedName;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean deleted) {
        isDeleted = deleted;
    }

    public Instant getDeletedDate() {
        return deletedDate;
    }

    public void setDeletedDate(Instant deletedDate) {
        this.deletedDate = deletedDate;
    }

    public String getDeletedName() {
        return deletedName;
    }

    public void setDeletedName(String deletedName) {
        this.deletedName = deletedName;
    }

    public Boolean getIsActivated() {
        return isActivated;
    }

    public void setIsActivated(Boolean activated) {
        isActivated = activated;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public Instant getRefreshTokenExpirationTime() {
        return refreshTokenExpirationTime;
    }

    public void setRefreshTokenExpirationTime(Instant refreshTokenExpirationTime) {
        this.refreshTokenExpirationTime = refreshTokenExpirationTime;
    }

    public UserTypeEnum getUserType() {
        return userType;
    }

    public void setUserType(UserTypeEnum userType) {
        this.userType = userType;
    }

    public String getAdUserInfo() {
        return adUserInfo;
    }

    public void setAdUserInfo(String adUserInfo) {
        this.adUserInfo = adUserInfo;
    }

    public Rank getRank() {
        return rank;
    }

    public void setRank(Rank rank) {
        this.rank = rank;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public void setAuthorities(Collection<? extends GrantedAuthority> authorities) {
        this.authorities = authorities;
    }

    // \\
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.userName;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
