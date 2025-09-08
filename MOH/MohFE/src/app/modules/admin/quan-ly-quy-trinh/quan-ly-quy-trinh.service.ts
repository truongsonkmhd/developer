import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageEvent } from '@angular/material/paginator';
import { ApiService } from 'app/core/api/api.service';
import { IProcessesModel } from 'app/models/Processes.Model';
import { IUserModel } from 'app/models/User.Model';
import { IUserGroupModel } from 'app/models/UserGroup.Model';
import { BehaviorSubject, Observable, of, tap } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class QuanLyQuyTrinhService {
    users: BehaviorSubject<IUserModel[]> = new BehaviorSubject<IUserModel[]>(
        []
    );
    quyTrinhs: BehaviorSubject<IProcessesModel[]> = new BehaviorSubject<
        IProcessesModel[]
    >([]);

    quyTrinh: BehaviorSubject<IProcessesModel> =
        new BehaviorSubject<IProcessesModel>(null);
    userGroups: BehaviorSubject<IUserGroupModel[]> = new BehaviorSubject<
        IUserGroupModel[]
    >([]);
    constructor(private _httpClient: HttpClient, private _api: ApiService) {}
    createQuyTrinh(postData: any): Observable<IProcessesModel> {
        return this._httpClient
            .post(this._api.admin_CreateProcesses(), postData)
            .pipe(
                tap((response: any) => {
                    return of(response);
                })
            );
    }
    updateQuyTrinh(idQuyTrinh: string, postData): Observable<IProcessesModel> {
        return this._httpClient
            .put(this._api.admin_UpdateProcesses(idQuyTrinh), postData)
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    deleteQuyTrinh(idQuyTrinh: string): Observable<any> {
        return this._httpClient
            .delete(this._api.admin_DeleteProcesses(idQuyTrinh))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    restoreQuyTrinh(idQuyTrinh: string): Observable<any> {
        return this._httpClient
            .post(this._api.ap_RestoreProcess(idQuyTrinh), {})
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getQuyTrinhs(): Observable<IProcessesModel[]> {
        return this._httpClient.get(this._api.admin_GetProcesses()).pipe(
            tap((response: any) => {
                this.quyTrinhs.next(response);
                return of(response?.data);
            })
        );
    }
    getQuyTrinhById(idQuyTrinh: string): Observable<IProcessesModel> {
        return this._httpClient
            .get(this._api.admin_GetProcessesById(idQuyTrinh))
            .pipe(
                tap((response: any) => {
                    this.quyTrinh.next(response?.data);
                    return of(response?.data);
                })
            );
    }
    getStepInProcessByProcessId(idQuyTrinh: string): Observable<any> {
        return this._httpClient
            .get(this._api.admin_GetStepInProcessByProcessId(idQuyTrinh))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getUsers(): Observable<any> {
        return this._httpClient.get(this._api.admin_GetUsers()).pipe(
            tap((response) => {
                this.users.next(response);
                return of(response);
            })
        );
    }
    getUserGroups(
        searhcObj: IUserGroupModel,
        event: PageEvent,
        sort?: string
    ): Observable<any> {
        return this._httpClient
            .post(this._api.ap_searchAllUserGroups(event, sort), searhcObj)
            .pipe(
                tap((response) => {
                    this.userGroups.next(response);
                    return of(response);
                })
            );
    }
    getUserByUserGroup(
        idUserGroup: string,
        searchObject: IUserModel,
        event: PageEvent,
        sort?: string
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.ap_searchAllUserByUserGroup(idUserGroup, event, sort),
                searchObject
            )
            .pipe(
                tap((response) => {
                    this.users.next(response);
                    return of(response);
                })
            );
    }
    searchAllQuyTrinh(
        searchObject: IProcessesModel,
        event: PageEvent,
        sort?: string
    ): Observable<any> {
        return this._httpClient
            .post(this._api.admin_SearchAllProcesses(event, sort), searchObject)
            .pipe(
                tap((response) => {
                    this.quyTrinhs.next(response);
                    return of(response);
                })
            );
    }
    getStepStatus(): Observable<any> {
        return this._httpClient
            .get(this._api.ap_getStepStatus())
            .pipe(tap((response) => of(response)));
    }
}
