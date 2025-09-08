import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable, BehaviorSubject, of } from 'rxjs';
import { map, catchError, switchMap, delay } from 'rxjs/operators';

export interface BYTUserInfo {
    username: string;
    loaidoituong: number; // 1: Công dân, 2: Doanh nghiệp, 3: Tổ chức
    ten: string;
    loaihinh?: number;
    ten_quocte?: string;
    quyetdinhthanhla?: string;
    ngaysinh?: string;
    quoctich?: string;
    gioitinh?: number;
    madinhdanh: string;
    loai: number;
    ngaycap: string;
    noicap: string;
    email: string;
    dienthoai?: string;
    fax?: string;
    tinh_ma?: string;
    tinh_ten?: string;
    huyen_ma?: string;
    huyen_ten?: string;
    xa_ma?: string;
    xa_ten?: string;
    chitiet?: string;
    ndd_ten?: string;
    ndd_chucdanh?: string;
    ndd_madinhdanh?: string;
    ndd_ngaycap?: string;
    ndd_noicap?: string;
    ndd_dienthoai?: string;
}

export interface TokenResponse {
    access_token: string;
    refresh_token: string;
    scope: string;
    id_token: string;
    token_type: string;
    expires_in: number;
}

@Injectable({
    providedIn: 'root',
})
export class BYTService {
    // SSO Configuration từ tài liệu
    private readonly SSO_CONFIG = {
        ENABLE_OPENID_CONNECT: true,
        TOKEN_URL:
            'https://qasso-dichvucong.moh.gov.vn/auth/realms/moh/protocol/openid-connect/token',
        AUTHORIZATION_URL:
            'https://qasso-dichvucong.moh.gov.vn/auth/realms/moh/protocol/openid-connect/auth',
        USERINFO_URL:
            'https://qasso-dichvucong.moh.gov.vn/auth/realms/moh/protocol/openid-connect/userinfo',
        ISSUER: 'https://qasso-dichvucong.moh.gov.vn/auth/realms/moh',
        CLIENT_ID: 'attp-vfa',
        CLIENT_SECRET: '4c0e52cf-3a2b-4c5b-8a5b-6f5d668c1cbb',
        SCOPE: 'openid',
        LOGOUT_URL:
            'https://qasso-dichvucong.moh.gov.vn/auth/realms/moh/protocol/openid-connect/logout',
        REDIRECT_URI: 'https://attpkhaibaodev.2bsystem.com.vn/callback',
    };

    private currentUserSubject = new BehaviorSubject<BYTUserInfo | null>(null);
    public currentUser$ = this.currentUserSubject.asObservable();

    constructor(private http: HttpClient) {
        this.loadUserFromStorage();
    }

    /**
     * Khởi tạo quá trình đăng nhập SSO
     */
    initiateSSO(): void {
        if (!this.SSO_CONFIG.ENABLE_OPENID_CONNECT) {
            console.error('OpenID Connect is disabled');
            return;
        }

        const state = this.generateRandomState();
        const nonce = this.generateRandomNonce();

        // Lưu state và nonce để verify sau
        sessionStorage.setItem('oauth_state', state);
        sessionStorage.setItem('oauth_nonce', nonce);

        const params = new URLSearchParams({
            response_type: 'code',
            client_id: this.SSO_CONFIG.CLIENT_ID,
            redirect_uri: this.SSO_CONFIG.REDIRECT_URI,
            scope: this.SSO_CONFIG.SCOPE,
            state: state,
            nonce: nonce,
        });

        const authUrl = `${
            this.SSO_CONFIG.AUTHORIZATION_URL
        }?${params.toString()}`;
        console.log('authUrl', authUrl);
        window.location.href = authUrl;
    }

    authenticateWithVieID(code: string): Observable<any> {
        console.log('Đang xử lý xác thực với code:', code);
        return of({ success: true }).pipe(delay(3000));
    }

    /**
     * Xử lý callback sau khi xác thực thành công
     */
    handleCallback(code: string, state: string): Observable<BYTUserInfo> {
        // Verify state để chống CSRF
        const savedState = sessionStorage.getItem('oauth_state');
        if (state !== savedState) {
            throw new Error('Invalid state parameter - possible CSRF attack');
        }

        return this.getAccessToken(code).pipe(
            map((tokenResponse: TokenResponse) => {
                // Lưu token
                this.saveTokens(tokenResponse);
                return tokenResponse.access_token;
            }),
            switchMap((accessToken: string) => this.getUserInfo(accessToken)),
            map((userInfo: BYTUserInfo) => {
                this.currentUserSubject.next(userInfo);
                this.saveUserToStorage(userInfo);
                sessionStorage.removeItem('oauth_state');
                sessionStorage.removeItem('oauth_nonce');
                return userInfo;
            }),
            catchError((error) => {
                console.error('SSO callback error:', error);
                throw error;
            })
        );
    }

    /**
     * Lấy Access Token từ Authorization Code
     */
    private getAccessToken(code: string): Observable<TokenResponse> {
        const headers = new HttpHeaders({
            'Content-Type': 'application/x-www-form-urlencoded',
        });

        const body = new URLSearchParams({
            grant_type: 'authorization_code',
            client_id: this.SSO_CONFIG.CLIENT_ID,
            client_secret: this.SSO_CONFIG.CLIENT_SECRET,
            code: code,
            redirect_uri: this.getCallbackUrl(),
        });

        return this.http.post<TokenResponse>(
            this.SSO_CONFIG.TOKEN_URL,
            body.toString(),
            { headers }
        );
    }

    /**
     * Lấy thông tin người dùng từ Access Token
     */
    private getUserInfo(accessToken: string): Observable<BYTUserInfo> {
        const headers = new HttpHeaders({
            Authorization: `Bearer ${accessToken}`,
        });

        return this.http.get<BYTUserInfo>(this.SSO_CONFIG.USERINFO_URL, {
            headers,
        });
    }

    /**
     * Refresh Access Token
     */
    refreshToken(): Observable<TokenResponse> {
        const refreshToken = localStorage.getItem('byt_refresh_token');

        if (!refreshToken) {
            throw new Error('No refresh token available');
        }

        const headers = new HttpHeaders({
            'Content-Type': 'application/x-www-form-urlencoded',
        });

        const body = new URLSearchParams({
            grant_type: 'refresh_token',
            client_id: this.SSO_CONFIG.CLIENT_ID,
            client_secret: this.SSO_CONFIG.CLIENT_SECRET,
            refresh_token: refreshToken,
        });

        return this.http
            .post<TokenResponse>(this.SSO_CONFIG.TOKEN_URL, body.toString(), {
                headers,
            })
            .pipe(
                map((tokenResponse: TokenResponse) => {
                    this.saveTokens(tokenResponse);
                    return tokenResponse;
                })
            );
    }

    /**
     * Đăng xuất SSO
     */
    logout(): void {
        const redirectUri = encodeURIComponent(this.SSO_CONFIG.REDIRECT_URI);
        const logoutUrl = `${this.SSO_CONFIG.LOGOUT_URL}?redirect_uri=${redirectUri}`;

        // Xóa dữ liệu local
        this.clearLocalData();

        // Redirect đến trang logout của BYT
        window.location.href = logoutUrl;
    }

    /**
     * Kiểm tra xem người dùng đã đăng nhập chưa
     */
    isLoggedIn(): boolean {
        const token = localStorage.getItem('byt_access_token');
        const user = this.currentUserSubject.value;
        return !!(token && user);
    }

    /**
     * Lấy thông tin người dùng hiện tại
     */
    getCurrentUser(): BYTUserInfo | null {
        return this.currentUserSubject.value;
    }

    /**
     * Kiểm tra token có hết hạn không
     */
    isTokenExpired(): boolean {
        const expiryTime = localStorage.getItem('byt_token_expiry');
        if (!expiryTime) return true;

        return Date.now() > parseInt(expiryTime);
    }

    // Utility methods
    private generateRandomState(): string {
        return (
            Math.random().toString(36).substring(2, 15) +
            Math.random().toString(36).substring(2, 15)
        );
    }

    private generateRandomNonce(): string {
        return (
            Math.random().toString(36).substring(2, 15) +
            Math.random().toString(36).substring(2, 15)
        );
    }

    private getCallbackUrl(): string {
        // Có thể cấu hình callback URL khác nếu cần
        return `${window.location.origin}/auth/callback`;
    }

    private saveTokens(tokenResponse: TokenResponse): void {
        localStorage.setItem('byt_access_token', tokenResponse.access_token);
        localStorage.setItem('byt_refresh_token', tokenResponse.refresh_token);
        localStorage.setItem('byt_id_token', tokenResponse.id_token);

        // Tính thời gian hết hạn
        const expiryTime = Date.now() + tokenResponse.expires_in * 1000;
        localStorage.setItem('byt_token_expiry', expiryTime.toString());
    }

    private saveUserToStorage(userInfo: BYTUserInfo): void {
        localStorage.setItem('byt_user_info', JSON.stringify(userInfo));
    }

    private loadUserFromStorage(): void {
        const userInfo = localStorage.getItem('byt_user_info');
        if (userInfo) {
            try {
                const user = JSON.parse(userInfo);
                this.currentUserSubject.next(user);
            } catch (error) {
                console.error('Error parsing user info from storage:', error);
                localStorage.removeItem('byt_user_info');
            }
        }
    }

    private clearLocalData(): void {
        localStorage.removeItem('byt_access_token');
        localStorage.removeItem('byt_refresh_token');
        localStorage.removeItem('byt_id_token');
        localStorage.removeItem('byt_token_expiry');
        localStorage.removeItem('byt_user_info');
        sessionStorage.removeItem('oauth_state');
        sessionStorage.removeItem('oauth_nonce');
        this.currentUserSubject.next(null);
    }

    /**
     * Lấy Access Token hiện tại
     */
    getAccessTokenShowt(): string | null {
        return localStorage.getItem('byt_access_token');
    }

    /**
     * Decode ID Token để lấy thông tin cơ bản
     */
    decodeIdToken(): any {
        const idToken = localStorage.getItem('byt_id_token');
        if (!idToken) return null;

        try {
            const payload = idToken.split('.')[1];
            const decoded = atob(payload);
            return JSON.parse(decoded);
        } catch (error) {
            console.error('Error decoding ID token:', error);
            return null;
        }
    }

    /**
     * Lấy Access Token
     */
    getAccessTokenUser(): string | null {
        return localStorage.getItem('accessToken');
    }
    decodeAccessToken(): any | null {
        const token = this.getAccessTokenUser();
        console.log('Access Token:', token);
        if (!token) return null;

        try {
            const payloadBase64 = token.split('.')[1]; // Lấy phần payload
            // Convert Base64URL sang Base64 chuẩn
            const base64 = payloadBase64.replace(/-/g, '+').replace(/_/g, '/');
            // Thêm padding nếu cần
            const padded = base64.padEnd(
                base64.length + ((4 - (base64.length % 4)) % 4),
                '='
            );
            const decoded = atob(padded);
            return JSON.parse(decoded);
        } catch (error) {
            console.error('Error decoding access token:', error);
            return null;
        }
    }
}
