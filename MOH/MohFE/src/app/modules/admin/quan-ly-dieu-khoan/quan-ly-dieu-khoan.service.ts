import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageEvent } from '@angular/material/paginator';
import { ApiService } from 'app/core/api/api.service';
import { TermModel } from 'app/models/Term.Model';
import { BehaviorSubject, Observable, of, tap } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class QuanLyDieuKhoanService {
    editMode: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
    terms: BehaviorSubject<TermModel[]> = new BehaviorSubject<TermModel[]>([]);
    term: BehaviorSubject<TermModel> = new BehaviorSubject<TermModel>(null);
    constructor(private _api: ApiService, private _httpClient: HttpClient) {}

    searchTerms(searchObj: TermModel, event: PageEvent): Observable<any> {
        return this._httpClient
            .post(this._api.searchTerms(event), searchObj)
            .pipe(
                tap((response) => {
                    this.terms.next(response);
                    return of(response);
                })
            );
    }
    searchAllTerms(searchObj: TermModel, event: PageEvent): Observable<any> {
        return this._httpClient
            .post(this._api.searchAllTerms(event), searchObj)
            .pipe(
                tap((response) => {
                    this.terms.next(response);
                    return of(response);
                })
            );
    }
    getTermById(id: string): Observable<any> {
        return this._httpClient.get(this._api.getTermById(id)).pipe(
            tap((response) => {
                this.term.next(response);
                return of(response);
            })
        );
    }
    syncTerm(idTerm: string) {
        return this._httpClient
            .post(this._api.syncTermToNSW(idTerm), {})
            .pipe(tap((response) => of(response)));
    }
    createTerm(term: TermModel): Observable<any> {
        return this._httpClient
            .post(this._api.createTerm(), term)
            .pipe(tap((response) => of(response)));
    }
    updateTerm(id: string, term: TermModel): Observable<any> {
        return this._httpClient
            .put(this._api.updateTermById(id), term)
            .pipe(tap((response) => of(response)));
    }
    deleteTerm(id: string): Observable<any> {
        return this._httpClient
            .delete(this._api.deleteTermById(id))
            .pipe(tap((response) => of(response)));
    }
}
