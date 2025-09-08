import kySoBanCoYeu from 'assets/json/kyso';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageEvent } from '@angular/material/paginator';
import { ApiService } from 'app/core/api/api.service';
import { IDocumentModel, IInvoice } from 'app/models/Document.Model';
import { BehaviorSubject, from, Observable, of, tap } from 'rxjs';
import { isNull } from 'lodash';

@Injectable({
    providedIn: 'root',
})
export class DoanhNghiepService {
    hoSoXuLys: BehaviorSubject<IDocumentModel[]> = new BehaviorSubject<
        IDocumentModel[]
    >([]);
    constructor(private _http: HttpClient, private _api: ApiService) { }

    submitProductAnnouncement(form: any): Observable<any> {
        return this._http.post(this._api.createProductAnnouncement(), form);
    }

    submitFoodSafetyCer(form: any): Observable<any> {
        return this._http.post(this._api.createFoodSafetyCer(), form);
    }

    submitForm01(form: any): Observable<any> {
        return this._http.post(this._api.send01(), form);
    }

    submitForm04(form: any): Observable<any> {
        return this._http.post(this._api.send04(), form);
    }
    btnSave(form: any, loaiThuTuc: string) {
        return this._http.post(this._api.saveDocumment(loaiThuTuc), form);
    }
    btnSend(form: any, loaiThuTuc: string) {
        return this._http.post(this._api.sendDocument(loaiThuTuc), form);
    }
    getDocumentById(
        documentId: string,
        documentTypeCode: string
    ): Observable<any> {
        return this._http.get(
            this._api.getDocumentById(documentId, documentTypeCode)
        );
    }

    get04ByDocumentId(documentId: string): Observable<any> {
        let params = new HttpParams();
        params = params.set('documentId', documentId);
        return this._http.get(this._api.createFoodSafetyCer(), {
            params: params,
        });
    }

    searchThuTuc(
        dto: any,
        receiveDate: Date | null,
        receiveDateEnd: Date | null,
        pageable: { page?: number; size?: number; sort?: string[] }
    ): Observable<any> {
        let params = new HttpParams();
        if (receiveDate) {
            params = params.set(
                'receiveDate',
                this.formatDateToISOString(receiveDate)
            );
        }
        if (receiveDateEnd) {
            params = params.set(
                'receiveDateEnd',
                this.formatDateToISOString(receiveDateEnd)
            );
        }
        if (pageable.page != null) {
            params = params.set('page', pageable.page.toString());
        }
        if (pageable.size != null) {
            params = params.set('size', pageable.size.toString());
        }
        if (pageable.sort && pageable.sort.length > 0) {
            pageable.sort.forEach((sortValue) => {
                params = params.append('sort', sortValue);
            });
        }
        return this._http.post(this._api.searchThuTuc(), dto, { params }).pipe(
            tap((response) => {
                this.hoSoXuLys.next(response);
                return of(response);
            })
        );
    }

    searchThuTucNormal(
        keyword: string | null,
        pageable: { page?: number; size?: number; sort?: string[] }
    ): Observable<any> {
        let params = new HttpParams();
        if (keyword != null) {
            params = params.set('keyword', keyword);
        }
        if (pageable.page != null) {
            params = params.set('page', pageable.page.toString());
        }
        if (pageable.size != null) {
            params = params.set('size', pageable.size.toString());
        }
        if (pageable.sort && pageable.sort.length > 0) {
            pageable.sort.forEach((sortValue) => {
                params = params.append('sort', sortValue);
            });
        }
        return this._http
            .get(this._api.searchThuTucNormal(), { params: params })
            .pipe(
                tap((response) => {
                    this.hoSoXuLys.next(response);
                    return of(response);
                })
            );
    }

    previewThanhToan(documentId: string): Observable<any> {
        let params = new HttpParams();
        if (documentId != null) {
            params = params.set('documentId', documentId);
        }
        return this._http.get(this._api.previewThanhToan(), { params: params });
    }

    thanhToan(invoiceDto: IInvoice, documentId: string): Observable<any> {
        return this._http.post(this._api.thanhToan(documentId), invoiceDto);
    }

    getPaymentHistory(
        documentId: string,
        pageable: { page?: number; size?: number; sort?: string[] }
    ): Observable<any> {
        let params = new HttpParams();
        if (documentId != null) {
            params = params.set('id', documentId);
        }
        if (pageable.page != null) {
            params = params.set('page', pageable.page.toString());
        }
        if (pageable.size != null) {
            params = params.set('size', pageable.size.toString());
        }
        if (pageable.sort && pageable.sort.length > 0) {
            pageable.sort.forEach((sortValue) => {
                params = params.append('sort', sortValue);
            });
        }
        return this._http.get(this._api.thanhToanHistory(), { params: params });
    }

    private formatDateToISOString(date: Date): string {
        return date.toISOString();
    }
    public getAttachFileByDocument(documentId: string) {
        return this._http.get(this._api.getDocumentResult(documentId, "")).pipe();
    }

    public getSupplementReqFileByDocument(documentId: string) {
        return this._http.get(this._api.getDocumentSupplementReq(documentId)).pipe();
    }

    public getRemedyReqFileByDocument(documentId: string, type: string) {
        return this._http.get(this._api.getDocumentResult(documentId, type)).pipe();
    }

    getCatProvince(): Observable<any> {
        return this._http.get(this._api.getCatProvince())
    }

    getCatWard(idProvince: string): Observable<any> {
        return this._http.get(this._api.getCatWard(idProvince))
    }

    deleteFile(idFileServer: string): Observable<any> {
        return this._http.delete(this._api.deleteFile(idFileServer))
    }

    getVCGAInfo() {
        return from(kySoBanCoYeu.ky_so_ban_co_yeu().then((res) => res).catch(err => {
            console.log(err);
        }))
    }

    getInforByUsername(username: string): Observable<any> {
        return this._http.get(this._api.getInforByUsername(username));
    }

    base64FileService(fileId: string): Observable<any> {
        return this._http
            .get(this._api.base64FileService(fileId))
            .pipe(tap((response) => of(response)));
    }
}
