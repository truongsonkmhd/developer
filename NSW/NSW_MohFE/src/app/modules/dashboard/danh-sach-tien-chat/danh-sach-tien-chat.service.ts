import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageEvent } from '@angular/material/paginator';
import { ApiService } from 'app/core/api/api.service';
import { BehaviorSubject, Observable, of, tap } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class DanhSachTienChatService {
    tienChats: BehaviorSubject<any> = new BehaviorSubject<any>([]);
    tienChat: BehaviorSubject<any> = new BehaviorSubject<any>(null);
    constructor(private http: HttpClient, private _api: ApiService) {}
    searchTienChat(searchObj: any, event: PageEvent): Observable<any> {
        return this.http.post(this._api.searchTienChat(event), searchObj).pipe(
            tap((response: any) => {
                this.tienChats.next(response);
                return of(response);
            })
        );
    }
    getTienChatById(searchObj: any, id: string): Observable<any> {
        return this.http
            .post(this._api.getDetailTienChatById(id), searchObj)
            .pipe(
                tap((response) => {
                    this.tienChat.next(response);
                    return of(response);
                })
            );
    }
    exportExcel(searchObj: any): Observable<any> {
        return this.http.post(this._api.exportExcel(), searchObj).pipe(
            tap((response) => {
                return of(response);
            })
        );
    }
}
