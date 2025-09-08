import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageEvent } from '@angular/material/paginator';
import { ApiService } from 'app/core/api/api.service';
import { ICompanyModel } from 'app/models/Company.Model';
import { BehaviorSubject, Observable, of, tap } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class DanhSachDoanhNghiepService {
    doanhNghieps: BehaviorSubject<ICompanyModel[]> = new BehaviorSubject<
        ICompanyModel[]
    >([]);
    doanhNghiep: BehaviorSubject<ICompanyModel> =
        new BehaviorSubject<ICompanyModel>(null);
    constructor(private _httpClient: HttpClient, private _api: ApiService) {}
    searchCompanyInfo(
        searchObj: ICompanyModel,
        event: PageEvent,
        sort?: string
    ): Observable<any> {
        return this._httpClient
            .post(this._api.searchCompanyInfo(event, sort), searchObj)
            .pipe(
                tap((response: any) => {
                    this.doanhNghieps.next(response);
                    return of(response);
                })
            );
    }
    getCompanyInfoById(
        searchObj: ICompanyModel,
        idCompany: string
    ): Observable<any> {
        return this._httpClient
            .post(this._api.getCompanyInfoById(idCompany), searchObj)
            .pipe(
                tap((response) => {
                    this.doanhNghiep.next(response);
                    return of(response);
                })
            );
    }
}
