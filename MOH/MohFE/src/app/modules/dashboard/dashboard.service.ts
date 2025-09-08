import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { ApiService } from 'app/core/api/api.service';
import { BehaviorSubject, Observable, of, tap } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class DashboardService {
    countAll: BehaviorSubject<number> = new BehaviorSubject<number>(0);
    countCanXuLy: BehaviorSubject<number> = new BehaviorSubject<number>(0);
    countDaCapPhep: BehaviorSubject<number> = new BehaviorSubject<number>(0);
    countXuLyDieuChinh: BehaviorSubject<number> = new BehaviorSubject<number>(
        0
    );
    countXuLyThuHoi: BehaviorSubject<number> = new BehaviorSubject<number>(0);
    countTheoDoi: BehaviorSubject<number> = new BehaviorSubject<number>(0);

    constructor(private _httpClient: HttpClient, private _api: ApiService) {}
    getCountAll(searchObj: any): Observable<any> {
        return this._httpClient.post(this._api.countAll(), searchObj).pipe(
            tap((response) => {
                this.countAll.next(response);
                return of(response);
            })
        );
    }
    getCountCanXuLy(searchObj: any): Observable<any> {
        return this._httpClient
            .post(this._api.countHoSoCanXuLy(), searchObj)
            .pipe(
                tap((response) => {
                    this.countCanXuLy.next(response);
                    return of(response);
                })
            );
    }
    getCountDaCapPhep(searchObj: any): Observable<any> {
        return this._httpClient
            .post(this._api.countHoSoDaCapPhep(), searchObj)
            .pipe(
                tap((response) => {
                    this.countDaCapPhep.next(response);
                    return of(response);
                })
            );
    }
    getCountXuLyDieuChinh(searchObj: any): Observable<any> {
        return this._httpClient
            .post(this._api.countHoSoXuLyDieuChinh(), searchObj)
            .pipe(
                tap((response) => {
                    this.countXuLyDieuChinh.next(response);
                    return of(response);
                })
            );
    }
    getCountXuLyThuHoi(searchObj: any): Observable<any> {
        return this._httpClient
            .post(this._api.countHoSoXuLyThuHoi(), searchObj)
            .pipe(
                tap((response) => {
                    this.countXuLyThuHoi.next(response);
                    return of(response);
                })
            );
    }
    getCountTheoDoi(searchObj: any): Observable<any> {
        return this._httpClient
            .post(this._api.countHoSoTheoDoi(), searchObj)
            .pipe(
                tap((response) => {
                    this.countTheoDoi.next(response);
                    return of(response);
                })
            );
    }
    
}
