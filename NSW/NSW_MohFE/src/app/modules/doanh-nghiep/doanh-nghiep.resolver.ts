import { Injectable } from "@angular/core";
import { ActivatedRouteSnapshot, Resolve, RouterStateSnapshot } from "@angular/router";
import { DoanhNghiepService } from "./doanh-nghiep.service";
import { Observable } from "rxjs";
import { ChuKyService } from "./chu-ky.service";

@Injectable({
    providedIn: 'root'
})
export class ListThuTucResolver implements Resolve<any> {
    constructor(
        private _doanhNghiepService: DoanhNghiepService,
    ) { }

    resolve(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): Observable<any> {
        const pageIndex = route.queryParamMap.get('pageIndex')
            ? parseInt(route.queryParamMap.get('pageIndex'))
            : 0;
        return this._doanhNghiepService.searchThuTucNormal(null, {
            page: pageIndex,
            size: 10,
            sort: ['modifiedDate,desc'],
        })
    }
}

@Injectable({
    providedIn: 'root'
})
export class ListChuKyResolver implements Resolve<any> {
    constructor(
        private _chuKyService: ChuKyService,
    ) { }

    resolve(route: ActivatedRouteSnapshot, state: RouterStateSnapshot) {
        const pageIndex = route.queryParamMap.get('pageIndex')
            ? parseInt(route.queryParamMap.get('pageIndex'))
            : 0;
        return this._chuKyService.searchChuKyNormal(null, {
            pageIndex: pageIndex,
            pageSize: 10,
            length: 0
        }, 'stt,desc')
    }
}