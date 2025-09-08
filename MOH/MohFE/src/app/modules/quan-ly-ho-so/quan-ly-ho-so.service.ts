import { Injectable } from '@angular/core';
import { BehaviorSubject, from, Observable, of, pipe, Subscriber, tap } from 'rxjs';
import { IDocumentModel } from '../../models/Document.Model';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { ApiService } from 'app/core/api/api.service';
import { PageEvent } from '@angular/material/paginator';
import { IUserModel } from 'app/models/User.Model';
import { IStepDocModel } from 'app/models/StepDoc.Model';
import { IPhieuTrinhModel } from 'app/models/PhieuTrinh.Model';
import { DocumentHistoryModel } from 'app/models/DocumentHistory.Model';

import kySoBanCoYeu from 'assets/json/kyso';
import { ISupportDocument } from 'app/models/SupportDocument';
import { IPaymentReceiptModel } from 'app/models/PaymentReceipt.Model';
@Injectable({
    providedIn: 'root',
})
export class QuanLyHoSoService {
    _arrData: BehaviorSubject<any[]> = new BehaviorSubject<any[]>([]);
    hoSos: BehaviorSubject<IDocumentModel[]> = new BehaviorSubject<
        IDocumentModel[]
    >([]);
    hoSoXuLys: BehaviorSubject<IDocumentModel[]> = new BehaviorSubject<
        IDocumentModel[]
    >([]);
    hoSoDangThuHois: BehaviorSubject<IDocumentModel[]> = new BehaviorSubject<
        IDocumentModel[]
    >([]);
    hoSoDangDieuChinhs: BehaviorSubject<IDocumentModel[]> = new BehaviorSubject<
        IDocumentModel[]
    >([]);
    hoSoDaCapPheps: BehaviorSubject<IDocumentModel[]> = new BehaviorSubject<
        IDocumentModel[]
    >([]);
    hoSoXuLyHangLoat: BehaviorSubject<IDocumentModel[]> = new BehaviorSubject<
        IDocumentModel[]
    >([]);
    hoSoCoYeuCauDeXuats: BehaviorSubject<IDocumentModel[]> =
        new BehaviorSubject<IDocumentModel[]>([]);
    hoSoTheoDois: BehaviorSubject<IDocumentModel[]> = new BehaviorSubject<
        IDocumentModel[]
    >([]);
    hoSoDuocChiaSes: BehaviorSubject<IDocumentModel[]> = new BehaviorSubject<
        IDocumentModel[]
    >([]);
    danhSachPhieuTrinh: BehaviorSubject<IDocumentModel[]> = new BehaviorSubject<
        IDocumentModel[]
    >([]);
    phieuTrinh: BehaviorSubject<IDocumentModel[]> = new BehaviorSubject<
        IPhieuTrinhModel[]
    >([]);

    document: BehaviorSubject<IDocumentModel> =
        new BehaviorSubject<IDocumentModel>(null);
    users: BehaviorSubject<IUserModel[]> = new BehaviorSubject<IUserModel[]>(
        []
    );
    stepDocs: BehaviorSubject<IStepDocModel[]> = new BehaviorSubject<
        IStepDocModel[]
    >([]);
    lichSus: BehaviorSubject<DocumentHistoryModel[]> = new BehaviorSubject<
        DocumentHistoryModel[]
    >([]);
    dispatchNumber: BehaviorSubject<any> = new BehaviorSubject<any>('');
    constructor(private _httpClient: HttpClient, private _api: ApiService) { }
    getHoSoCanXuLy(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.getHoSoCanXuLy(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSoXuLys.next(response);
                    return of(response);
                })
            );
    }
    searchAllHoSoCanXuLy(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.searchAllHoSoCanXuLy(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSoXuLys.next(response);
                    return of(response);
                })
            );
    }
    getHoSoCoTheCapGiayPhep(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.getHoSoCoTheCapGiayPhep(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSos.next(response);
                    return of(response);
                })
            );
    }
    getHoSoCoTheDieuChinhGiayPhep(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.getHoSoCoTheDieuChinhGiayPhep(event, sort),
                searchObj
            )
            .pipe(
                tap((response) => {
                    this.hoSos.next(response);
                    return of(response);
                })
            );
    }
    getHoSoDaCapGiayPhep(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.getHoSoCoDaCapGiayPhep(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSoDaCapPheps.next(response);
                    return of(response);
                })
            );
    }
    getHoSoCoDeXuatGiayPhep(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.getHoSoCoDeXuatGiayPhep(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSoCoYeuCauDeXuats.next(response);
                    return of(response);
                })
            );
    }
    getHoSoDangThuHoiGiayPhep(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.getHoSoDangThuHoiGiayPhep(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSoDangThuHois.next(response);
                    return of(response);
                })
            );
    }
    getHoSoDangDieuChinhGiayPhep(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.getHoSoDangDieuChinhGiayPhep(event, sort),
                searchObj
            )
            .pipe(
                tap((response) => {
                    this.hoSoDangDieuChinhs.next(response);
                    return of(response);
                })
            );
    }
    searchAllHoSo(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.searchAllDocument(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSos.next(response);
                    return of(response);
                })
            );
    }
    searchAllHoSoChiaSe(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.searchAllDocumentChiaSe(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSos.next(response);
                    return of(response);
                })
            );
    }
    searchAllHoSoTheoDoi(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.searchAllHoSoTheoDoi(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSoTheoDois.next(response);
                    return of(response);
                })
            );
    }

    searchAllHoSoDuocChiaSe(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.searchAllHoSoDuocChiaSe(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSoDuocChiaSes.next(response);
                    return of(response);
                })
            );
    }

    searchHoSoTheoDoi(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.searchHoSoTheoDoi(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSoTheoDois.next(response);
                    return of(response);
                })
            );
    }

    searchHoSoDuocChiaSe(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.searchHoSoDuocChiaSe(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSoDuocChiaSes.next(response);
                    return of(response);
                })
            );
    }
    getHoSoById(idDocument: string): Observable<IDocumentModel> {
        return this._httpClient.get(this._api.getHoSoById(idDocument)).pipe(
            tap((response) => {
                this.document.next(response);
                return of(response);
            })
        );
    }
    getHoSoChiaSeById(idDocument: string): Observable<IDocumentModel> {
        return this._httpClient
            .get(this._api.getHoSoChiaSeById(idDocument))
            .pipe(
                tap((response) => {
                    this.document.next(response);
                    return of(response);
                })
            );
    }
    getCurrentStepByDocument(
        idDocument: string,
        loaiQuyTrinh?: string
    ): Observable<any> {
        return this._httpClient
            .get(this._api.getCurrentStepByDocument(idDocument, loaiQuyTrinh))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getNextStepByDocument(
        idDocument: string,
        loaiQuyTrinh?: string,
        isDocPass?: boolean
    ): Observable<any> {
        return this._httpClient
            .get(this._api.getNextStepByDocument(idDocument, loaiQuyTrinh, isDocPass))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }

    getDrugPrecursorByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getDrugPrecursorByDocument(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getShareDataDrugPrecursorByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getShareDataDrugPrecursorByDocument(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getBorderGateByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getBorderGateByDocument(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getShareDataBorderGateByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getShareDataBorderGateByDocument(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getCustomFormalityByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getFormalityByDocument(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getShareDataCustomFormalityByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getShareDataFormalityByDocument(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getVehiclesByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getVehicleByDocument(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getShareDataVehiclesByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getShareDataVehicleByDocument(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getAllVehicles(): Observable<any> {
        return this._httpClient.get(this._api.getAllVehicles()).pipe(
            tap((response) => {
                return of(response);
            })
        );
    }
    getAllBoderGates(): Observable<any> {
        return this._httpClient.get(this._api.getAllBoderGates()).pipe(
            tap((response) => {
                return of(response);
            })
        );
    }
    getAllQuantityUnits(): Observable<any> {
        return this._httpClient.get(this._api.getAllQuantityUnits()).pipe(
            tap((response) => {
                return of(response);
            })
        );
    }
    getAllCustomFormalitys(): Observable<any> {
        return this._httpClient.get(this._api.getAllCustomFormalitys()).pipe(
            tap((response) => {
                return of(response);
            })
        );
    }
    getPerrmissionEditRetrieveLicense(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getPermissionEditRetrieveByDocument(idDocument))
            .pipe(tap((response) => of(response)));
    }
    processDocument(postData: any): Observable<any> {
        return this._httpClient
            .post(this._api.processDocument(), postData)
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    processExecute(postData: any): Observable<any> {
        return this._httpClient.post(this._api.processExecute(), postData).pipe(
            tap((response) => {
                return of(response);
            })
        );
    }
    processLicenses(postData: any): Observable<any> {
        return this._httpClient
            .post(this._api.processLicensing(), postData)
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getLicenseByDocument(
        idDocument: string,
        isFullField: boolean = false
    ): Observable<any> {
        return this._httpClient
            .get(this._api.getLicenseByDocument(idDocument, isFullField))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getLicenseEditByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getLicenseNewData(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getChangeInfoLicenseByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getChangeInfoLicense(idDocument))
            .pipe(tap((response) => of(response)));
    }
    getInfoModifyDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getInfoModifyDocument(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getInfoRequestWithDrawDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getInfoRequestWithDrawDocument(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getHistoryByDocument(
        idDocument: string,
        event: PageEvent
    ): Observable<any> {
        return this._httpClient
            .get(this._api.getHistoryByDocument(idDocument, event))
            .pipe(
                tap((response) => {
                    this.lichSus.next(response);
                    return of(response);
                })
            );
    }
    searchAllUserByUserGroup(
        idUserGroup: string,
        searchObj: IUserModel,
        event: PageEvent
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.searchAllUserByUserGroup(idUserGroup, event),
                searchObj
            )
            .pipe(
                tap((response) => {
                    this.users.next(response);
                    return of(response);
                })
            );
    }

    getAllNormalUser(
        isDeleted: Boolean
    ): Observable<any> {
        return this._httpClient
            .get(
                this._api.getAllNormalUser(isDeleted)
            )
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }

    getAllUserDocumentSharedByDocumentId(
        documentId: string
    ): Observable<any> {
        return this._httpClient
            .get(
                this._api.getAllUserDocumentSharedByDocumentId(documentId)
            )
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getStepDocRequestEdit(idRequestEdit: string): Observable<any> {
        return this._httpClient
            .get(this._api.getStepDocRequestEdit(idRequestEdit))
            .pipe(tap((response) => of(response)));
    }
    getAttachmentByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getAttachmentByDocument(idDocument))
            .pipe(tap((response) => of(response)));
    }
    getAttachmentByDocumentChiaSe(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getAttachmentByDocumentChiaSe(idDocument))
            .pipe(tap((response) => of(response)));
    }
    getAttachmentById(idAttachment: string): Observable<any> {
        return this._httpClient
            .get(this._api.getAttachmentFileById(idAttachment))
            .pipe(tap((response) => of(response)));
    }
    getPdfLicense(idLicense: string): Observable<any> {
        return this._httpClient
            .get(this._api.getFilePdfByLicense(idLicense))
            .pipe(tap((response) => of(response)));
    }
    getFileBase64(idLicense: string): Observable<any> {
        return this._httpClient
            .get(this._api.getFileBase64ByLicense(idLicense))
            .pipe(tap((response) => of(response)));
    }
    getSignatureInformationByUser() {
        return this._httpClient
            .get(this._api.getSignatureInformationByCurrentUser())
            .pipe(tap((response) => of(response)));
    }
    getFileBase64EditLicenseByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.getFileBase64EditLicenseByDocument(idDocument))
            .pipe(tap((response) => of(response)));
    }
    getFileBase64ByDocuments(idDocument: any): Observable<any> {
        return this._httpClient
            .post(this._api.getFileBase64ByDocuments(), idDocument)
            .pipe(tap((response) => of(response)));
    }
    searchAllDocumentByAction(
        searchObj: IDocumentModel,
        action: string,
        loaiQuyTrinh: string,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.searchAllDocumentByAction(
                    action,
                    loaiQuyTrinh,
                    event,
                    sort
                ),
                searchObj
            )
            .pipe(
                tap((response: any) => {
                    this.hoSoXuLyHangLoat.next(response);
                    return of(response);
                })
            );
    }
    searchAllListDocumentByAction(
        searchObj: IDocumentModel,
        action: string,
        loaiQuyTrinh: string
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.searchAllListDocumentByAction(action, loaiQuyTrinh),
                searchObj
            )
            .pipe(
                tap((response: any) => {
                    // this.hoSoXuLyHangLoat.next(response);
                    return of(response);
                })
            );
    }

    searchListAllDocumentLicensedAllUser(
        isExportedLicenseToPdfStr: number,
        searchObj: IDocumentModel
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.searchListAllDocumentLicensedAllUser(
                    isExportedLicenseToPdfStr
                ),
                searchObj
            )
            .pipe(
                tap((response: any) => {
                    // this.hoSoXuLyHangLoat.next(response);
                    return of(response);
                })
            );
    }
    shareDataSearchListAllDocumentLicensedAllUser(
        isExportedLicenseToPdfStr: number,
        searchObj: IDocumentModel
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.shareDataSearchListAllDocumentLicensedAllUser(
                    isExportedLicenseToPdfStr
                ),
                searchObj
            )
            .pipe(
                tap((response: any) => {
                    // this.hoSoXuLyHangLoat.next(response);
                    return of(response);
                })
            );
    }
    searchAllDocumentLicensedAllUser(
        isExportedLicenseToPdfStr: number,
        searchObj: IDocumentModel,
        event: PageEvent
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.searchAllDocumentLicensedAllUser(
                    isExportedLicenseToPdfStr,
                    event
                ),
                searchObj
            )
            .pipe(
                tap((response: any) => {
                    this.hoSoXuLyHangLoat.next(response);
                    return of(response);
                })
            );
    }
    shareDataSearchAllDocumentLicensedAllUser(
        isExportedLicenseToPdfStr: number,
        searchObj: IDocumentModel,
        event: PageEvent
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.shareDataSearchAllDocumentLicensedAllUser(
                    isExportedLicenseToPdfStr,
                    event
                ),
                searchObj
            )
            .pipe(
                tap((response: any) => {
                    this.hoSoXuLyHangLoat.next(response);
                    return of(response);
                })
            );
    }
    searchRequestDocumentLicense(
        idDocument: string,
        searchObj: any,
        event: PageEvent
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.searchRequestEditDocumentLicenseByDocument(
                    idDocument,
                    event
                ),
                searchObj
            )
            .pipe(tap((response) => of(response)));
    }
    getRequestEditById(
        idRequest: string,
        requestType: string,
        event: PageEvent
    ): Observable<any> {
        return this._httpClient
            .get(
                this._api.getRequestDocumentById(idRequest, requestType, event)
            )
            .pipe(tap((response) => of(response)));
    }
    getAllStep(idDocument: string, loaiQuyTrinh: string): Observable<any> {
        return this._httpClient
            .get(this._api.getAllStepByDocument(idDocument, loaiQuyTrinh))
            .pipe(tap((response) => of(response)));
    }
    getPdfBase64OfDocuments(documentIds: string[]): Observable<any> {
        return this._httpClient
            .post(this._api.getPdfBase64OfDocuments(), documentIds)
            .pipe(tap((response) => of(response)));
    }
    shareDataGetPdfBase64OfDocuments(documentIds: string[]): Observable<any> {
        return this._httpClient
            .post(this._api.shareDataGetPdfBase64OfDocuments(), documentIds)
            .pipe(tap((response) => of(response)));
    }
    getExportWordBCAOfDocuments(
        // documentNumber: string,
        startDate: string,
        endDate: string,
        userId: string,
        documentIds: string[]
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.getExportWordBCAOfDocuments(
                    // documentNumber,
                    startDate,
                    endDate,
                    userId
                ),
                documentIds
            )
            .pipe(tap((response) => of(response)));
    }
    getExportWordOfDocuments(documentIds: string[]): Observable<any> {
        return this._httpClient
            .post(this._api.getExportWordOfDocuments(), documentIds)
            .pipe(tap((response) => of(response)));
    }
    getExportPdfOfDocuments(documentIds: string[]): Observable<any> {
        return this._httpClient
            .post(this._api.getExportPdfOfDocuments(), documentIds)
            .pipe(tap((response) => of(response)));
    }
    shareDataGetExportWordOfDocuments(documentIds: string[]): Observable<any> {
        return this._httpClient
            .post(this._api.shareDataGetExportWordOfDocuments(), documentIds)
            .pipe(tap((response) => of(response)));
    }
    shareDataGetExportPdfOfDocuments(documentIds: string[]): Observable<any> {
        return this._httpClient
            .post(this._api.shareDataGetExportPdfOfDocuments(), documentIds)
            .pipe(tap((response) => of(response)));
    }
    getBase64FileOfDocumentHistoryAttachment(
        idDocumentHistory: string
    ): Observable<any> {
        return this._httpClient
            .get(
                this._api.getBase64FileOfDocumentHistoryAttachment(
                    idDocumentHistory
                )
            )
            .pipe(tap((response) => of(response)));
    }
    getHoSoTheoDoi(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.getHoSoTheoDoi(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSoTheoDois.next(response);
                    return of(response);
                })
            );
    }
    getHoSoDuocChiaSe(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.getHoSoDuocChiaSe(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSoDuocChiaSes.next(response);
                    return of(response);
                })
            );
    }

    checkRecallDocOrGiveBackByDocument(idDocument: string): Observable<any> {
        return this._httpClient
            .get(this._api.checkRecallDocOrGiveBackByDocument(idDocument))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }

    checkGiveBackByDocuments(idDocuments: string[]): Observable<any> {
        return this._httpClient
            .post(this._api.checkGiveBackByDocuments(), idDocuments)
            .pipe(tap((response) => of(response)));
    }

    listGiveBackByDocuments(
        idDocuments: string[],
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.hasGiveBackRequestByDocuments(
                    event,
                    sort
                ),
                idDocuments
            )
            .pipe(
                tap((response: any) => {
                    this.danhSachPhieuTrinh.next(response);
                    return of(response);
                })
            );
    }

    allGiveBackByDocument(
        idDocument: string,
        event: PageEvent,
        sort: string = 'sendDate,desc'
    ): Observable<any> {
        return this._httpClient
            .get(this._api.allGiveBackByDocument(idDocument, event, sort))
            .pipe(
                tap((response: any) => {
                    this.phieuTrinh.next(response);
                    return of(response);
                })
            );
    }

    searchAllHoSoCoDaCapGiayPhep(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.searchAllHoSoCoDaCapGiayPhep(event, sort),
                searchObj
            )
            .pipe(
                tap((response) => {
                    this.hoSoDaCapPheps.next(response);
                    return of(response);
                })
            );
    }

    getPermissionEditRetrieveLicenses(documentIds: string[]): Observable<any> {
        return this._httpClient
            .post(this._api.getPermissionEditRetrieveLicenses(), documentIds)
            .pipe(tap((response) => of(response)));
    }

    searchAllHoSoDangThuHoiGiayPhep(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.searchAllHoSoDangThuHoiGiayPhep(event, sort),
                searchObj
            )
            .pipe(
                tap((response) => {
                    this.hoSoDangThuHois.next(response);
                    return of(response);
                })
            );
    }

    searchAllHoSoDangDieuChinhGiayPhep(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.searchAllHoSoDangDieuChinhGiayPhep(event, sort),
                searchObj
            )
            .pipe(
                tap((response) => {
                    this.hoSoDangDieuChinhs.next(response);
                    return of(response);
                })
            );
    }
    searchAllHoSoCoDeXuatGiayPhep(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(
                this._api.searchAllHoSoCoDeXuatGiayPhep(event, sort),
                searchObj
            )
            .pipe(
                tap((response) => {
                    this.hoSoCoYeuCauDeXuats.next(response);
                    return of(response);
                })
            );
    }

    searchHoSoChiaSe(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.searchDocumentChiaSe(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSos.next(response);
                    return of(response);
                })
            );
    }

    searchHoSo(
        searchObj: any,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ): Observable<any> {
        return this._httpClient
            .post(this._api.searchDocument(event, sort), searchObj)
            .pipe(
                tap((response) => {
                    this.hoSos.next(response);
                    return of(response);
                })
            );
    }

    countGiveBackByDocument(documentId: string): Observable<any> {
        return this._httpClient
            .get(this._api.countGiveBackByDocument(documentId))
            .pipe(tap((response) => of(response)));
    }

    viewPdfGiveBack(giveBackId: string): Observable<any> {
        return this._httpClient
            .get(this._api.viewPdfGiveBack(giveBackId))
            .pipe(tap((response) => of(response)));
    }

    checkGiveBack(giveBackId: string): Observable<any> {
        return this._httpClient
            .get(this._api.checkGiveBack(giveBackId))
            .pipe(tap((response) => of(response)));
    }

    base64GiveBack(giveBackId: string): Observable<any> {
        return this._httpClient
            .get(this._api.base64GiveBack(giveBackId))
            .pipe(tap((response) => of(response)));
    }

    base64FileService(fileId: string): Observable<any> {
        return this._httpClient
            .get(this._api.base64FileService(fileId))
            .pipe(tap((response) => of(response)));
    }
    base64FileChangeByReqEditDoc(
        fileChangeId: string,
        reqEditDocID: string
    ): Observable<any> {
        return this._httpClient
            .get(
                this._api.base64FileChangeByReqEditDocId(
                    fileChangeId,
                    reqEditDocID
                )
            )
            .pipe(tap((response) => of(response)));
    }
    chiaSebase64FileService(fileId: string): Observable<any> {
        return this._httpClient
            .get(this._api.chiaSebase64FileService(fileId))
            .pipe(tap((response) => of(response)));
    }
    chiaSeLicenseByDocument(documentId: string): Observable<any> {
        return this._httpClient
            .get(this._api.chiaSeLicenseByDocument(documentId))
            .pipe(tap((response) => of(response)));
    }
    getDataFullPrint(_arrId: any): Observable<any> {
        return this._httpClient
            .post(this._api.getDocumentFullData(), _arrId)
            .pipe(
                tap((response: any) => {
                    this._arrData.next(response.data);
                    return of(response);
                })
            );
    }
    getDispatchNumber(idDocument: string) {
        return this._httpClient
            .get(this._api.getDispatchNumberByDocument(idDocument))
            .pipe(
                tap((response: any) => {
                    this.dispatchNumber.next(response.data);
                    return of(response);
                })
            );
    }
    getDispatchNumbers(arrIds: any) {
        return this._httpClient
            .post(this._api.getDispatchNumeberByDocuments(), arrIds)
            .pipe(tap((response) => of(response)));
    }
    getVCGAInfo() {
        return from(kySoBanCoYeu.ky_so_ban_co_yeu().then((res) => res).catch(err => {
            console.log(err);
        }))
    }

    getVGCAInfo1(callBackFunc: any) {
        // kySoBanCoYeu.ky_so_ban_co_yeu(callBackFunc);
        // return new Observable<any>((obser) => {
        //     obser.next("DuowngTora");
        //     obser.complete();
        // })
    }
    getAllTemplateSupportDocByDocTypeCode(
        documentTypeCode: string,
        isActivated: boolean
    ): Observable<any> {
        const encodeDocumentTypeCode = encodeURIComponent(documentTypeCode);
        return this._httpClient
            .get(this._api.getAllTemplateSupportDocByDocTypeCode(encodeDocumentTypeCode, isActivated))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    downloadTemplateFileSupportDocByDoc(id: string): Observable<any> {
        return this._httpClient
            .get(this._api.downloadTemplateFileSupportDocByDoc(id), {
                responseType: 'blob'
            })
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    downloadTemplateFileSupportDocByDocument(id: string, documentId: string): Observable<HttpResponse<Blob>> {
        return this._httpClient.get(this._api.downloadTemplateFileSupportDocByDocument(id, documentId), {
            responseType: 'blob',
            observe: 'response'
        });
    }
    getAllSDocumentByDocumentId(
        documentId: string
    ): Observable<any> {
        return this._httpClient
            .get(this._api.getAllSDocumentByDocumentId(documentId))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }

    getAllDocumentPaymentHistoryByDocumentId(
        documentId: string
    ): Observable<any> {
        return this._httpClient
            .get(this._api.getAllDocumentPaymentHistoryByDocumentId(documentId))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }

    getDocumentPaymentInfoByDocumentId(
        documentId: string
    ): Observable<any> {
        return this._httpClient
            .get(this._api.getDocumentPaymentInfoByDocumentId(documentId))
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    updateSupportDocumentCustom(id: string, tienChat: ISupportDocument): Observable<any> {
        return this._httpClient
            .put(this._api.updateSupportDocumentCustom(id), tienChat)
            .pipe(tap((response) => of(response)));
    }
    createSupportDocumentCustom(tienChat: ISupportDocument): Observable<any> {
        return this._httpClient
            .post(this._api.createSupportDocumentCustom(), tienChat)
            .pipe(tap((response) => of(response)));
    }
    getSupportDocumentCustom(id: string) {
        return this._httpClient
            .get(this._api.getSupportDocumentCustom(id))
            .pipe(
                tap((response: any) => {
                    return of(response);
                })
            );
    }
    createSupportDocumentByTemplate(templateId: string, documentId: string): Observable<any> {
        const url = this._api.createSupportDocumentByTemplate(templateId, documentId);
        return this._httpClient
            .post(url, {})
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getDocumentDetail(documentTypeCode: string, documentId: string): Observable<any> {
        const encodeDocumentTypeCode = encodeURIComponent(documentTypeCode);
        const url = this._api.getDocumentDetail(encodeDocumentTypeCode, documentId);
        return this._httpClient
            .get(url)
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    downloadSupportDocumentCustom(id: string): Observable<HttpResponse<Blob>> {
        return this._httpClient.get(this._api.downloadSupportDocumentCustom(id), {
            responseType: 'blob',
            observe: 'response'
        });
    }
    viewFileService(fileId: string): Observable<any> {
        return this._httpClient
            .get(this._api.viewFileService(fileId))
            .pipe(tap((response) => of(response)));
    }
    downloadFilePayment(id: string, fileName: string): Observable<HttpResponse<Blob>> {
        return this._httpClient.get(this._api.downloadFilePayment(id, fileName), {
            responseType: 'blob',
            observe: 'response'
        });
    }
    getSupportDocumentCustomBase64Data(ids: string[]): Observable<any> {
        const url = this._api.getSupportDocumentCustomBase64Data();
        return this._httpClient
            .post(url, ids)
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getSupportDocumentPdfByDocumentIds(documentIds: string[]): Observable<any> {
        const url = this._api.getSupportDocumentPdfByDocumentIds();
        return this._httpClient
            .post(url, documentIds)
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getAllDocumentType(isDeleted: boolean) {
        const url = this._api.getAllDocumentType(isDeleted);
        return this._httpClient
            .get(url)
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getAllStepStatus(isDeleted: boolean) {
        const url = this._api.getAllStepStatus(isDeleted);
        return this._httpClient
            .get(url)
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
    getPaymentRecepitByNswCode(nswCode: string): Observable<IPaymentReceiptModel> {
        const url = this._api.getPaymentRecepitByNswCode(nswCode);
        return this._httpClient
            .get(url)
            .pipe(
                tap((response) => {
                    return of(response);
                })
            );
    }
}
