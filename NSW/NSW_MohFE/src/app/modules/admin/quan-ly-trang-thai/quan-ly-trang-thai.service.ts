import { HttpClient, HttpClientModule } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageEvent } from '@angular/material/paginator';
import { ApiService } from 'app/core/api/api.service';
import { IStepStatusModel } from 'app/models/StepStatus.Model';
import { BehaviorSubject, Observable, of, tap } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class QuanLyTrangThaiService {
    editMode: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
    stepStatuses: BehaviorSubject<IStepStatusModel[]> = new BehaviorSubject<
        IStepStatusModel[]
    >([]);
    stepStatus: BehaviorSubject<IStepStatusModel> =
        new BehaviorSubject<IStepStatusModel>(null);
    constructor(private _httpClient: HttpClient, private _api: ApiService) {}
    getStepStatus(): Observable<any> {
        return this._httpClient.get(this._api.ap_getStepStatus()).pipe(
            tap((response) => {
                this.stepStatuses.next(response);
                return of(response);
            })
        );
    }
    searchStepStatus(
        searchObj: IStepStatusModel,
        event: PageEvent,
        sort?: string
    ): Observable<any> {
        return this._httpClient
            .post(this._api.ap_searchAllStepStatus(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.stepStatuses.next(response);
                    return of(response);
                })
            );
    }
    getStepStatusById(idStepStatus: string): Observable<any> {
        return this._httpClient
            .get(this._api.ap_getStepStatusById(idStepStatus))
            .pipe(
                tap((response) => {
                    this.stepStatus.next(response);
                    return of(response);
                })
            );
    }
    createStepStatus(postData: IStepStatusModel): Observable<any> {
        return this._httpClient
            .post(this._api.ap_createStepStatus(), postData)
            .pipe(tap((response) => of(response)));
    }
    updateStepStatus(postData: IStepStatusModel): Observable<any> {
        return this._httpClient
            .put(this._api.ap_updateStepStatus(postData.id), postData)
            .pipe(tap((response) => of(response)));
    }
    deleteStepStatus(idStepStatus: string): Observable<any> {
        return this._httpClient
            .delete(this._api.ap_deleteStepStatus(idStepStatus))
            .pipe(tap((response) => of(response)));
    }
    restoreStepStatus(idStepStatus: string) {
        return this._httpClient
            .post(this._api.ap_restoreStepStatus(idStepStatus), {})
            .pipe(tap((response) => of(response)));
    }
}
