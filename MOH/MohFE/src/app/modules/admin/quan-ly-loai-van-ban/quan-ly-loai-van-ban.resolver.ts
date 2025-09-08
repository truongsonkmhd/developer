import {
    ActivatedRouteSnapshot,
    Router,
    RouterStateSnapshot,
} from '@angular/router';
import { QuanLyLoaiVanBanService } from './quan-ly-loai-van-ban.service';
import { Observable, catchError, throwError } from 'rxjs';
import { Injectable } from '@angular/core';

@Injectable({
    providedIn: 'root',
})
export class QuanLyLoaiVanBanResolver {
    idLoaiVanBan: string;
    constructor(
        private _quanLyLoaiVanBanService: QuanLyLoaiVanBanService,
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
        this.idLoaiVanBan = route.paramMap.get('id');
        return this._quanLyLoaiVanBanService.getById(this.idLoaiVanBan).pipe(
            catchError((err) => {
                const parentUrl = state.url.split('/').slice(0, -1).join('/');
                this._router.navigateByUrl(parentUrl);
                return throwError(err);
            })
        );
    }
}
