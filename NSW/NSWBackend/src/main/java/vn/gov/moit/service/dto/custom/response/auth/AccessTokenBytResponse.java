package vn.gov.moit.service.dto.custom.response.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccessTokenBytResponse {

    private String access_token;
    private String refresh_token;
    private String scope;
    private String id_token;
    private String token_type;
    private String expires_in;


}
