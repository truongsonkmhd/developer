import {
    HttpErrorResponse,
    HttpEvent,
    HttpHandlerFn,
    HttpRequest,
} from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { HotToastService } from '@ngneat/hot-toast';
import { TranslocoService } from '@ngneat/transloco';
import { AuthService } from 'app/core/auth/auth.service';
import { AuthUtils } from 'app/core/auth/auth.utils';
import {
    BehaviorSubject,
    catchError,
    Observable,
    switchMap,
    throwError,
} from 'rxjs';

/**
 * Intercept
 *
 * @param req
 * @param next
 */
export const authInterceptor = (
    req: HttpRequest<unknown>,
    next: HttpHandlerFn
): Observable<HttpEvent<unknown>> => {
    const authService = inject(AuthService);
    const _router: Router = inject(Router);
    const _toast: HotToastService = inject(HotToastService);
    const _translocoService: TranslocoService = inject(TranslocoService);
    // Clone the request object
    let newReq = req.clone();

    // Request
    //
    // If the access token didn't expire, add the Authorization header.
    // We won't add the Authorization header if the access token expired.
    // This will force the server to return a "401 Unauthorized" response
    // for the protected API routes which our response interceptor will
    // catch and delete the access token from the local storage while logging
    // the user out from the app.

    if (
        authService.accessToken &&
        !AuthUtils.isTokenExpired(authService.accessToken)
    ) {
        newReq = req.clone({
            headers: req.headers.set(
                'Authorization',
                'Bearer ' + authService.accessToken
            ),
        });
    }

    // Response
    return next(newReq).pipe(
        catchError((error) => {
            // Catch "401 Unauthorized" responses
            if (error instanceof HttpErrorResponse && error.status === 403) {
                _toast.error(_translocoService.translate('unAuthorize'));
                _router.navigate(['/home']);
            }
            if (error instanceof HttpErrorResponse && error.status === 401) {
                if (authService.refreshToken) {
                    if (_IsGetNewToken) {
                        // nếu đang trong quá trình lấy token mới thì đợi lấy xong mới thực hiện
                        return $IsGetNewTokenSubject.pipe(
                            switchMap((subscriptionData) => {
                                return next(
                                    req.clone({
                                        headers: req.headers.set(
                                            'Authorization',
                                            'Bearer ' + authService.accessToken
                                        ),
                                    })
                                );
                            })
                        );
                    } else {
                        // nếu đang ko lấy thì call API lấy token mới
                        _IsGetNewToken = true;
                        return authService.signInWithRefreshToken().pipe(
                            switchMap((authenicated: any) => {
                                _IsGetNewToken = false;

                                if (authenicated) {
                                    $IsGetNewTokenSubject.next(_IsGetNewToken); // thông báo là đã lấy xong token mới
                                    return next(
                                        req.clone({
                                            headers: req.headers.set(
                                                'Authorization',
                                                'Bearer ' +
                                                    authService.accessToken
                                            ),
                                        })
                                    );
                                }
                                _RedirectToLogin(authService, _router);
                            })
                        );
                    }
                } else {
                    _RedirectToLogin(authService, _router);
                }
            }

            return throwError(error);
        })
    );
};
let _IsGetNewToken = false; // biến đánh dấu xem có đang lấy token mới hay không
const $IsGetNewTokenSubject = new BehaviorSubject<boolean>(false);

const _RedirectToLogin = (authService: AuthService, _router: Router) => {
    // Sign out
    authService.signOut();

    // Reload the app
    // location.reload();

    // Reload the app
    _router.navigate(['/sign-in'], {
        queryParams: {
            redirectUrl: _router.url,
        },
    });
};
