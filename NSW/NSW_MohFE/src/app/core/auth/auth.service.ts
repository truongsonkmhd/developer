import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { AuthUtils } from 'app/core/auth/auth.utils';
import { UserService } from 'app/core/user/user.service';
import {
    catchError,
    Observable,
    of,
    Subject,
    switchMap,
    takeUntil,
    throwError,
} from 'rxjs';
import { ApiService } from '../api/api.service';
import { stringify } from 'crypto-js/enc-base64';
import { Router } from '@angular/router';
import { IUserBytModel } from 'app/models/UserBytResponse.Model';

@Injectable({ providedIn: 'root' })
export class AuthService {
    private _authenticated: boolean = false;

    /**
     * Constructor
     */
    constructor(
        private _httpClient: HttpClient,
        private _userService: UserService,
        private _api: ApiService,
        private _router: Router
    ) { }
    private _unsubscribeAll: Subject<any> = new Subject<any>();
    // -----------------------------------------------------------------------------------------------------
    // @ Accessors
    // -----------------------------------------------------------------------------------------------------

    /**
     * Setter & getter for access token
     */
    set accessToken(token: string) {
        localStorage.setItem('accessToken', token);
    }

    get accessToken(): string {
        return localStorage.getItem('accessToken') ?? '';
    }

    /**
     * Setter & getter for access token
     */
    set refreshToken(token: string) {
        localStorage.setItem('refreshToken', token);
    }

    get refreshToken(): string {
        return localStorage.getItem('refreshToken') ?? '';
    }

    // -----------------------------------------------------------------------------------------------------
    // @ Public methods
    // -----------------------------------------------------------------------------------------------------

    /**
     * Forgot password
     *
     * @param email
     */
    forgotPassword(email: string): Observable<any> {
        return this._httpClient.post('api/auth/forgot-password', email);
    }

    /**
     * Reset password
     *
     * @param password
     */
    resetPassword(password: string): Observable<any> {
        return this._httpClient.post('api/auth/reset-password', password);
    }

    /**
     * Sign in
     *
     * @param credentials
     */
    signIn(credentials: {
        username: string;
        password: string;
    }): Observable<any> {
        // Throw error, if the user is already logged in
        if (this._authenticated) {
            return throwError('User is already logged in.');
        }

        return this._httpClient
            .post(this._api.login_authenticate(), credentials)
            .pipe(
                switchMap((response: any) => {
                    // Store the access token in the local storage
                    this.accessToken = response.data.token;
                    this.refreshToken = response.data.refreshToken;

                    // Set the authenticated flag to true
                    this._authenticated = true;

                    // Store the user on the user service
                    this._userService.user = response.data.user;
                    // Return a new observable with the response
                    return of(response);
                })
            );
    }

    /**
     * Sign in using the access token
     */
    signInWithRefreshToken(): Observable<any> {
        return this._httpClient
            .post(this._api.login_refreshToken(), this.refreshToken)
            .pipe(
                catchError(() =>
                // Return false
                {
                    this.signOut();
                    return of(false);
                }
                ),
                switchMap((response: any) => {
                    if (!response) {
                        return of(false);
                    }
                    if (response.data.token) {
                        this.accessToken = response.data.token;
                        this.refreshToken = response.data.refreshToken;
                    }

                    // Set the authenticated flag to true
                    this._authenticated = true;

                    // Store the user on the user service
                    this._userService.user = response.data.user;

                    // Return true
                    return of(true);
                })
            );
    }

    /**
     * Sign out
     */
    signOut(): Observable<any> {
        // Remove the access token from the local storage
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        // Set the authenticated flag to false
        this._authenticated = false;

        // Return the observable
        return of(true);
    }

    /**
     * Sign up
     *
     * @param user
     */
    signUp(user: {
        name: string;
        email: string;
        password: string;
        company: string;
    }): Observable<any> {
        return this._httpClient.post('api/auth/sign-up', user);
    }

    /**
     * Unlock session
     *
     * @param credentials
     */
    unlockSession(credentials: {
        email: string;
        password: string;
    }): Observable<any> {
        return this._httpClient.post('api/auth/unlock-session', credentials);
    }

    /**
     * Check the authentication status
     */
    check(): Observable<boolean> {
        // Check if the user is logged in

        if (this._authenticated) {
            return of(true);
        }

        // Check the access token availability
        if (!this.accessToken) {
            return of(false);
        }

        // Check the access token expire date
        if (AuthUtils.isTokenExpired(this.accessToken) && !this.refreshToken) {
            return of(false);
        }

        // If the access token exists, and it didn't expire, sign in using it
        return this.signInWithRefreshToken();
    }


    signInWithEid(authorizationCode: string): Observable<any> {
        return this._httpClient
            .post(this._api.login_signInWithEid(), authorizationCode)
            .pipe(
                switchMap((response: any) => {
        
                    this.accessToken = response.data.token;
                    this.refreshToken = response.data.refreshToken;

                    // Set the authenticated flag to true
                    this._authenticated = true;

                    // Store the user on the user service
                    this._userService.user = response.data.user;

                    return of(response);
                }),
                catchError((error) => {
                    console.error('Đăng nhập EID thất bại:', error);
                    return throwError(() => error);
                })
            );
    }

}
