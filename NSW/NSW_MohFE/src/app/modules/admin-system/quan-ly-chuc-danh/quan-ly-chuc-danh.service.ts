import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageEvent } from '@angular/material/paginator';
import { ApiService } from 'app/core/api/api.service';
import { IChucDanhModel } from 'app/models/ChucDanh.Model';
import { map } from 'lodash';
import { BehaviorSubject, Observable, of, switchMap, take, tap } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class QuanLyChucDanhService {
    ranks: BehaviorSubject<any> = new BehaviorSubject<any>({
        status: false,
    });
    rank: BehaviorSubject<IChucDanhModel> = new BehaviorSubject<IChucDanhModel>(
        null
    );
    editMode: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
    constructor(private _httpClient: HttpClient, private _api: ApiService) {}

    getRanks(
        searchObject: IChucDanhModel,
        event: PageEvent,
        sort: string = 'name,desc'
    ): Observable<unknown> {
        return this._httpClient
            .post(this._api.as_searchAllRanks(event, sort), searchObject)
            .pipe(
                tap((response: any) => {
                    this.ranks.next(response);
                    return of(response);
                })
            );
    }
    getRankById(idchucDanh: string): Observable<any> {
        return this._httpClient.get(this._api.as_getRankById(idchucDanh)).pipe(
            tap((response) => {
                this.rank.next(response);
                return of(response);
            })
        );
    }

    createRank(postData: IChucDanhModel): Observable<any> {
        return this._httpClient
            .post(this._api.as_createRank(), postData)
            .pipe(tap((response) => of(response)));
    }

    updateRank(postData: IChucDanhModel): Observable<any> {
        return this._httpClient
            .put(this._api.as_updateRank(postData.id), postData)
            .pipe(tap((response) => of(response)));
    }
    deleteRank(idchucDanh: string): Observable<any> {
        return this._httpClient
            .delete(this._api.as_deleteRank(idchucDanh))
            .pipe(tap((response) => of(response)));
    }
}
