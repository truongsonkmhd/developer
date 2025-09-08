import { HttpClient, HttpParams } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { PageEvent } from "@angular/material/paginator";
import { ApiService } from "app/core/api/api.service";
import { ISignatureInfo } from "app/models/Signature.Model";
import { BehaviorSubject, Observable, of, tap } from "rxjs";

@Injectable({
    providedIn: 'root',
})
export class ChuKyService {
    signatureInfo: BehaviorSubject<ISignatureInfo[]> = new BehaviorSubject<
            ISignatureInfo[]
        >([]);
    constructor(private _http: HttpClient, private _api: ApiService) { }

    searchChuKy(dto: any, event: PageEvent, sort: string): Observable<any>{
        return this._http.post(this._api.searchChuKy(event, sort), dto).pipe(
            tap((res) => {
                this.signatureInfo.next(res);
                return of(res);
            })
        )
    }

    searchChuKyNormal(keyword: string, event: PageEvent, sort: string): Observable<any>{
        let param = new HttpParams();
        if (keyword != null) {
            param = param.set('keyword', keyword);
        }
        return this._http.get(this._api.searchChuKyNormal(event,sort),{params: param}).pipe(
            tap((res) => {
                this.signatureInfo.next(res);
                return of(res);
            })
        )
    }

    saveChuKy(dto: any): Observable<any>{
        return this._http.post(this._api.saveChuKy(),dto);
    }

    updateChuKy(dto: any): Observable<any>{
        return this._http.patch(this._api.updateChuKy(),dto);
    }

    deleteChuKy(id: string): Observable<any>{
        return this._http.delete(this._api.deleteChuKy(id));
    }

    base64FileService(fileId: string): Observable<any> {
        return this._http.get(this._api.base64FileService(fileId));
    }
}