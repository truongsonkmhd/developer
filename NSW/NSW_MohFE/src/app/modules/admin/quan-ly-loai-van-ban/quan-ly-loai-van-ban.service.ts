import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { ApiService } from 'app/core/api/api.service';
import { IDocumentTypeModel } from 'app/models/DocumentType.Model';
import { IProcessesModel } from 'app/models/Processes.Model';
import { BehaviorSubject, Observable, of, tap } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class QuanLyLoaiVanBanService {
    processes: BehaviorSubject<IProcessesModel[]> = new BehaviorSubject<
        IProcessesModel[]
    >([]);
    documentTypes: BehaviorSubject<IDocumentTypeModel[]> = new BehaviorSubject<
        IDocumentTypeModel[]
    >([]);
    documentType: BehaviorSubject<IDocumentTypeModel> =
        new BehaviorSubject<IDocumentTypeModel>(null);
    editMode: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
    constructor(private _api: ApiService, private _httpClient: HttpClient) {}
    getAllDocumentType(): Observable<any> {
        return this._httpClient.get(this._api.admin_GetDocumentType()).pipe(
            tap((response: any) => {
                this.documentTypes.next(response);
                return of(response);
            })
        );
    }
    getAllProcesses(): Observable<any> {
        return this._httpClient.get(this._api.admin_GetProcesses()).pipe(
            tap((response: any) => {
                this.processes.next(response?.data);
                return of(response);
            })
        );
    }
    updateDocumentType(
        documentType: IDocumentTypeModel
    ): Observable<IDocumentTypeModel> {
        return this._httpClient
            .put(
                this._api.admin_UpdateDocumentType(documentType.id),
                documentType
            )
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getById(idLoaiVanBan: string): Observable<any> {
        return this._httpClient
            .get(this._api.admin_GetDocumentTypeById(idLoaiVanBan))
            .pipe(
                tap((response) => {
                    this.documentType.next(response);
                    return of(response);
                })
            );
    }
}
