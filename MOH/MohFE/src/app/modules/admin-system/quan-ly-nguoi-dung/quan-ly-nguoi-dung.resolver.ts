import { Injectable } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    Router,
    RouterStateSnapshot,
} from '@angular/router';
import { Observable, catchError, throwError } from 'rxjs';
import { QuanLyNguoiDungService } from './quan-ly-nguoi-dung.service';

@Injectable({
    providedIn: 'root',
})
export class NguoiDungResolver {
    idUserGroup: string;
    constructor(
        private _quanLyNguoiDungService: QuanLyNguoiDungService,
        private _router: Router
    ) {}
    /**
     * Resolver
     *
     * @param route
     * @param state
     */
    resolve(
        route: ActivatedRouteSnapshot,
        state: RouterStateSnapshot
    ): Observable<any> {
        this.idUserGroup = route.paramMap.get('id');

        return this._quanLyNguoiDungService
            .getUserById(this.idUserGroup)
            .pipe(
                catchError((err) => {
                    console.error(err);

                    // Get the parent url
                    const parentUrl = state.url
                        .split('/')
                        .slice(0, -1)
                        .join('/');

                    // Navigate to there
                    this._router.navigateByUrl(parentUrl);

                    // Throw an error
                    return throwError(err);
                })
            );
    }
}
