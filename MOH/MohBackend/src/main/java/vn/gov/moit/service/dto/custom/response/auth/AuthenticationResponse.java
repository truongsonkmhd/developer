package vn.gov.moit.service.dto.custom.response.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.gov.moit.service.dto.custom.request.auth.AuthenticationUser;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthenticationResponse {
    public Boolean isAuthenticated;
    public String token;
    public String refreshToken;
    private AuthenticationUser user;
}

