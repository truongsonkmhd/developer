import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageEvent } from '@angular/material/paginator';
import { ApiService } from 'app/core/api/api.service';
import { IUserGroupModel } from 'app/models/UserGroup.Model';
import { map } from 'lodash';
import { BehaviorSubject, Observable, of, switchMap, take, tap } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class QuanLyNhomNguoiDungService {
    userGroups: BehaviorSubject<IUserGroupModel[]> = new BehaviorSubject<
        IUserGroupModel[]
    >([]);
    userGroup: BehaviorSubject<IUserGroupModel> =
        new BehaviorSubject<IUserGroupModel>(null);
    constructor(private _httpClient: HttpClient, private _api: ApiService) {}
    editMode: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
    getUserGroups(
        searchObject: IUserGroupModel,
        event: PageEvent,
        sort?: string
    ): Observable<unknown> {
        return this._httpClient
            .post(this._api.as_searchAllUserGroups(event, sort), searchObject)
            .pipe(
                tap((response: any) => {
                    this.userGroups.next(response);
                    return of(response);
                })
            );
    }
    getUserGroupById(idUserGroup: string): Observable<any> {
        return this._httpClient
            .get(this._api.as_getUserGroupById(idUserGroup))
            .pipe(
                tap((response) => {
                    this.userGroup.next(response);
                    return of(response);
                })
            );
    }
    createUserGroup(postData: IUserGroupModel): Observable<any> {
        return this._httpClient
            .post(this._api.as_createUserGroup(), postData)
            .pipe(tap((response) => of(response)));
    }
    updateUserGroup(postData: IUserGroupModel): Observable<any> {
        return this._httpClient
            .put(this._api.as_updateUserGroup(postData.id), postData)
            .pipe(tap((response) => of(response)));
    }
    deleteUserGroup(idUserGroup: string): Observable<any> {
        return this._httpClient
            .delete(this._api.as_deleteUserGroup(idUserGroup))
            .pipe(tap((response) => of(response)));
    }
}
