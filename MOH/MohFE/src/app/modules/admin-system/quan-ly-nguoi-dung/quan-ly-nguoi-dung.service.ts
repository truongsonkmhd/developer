import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageEvent } from '@angular/material/paginator';
import { ApiService } from 'app/core/api/api.service';
import { IUserModel } from 'app/models/User.Model';
import { map } from 'lodash';
import { BehaviorSubject, Observable, of, switchMap, take, tap } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class QuanLyNguoiDungService {
    users: BehaviorSubject<any> = new BehaviorSubject<any>({
        status: false,
    });
    user: BehaviorSubject<IUserModel> = new BehaviorSubject<IUserModel>(null);
    editMode: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
    constructor(private _httpClient: HttpClient, private _api: ApiService) {}

    getUsers(
        searchObject: IUserModel,
        event: PageEvent,
        sort: string = 'fullName,desc'
    ): Observable<unknown> {
        return this._httpClient
            .post(this._api.as_searchAllUsers(event, sort), searchObject)
            .pipe(
                tap((response: any) => {
                    console.log('er');

                    this.users.next(response);
                    return of(response);
                })
            );
    }
    getUserById(idUser: string): Observable<any> {
        return this._httpClient.get(this._api.as_getUserById(idUser)).pipe(
            tap((response) => {
                this.user.next(response);
                return of(response);
            })
        );
    }
    getSignatureInformationByUser(idUser: string): Observable<any> {
        return this._httpClient
            .get(this._api.as_getSignatureInfoByUser(idUser))
            .pipe(tap((response) => of(response)));
    }
    createUser(postData: IUserModel): Observable<any> {
        return this._httpClient
            .post(this._api.as_createUser(), postData)
            .pipe(tap((response) => of(response)));
    }
    saveSignature(postData: any): Observable<any> {
        return this._httpClient
            .post(this._api.as_saveSignatureInfo(), postData)
            .pipe(tap((response) => of(response)));
    }
    updateSignature(postData: any): Observable<any> {
        return this._httpClient
            .put(this._api.as_updateSignatureInfo(postData.id), postData)
            .pipe(tap((response) => of(response)));
    }
    updateUser(postData: IUserModel): Observable<any> {
        return this._httpClient
            .put(this._api.as_updateUser(postData.id), postData)
            .pipe(tap((response) => of(response)));
    }
    deleteUser(idUser: string): Observable<any> {
        return this._httpClient
            .delete(this._api.as_deleteUser(idUser))
            .pipe(tap((response) => of(response)));
    }
    searchRole(): Observable<any> {
        return this._httpClient
            .get(this._api.as_getRoles())
            .pipe(tap((response) => of(response)));
    }
    searchRanks(): Observable<any> {
        return this._httpClient
            .get(this._api.as_getRanks())
            .pipe(tap((response) => of(response)));
    }
}
