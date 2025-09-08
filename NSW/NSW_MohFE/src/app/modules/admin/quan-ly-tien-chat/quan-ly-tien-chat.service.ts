import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageEvent } from '@angular/material/paginator';
import { ApiService } from 'app/core/api/api.service';
import { IDrugPrecursorModel } from 'app/models/DrugPrecursor.Model';
import { BehaviorSubject, Observable, of, tap } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class QuanLyTienChatService {
    editMode: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
    tienChats: BehaviorSubject<IDrugPrecursorModel[]> = new BehaviorSubject<
        IDrugPrecursorModel[]
    >([]);
    tienChat: BehaviorSubject<IDrugPrecursorModel> =
        new BehaviorSubject<IDrugPrecursorModel>(null);
    constructor(private _api: ApiService, private _httpClient: HttpClient) {}
    searchAllTienChat(
        searchObj: IDrugPrecursorModel,
        event: PageEvent
    ): Observable<any> {
        return this._httpClient
            .post(this._api.searchAllTienChat(event), searchObj)
            .pipe(
                tap((response) => {
                    this.tienChats.next(response);
                    return of(response);
                })
            );
    }
    getTienChatById(id: string): Observable<any> {
        return this._httpClient.get(this._api.getTienChatById(id)).pipe(
            tap((response) => {
                this.tienChat.next(response);
                return of(response);
            })
        );
    }
    syncTienChat(): Observable<any> {
        return this._httpClient
            .post(this._api.syncTienChatToNSW(), {})
            .pipe(tap((response) => of(response)));
    }
    updateTienChat(id: string, tienChat: IDrugPrecursorModel): Observable<any> {
        return this._httpClient
            .put(this._api.updateTienChatById(id), tienChat)
            .pipe(tap((response) => of(response)));
    }
    createTienChat(tienChat: IDrugPrecursorModel): Observable<any> {
        return this._httpClient
            .post(this._api.createTienChat(), tienChat)
            .pipe(tap((response) => of(response)));
    }
    deleteTienChat(id: string) {
        return this._httpClient
            .delete(this._api.deleteTienChatById(id))
            .pipe(tap((response) => of(response)));
    }
    restoreTienChat(id: string) {
        return this._httpClient
            .post(this._api.restoreTienChat(id), {})
            .pipe(tap((response) => of(response)));
    }
}
