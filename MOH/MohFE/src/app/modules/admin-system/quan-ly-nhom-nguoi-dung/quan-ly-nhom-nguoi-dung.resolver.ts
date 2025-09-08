import { Injectable } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    Router,
    RouterStateSnapshot,
} from '@angular/router';
import { QuanLyNhomNguoiDungService } from './quan-ly-nhom-nguoi-dung.service';
import { Observable, catchError, throwError } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class NhomNguoiDungResolver {
    idUserGroup: string;
    constructor(
        private _quanLyNhomNguoiDungService: QuanLyNhomNguoiDungService,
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

        return this._quanLyNhomNguoiDungService
            .getUserGroupById(this.idUserGroup)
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
