package vn.gov.moit.web.rest.custom.auth;

import vn.gov.moit.service.custom.IUserCustomService;
import vn.gov.moit.service.custom.auth.AuthenticationService;
import vn.gov.moit.service.dto.custom.request.auth.AuthenticationRequest;
import vn.gov.moit.service.dto.custom.response.auth.AuthenticationEidResponse;
import vn.gov.moit.service.dto.custom.response.auth.AuthenticationResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.gov.moit.service.dto.custom.response.auth.UserBytResponse;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

@RestController
@RequestMapping("/api/authenticate")
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationController {
    private final Logger LOG = LoggerFactory.getLogger(AuthenticationController.class);

    AuthenticationService authenticationService;
    IUserCustomService userCustomService;

    @PostMapping("")
    public ResponseEntity<IResponseMessage> login(@RequestBody AuthenticationRequest request){
        AuthenticationResponse authenticateResponse = this.authenticationService.authenticate(request);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(authenticateResponse));
    }

    @PostMapping("/sign-in-with-token")
    public ResponseEntity<IResponseMessage> loginWithToken(@RequestBody String token){
        AuthenticationResponse authenticationResponse = this.authenticationService.loginWithToken(token);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(authenticationResponse));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<IResponseMessage> login(@RequestBody String refreshToken){
        AuthenticationResponse authenticateResponse = this.authenticationService.refreshToken(refreshToken);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(authenticateResponse));
    }

    @PostMapping("sign-in-with-eid")
    public ResponseEntity<IResponseMessage> loginEid(@RequestBody String authorizationCode) throws Exception {
        AuthenticationEidResponse authenticateEId = this.authenticationService.authenticateEId(authorizationCode);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(authenticateEId));
    }

    @PostMapping("get-token")
    public ResponseEntity<IResponseMessage> getToken() throws Exception {
        String token = null;
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(token));
    }

}
