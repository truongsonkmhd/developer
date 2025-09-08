import { Injectable } from '@angular/core';
import { ConfigService } from '../config/config.service';
import { HttpClient } from '@angular/common/http';
import { Subject, takeUntil } from 'rxjs';
import { HotToastService } from '@ngneat/hot-toast';
import { TranslocoService } from '@ngneat/transloco';
import { PageEvent } from '@angular/material/paginator';
import { FormGroup } from '@angular/forms';
import { BlurFormatDateService } from 'app/services/blurFormatDate.service';
import { IUserGroupModel } from 'app/models/UserGroup.Model';

@Injectable({
    providedIn: 'root',
})
export class ApiService {
    constructor(
        private _configService: ConfigService,
        private _http: HttpClient,
        private toast: HotToastService,
        private _transloco: TranslocoService,
        private _blurFormatDateService: BlurFormatDateService
    ) { }
    private _unsubscribeAll: Subject<any> = new Subject<any>();
    safe(endpoint: string) {
        let safe = endpoint;
        safe = safe.replaceAll('//', '/');
        if (safe.startsWith('/')) {
            safe = safe.substring(1);
        }
        return safe;
    }
    api(endpoint: string): string {
        return `${this._configService.config.API_URL}/${this.safe(endpoint)}`;
    }

    publicApi(endpoint: string): string {
        return this.api(`/public/${this.safe(endpoint)}`);
    }
    urlApi(endpoint: string): string {
        return this.api(`/api/${this.safe(endpoint)}`);
    }
    authenticate(): string {
        return this.publicApi(`/authenticate`);
    }
    login() {
        // return this.urlApi(
        //     `/OAuth/LoginWithID?returnUrl=http%3A%2F%2Flocalhost%3A4221%2Fhome`
        // );
        return this.urlApi(
            `/OAuth/LoginWithID?returnUrl=http%3A%2F%2F192.168.100.7%3A4221%2Fhome`
        );
        return this.urlApi(
            `/OAuth/LoginWithID?returnUrl=http%3A%2F%2F192.168.100.7%3A8181%2Fdashboards%2Fhome`
        );
    }

    register(): string {
        return this.publicApi(`/register`);
    }
    testapi() {
        return this.publicApi(`/test`);
    }
    getUserInfo() {
        return this.urlApi(`/User/getCurrent`);
    }
    getEntity(url: string, callBack?, errFunction?) {
        this._http
            .get(url)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe(
                (res) => {
                    if (callBack) {
                        callBack(res);
                    }
                },
                (error) => {
                    if (errFunction) {
                        errFunction();
                    }
                    if (error.message) {
                        return this.toast.error(error.message);
                    } else {
                        return this.toast.error(error);
                    }
                }
            );
    }
    postEntity(url: string, paramRequest?, callBack?, errFunction?) {
        this._http
            .post(url, paramRequest)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe(
                (res) => {
                    if (callBack) {
                        callBack(res);
                    }
                },
                (error) => {
                    if (errFunction) {
                        errFunction();
                    }
                    if (error.status == 400) {
                        return this.toast.error(
                            this._transloco.translate('bodyParamValid')
                        );
                    } else if (error.status == 511) {
                        return this.toast.error(
                            this._transloco.translate('hetHanDangKY')
                        );
                    } else if (error.status == 508) {
                        return this.toast.error(
                            this._transloco.translate('trungDonDangKy')
                        );
                    } else if (error.message) {
                        return this.toast.error(error.message);
                    } else {
                        return this.toast.error(error);
                    }
                }
            );
    }
    putEntity(url: string, paramRequest?, callBack?) {
        this._http
            .put(url, paramRequest)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe(
                (res) => {
                    if (callBack) {
                        callBack(res);
                    }
                },
                (error) => {
                    if (error.status == 400) {
                        return this.toast.error(
                            this._transloco.translate('bodyParamValid')
                        );
                    } else if (error.status == 511) {
                        return this.toast.error(
                            this._transloco.translate('hetHanDangKY')
                        );
                    } else if (error.message) {
                        return this.toast.error(error.message);
                    } else {
                        return this.toast.error(error);
                    }
                }
            );
    }
    deleteEntity(url: string, callBack?) {
        this._http
            .delete(url)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe(
                (res) => {
                    if (callBack) {
                        callBack(res);
                    }
                },
                (error) => {
                    if (error.message) {
                        return this.toast.error(error.message);
                    } else {
                        return this.toast.error(error);
                    }
                }
            );
    }
    getValue(form: FormGroup, valueArr: any[]) {
        let newObj = {};
        valueArr.forEach((value) => {
            if (value?.type == 'number') {
                newObj[value?.name] = form.get(value?.name)?.value ?? '';
            } else if (value?.type == 'string') {
                newObj[value?.name] =
                    form.get(value?.name)?.value?.trim() ?? null;
            } else if (value?.type == 'boolean') {
                newObj[value?.name] =
                    form.get(value?.name)?.value == true ? true : false;
            } else if (value?.type == 'date') {
                newObj[value?.name] =
                    this._blurFormatDateService.formatDateStart(
                        form.get(value?.name)?.value
                    );
            } else if (value?.type == 'dateEnd') {
                newObj[value?.name] = this._blurFormatDateService.formatDateEnd(
                    form.get(value?.name)?.value
                );
            } else {
                newObj[value?.name] = form.get(value?.name)?.value;
            }
        });
        return newObj;
    }
    login_authenticate() {
        return this.urlApi(`authenticate`);
    }
    login_signWithToken() {
        return this.urlApi(`authenticate/sign-in-with-token`);
    }
    login_refreshToken() {
        return this.urlApi(`authenticate/refresh-token`);
    }
    admin_GetProcesses() {
        return this.urlApi(`admin-process/processes/all`);
    }
    admin_SearchProcesses(
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ) {
        return this.urlApi(
            `admin-process/processes/search?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    admin_SearchAllProcesses(
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ) {
        return this.urlApi(
            `admin-process/processes/search-all?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    admin_GetProcessesById(idQuyTrinh: string) {
        return this.urlApi(`admin-process/processes/${idQuyTrinh}`);
    }
    admin_UpdateProcesses(idQuyTrinh: string) {
        return this.urlApi(`admin-process/processes/${idQuyTrinh}`);
    }
    admin_DeleteProcesses(idQuyTrinh: string) {
        return this.urlApi(`admin-process/processes/${idQuyTrinh}`);
    }
    admin_CreateProcesses() {
        return this.urlApi(`admin-process/processes`);
    }
    ap_RestoreProcess(idQuyTrinh: string) {
        return this.urlApi(`admin-process/processes/restore/${idQuyTrinh}`);
    }
    admin_GetStepInProcessByProcessId(idQuyTrinh: string) {
        return this.urlApi(
            `admin-process/step-in-processes/all/by-process/${idQuyTrinh}`
        );
    }
    admin_GetUsers() {
        return this.urlApi(`admin-process/users`);
    }
    searchAllDocumentByAction(
        action: string,
        loaiQuyTrinh: string,
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search-all/can-execute-action?action=${action}&loaiQuyTrinh=${loaiQuyTrinh}&page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllListDocumentByAction(action: string, loaiQuyTrinh: string) {
        return this.urlApi(
            `documents/search-all-list/can-execute-action?action=${action}&loaiQuyTrinh=${loaiQuyTrinh}`
        );
    }
    searchListAllDocumentLicensedAllUser(isExportedLicenseToPdfStr: number) {
        return this.urlApi(
            `documents/search-list/licensed-by-all-user?isExportedLicenseToPdfStr=${isExportedLicenseToPdfStr}`
        );
    }
    shareDataSearchListAllDocumentLicensedAllUser(
        isExportedLicenseToPdfStr: number
    ) {
        return this.urlApi(
            `share-data/documents/search-list/licensed-by-all-user?isExportedLicenseToPdfStr=${isExportedLicenseToPdfStr}`
        );
    }
    searchAllDocumentLicensedAllUser(
        isExportedLicenseToPdfStr: number,
        event: PageEvent,
        sort: string = 'issuedDate,desc'
    ) {
        return this.urlApi(
            `documents/search/licensed-by-all-user?isExportedLicenseToPdfStr=${isExportedLicenseToPdfStr}&page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    shareDataSearchAllDocumentLicensedAllUser(
        isExportedLicenseToPdfStr: number,
        event: PageEvent,
        sort: string = 'issuedDate,desc'
    ) {
        return this.urlApi(
            `share-data/documents/search/licensed-by-all-user?isExportedLicenseToPdfStr=${isExportedLicenseToPdfStr}&page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    getHoSoCanXuLy(event: PageEvent, sort: string = '') {
        return this.urlApi(
            `documents/search/need-to-process?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllHoSoCanXuLy(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search-all/need-to-process?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    getHoSoCoTheCapGiayPhep(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search/can-be-licensing?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    getHoSoCoTheDieuChinhGiayPhep(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search/can-be-edit-license?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    getHoSoCoDaCapGiayPhep(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search/licensed?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllHoSoCoDaCapGiayPhep(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search-all/licensed?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    getPermissionEditRetrieveLicenses() {
        return this.urlApi(`documents/permission-edit-retrieve-license/by-documents`);
    }
    getHoSoDangThuHoiGiayPhep(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search/need-to-process-retrieve-license?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllHoSoDangThuHoiGiayPhep(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search-all/need-to-process-retrieve-license?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    getHoSoDangDieuChinhGiayPhep(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search/need-to-process-edit-license?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllHoSoDangDieuChinhGiayPhep(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search-all/need-to-process-edit-license?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    getHoSoCoDeXuatGiayPhep(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search/sent-request-document-license?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllHoSoCoDeXuatGiayPhep(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search-all/sent-request-document-license?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchHoSoTheoDoi(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search/processed?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllHoSoTheoDoi(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search-all/processed?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchHoSoDuocChiaSe(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search/shared?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllHoSoDuocChiaSe(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/search-all/shared?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    getHoSoById(idDocument: string) {
        return this.urlApi(`documents/${idDocument}`);
    }
    getHoSoChiaSeById(idDocument: string) {
        return this.urlApi(`share-data/documents/${idDocument}`);
    }
    getCurrentStepByDocument(idDocument: string, loaiQuyTrinh?: string) {
        return this.urlApi(
            `step-docs/current-step-doc/by-document/${idDocument}${loaiQuyTrinh != '' ? '?loaiQuyTrinh=' + loaiQuyTrinh : ''
            }`
        );
    }
    getNextStepByDocument(idDocument: string, loaiQuyTrinh?: string, isDocPass?: boolean) {
        let url = this.urlApi(
            `step-docs/next-step-doc/by-document/${idDocument}${loaiQuyTrinh ? '?loaiQuyTrinh=' + loaiQuyTrinh : ''
            }`
        );
        if (isDocPass != null && isDocPass != undefined)
            url = `${url}${loaiQuyTrinh ? "&" : "?"}isDocPass=${isDocPass}`
        return url;
    }
    getAllStepByDocument(idDocument: string, loaiQuyTrinh: string) {
        if (loaiQuyTrinh == '') {
            return this.urlApi(`step-docs/all/by-document/${idDocument}`);
        }
        return this.urlApi(
            `step-docs/all/by-document/${idDocument}?loaiQuyTrinh=${loaiQuyTrinh}`
        );
    }
    processDocument() {
        return this.urlApi(`documents/process`);
    }
    processExecute() {
        return this.urlApi(`documents/process-execute`);
    }
    getDrugPrecursorByDocument(idDocument: string) {
        return this.urlApi(
            `document-drug-precursors/all/by-document/${idDocument}`
        );
    }
    getShareDataDrugPrecursorByDocument(idDocument: string) {
        return this.urlApi(
            `share-data/document-drug-precursors/all/by-document/${idDocument}`
        );
    }
    getBorderGateByDocument(idDocument: string) {
        return this.urlApi(
            `document-border-gates/all/by-document/${idDocument}`
        );
    }
    getShareDataBorderGateByDocument(idDocument: string) {
        return this.urlApi(
            `share-data/document-border-gates/all/by-document/${idDocument}`
        );
    }
    getFormalityByDocument(idDocument: string) {
        return this.urlApi(
            `document-custom-formalities/all/by-document/${idDocument}`
        );
    }
    getShareDataFormalityByDocument(idDocument: string) {
        return this.urlApi(
            `share-data/document-custom-formalities/all/by-document/${idDocument}`
        );
    }
    getVehicleByDocument(idDocument: string) {
        return this.urlApi(`document-vehicles/all/by-document/${idDocument}`);
    }
    getShareDataVehicleByDocument(idDocument: string) {
        return this.urlApi(
            `share-data/document-vehicles/all/by-document/${idDocument}`
        );
    }
    getAllVehicles() {
        return this.urlApi(`vehicles/all`);
    }
    getAllBoderGates() {
        return this.urlApi(`border-gates/all`);
    }
    getAllQuantityUnits() {
        return this.urlApi(`quantity-units/all`);
    }
    getAllCustomFormalitys() {
        return this.urlApi(`custom-formalities/all`);
    }
    processLicensing() {
        return this.urlApi(`licenses`);
    }
    admin_GetDocumentType() {
        return this.urlApi(`admin-process/document-types/all`);
    }
    admin_GetDocumentTypeById(idDocumentType: string) {
        return this.urlApi(`admin-process/document-types/${idDocumentType}`);
    }
    admin_UpdateDocumentType(idDocumentType: string) {
        return this.urlApi(`admin-process/document-types/${idDocumentType}`);
    }
    admin_CreateDocumentType() {
        return this.urlApi(`admin-process/document-types`);
    }
    getLicenseByDocument(idDocument: string, isFullField: boolean = false) {
        return this.urlApi(
            `licenses/by-document/${idDocument}?isFullField=${isFullField}`
        );
    }
    testWait(number: number = 3) {
        return this.urlApi(`health-checks/test-wait?waitTime=${number}`);
    }
    getInfoModifyDocument(idDocument: string) {
        return this.urlApi(
            `request-edit-docs/latest/by-document/${idDocument}`
        );
    }
    getInfoRequestWithDrawDocument(idDocument: string) {
        return this.urlApi(
            `request-withdraw-docs/latest/by-document/${idDocument}`
        );
    }
    getHistoryByDocument(
        idDocument: string,
        event: PageEvent,
        sort: string = 'processingTime,desc'
    ) {
        return this.urlApi(
            `document-histories/all/by-document/${idDocument}?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    as_getUserGroups(event: PageEvent, sort: string = 'modifiedDate,desc') {
        return this.urlApi(
            `admin-system/user-groups/search?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    as_getUserGroupById(idUserGroup: string) {
        return this.urlApi(`admin-system/user-groups/${idUserGroup}`);
    }
    as_createUserGroup() {
        return this.urlApi(`admin-system/user-groups`);
    }
    as_updateUserGroup(idUserGroup: string) {
        return this.urlApi(`admin-system/user-groups/${idUserGroup}`);
    }
    as_deleteUserGroup(idUserGroup: string) {
        return this.urlApi(`admin-system/user-groups/${idUserGroup}`);
    }

    as_searchAllRanks(event: PageEvent, sort: string = 'modifiedDate,desc') {
        return this.urlApi(
            `admin-system/ranks/search-all?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    as_getRankById(idRank: string) {
        return this.urlApi(`admin-system/ranks/${idRank}`);
    }
    as_createRank() {
        return this.urlApi(`admin-system/ranks`);
    }
    as_updateRank(idRank: string) {
        return this.urlApi(`admin-system/ranks/${idRank}`);
    }
    as_deleteRank(idRank: string) {
        return this.urlApi(`admin-system/ranks/${idRank}`);
    }
    as_searchUsers(event: PageEvent, sort: string = 'fullName,desc') {
        return this.urlApi(
            `admin-system/users/search-all/normal-user?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    ds_searchUsers(event: PageEvent, sort: string = 'fullName,desc') {
        return this.urlApi(
            `users/search-all/normal-user?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    allUserByRoleNormalUser() {
        return this.urlApi(`admin-system/users/all/by-role-normal-user`);
    }
    as_searchAllUsers(event: PageEvent, sort: string = 'modifiedDate,desc') {
        return this.urlApi(
            `admin-system/users/search-all?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    as_getUserById(idUser: string) {
        return this.urlApi(`admin-system/users/${idUser}`);
    }
    as_createUser() {
        return this.urlApi(`admin-system/users/registry`);
    }
    as_syncUserFromAD() {
        return this.urlApi(`admin-system/users/sync-from-ad`);
    }
    as_saveSignatureInfo() {
        return this.urlApi(`admin-system/signature-informations`);
    }
    as_updateSignatureInfo(idSignature: string) {
        return this.urlApi(
            `admin-system/signature-informations/${idSignature}`
        );
    }
    as_updateUser(idUser: string) {
        return this.urlApi(`admin-system/users/${idUser}`);
    }
    as_deleteUser(idUser: string) {
        return this.urlApi(`admin-system/users/${idUser}`);
    }
    as_getSignatureInfoByUser(idUser: string) {
        return this.urlApi(
            `admin-system/signature-informations/by-user/${idUser}`
        );
    }
    as_getRoles() {
        return this.urlApi(`admin-system/roles/all`);
    }
    as_getRanks() {
        return this.urlApi(`admin-system/ranks/all`);
    }
    as_searchAllUserGroups(event: PageEvent, sort: string = 'name,desc') {
        return this.urlApi(
            `admin-system/user-groups/search-all?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    ap_searchAllUserGroups(event: PageEvent, sort: string = 'name,desc') {
        return this.urlApi(
            `admin-process/user-groups/search-all?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    ap_searchAllUserByUserGroup(
        idUserGroup: string,
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ) {
        return this.urlApi(
            `admin-process/users/search-all/by-user-group/${idUserGroup}?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllUserByUserGroup(idUserGroup: string, event: PageEvent) {
        return this.urlApi(
            `users/search-all/by-user-group/${idUserGroup}?page=${event.pageIndex}&size=${event.pageSize}`
        );
    }
    getAllNormalUser(isDeleted) {
        let url = this.urlApi(
            `users/all/normal-user`
        );
        if (isDeleted != null && isDeleted != undefined) {
            url += "?isDeleted=" + isDeleted
        }
        return url;
    }
    getStepDocRequestEdit(idRequestEdit: string) {
        return this.urlApi(
            `step-docs/all/can-be-assign/by-request-edit-doc/${idRequestEdit}`
        );
    }
    getAttachmentByDocument(idDocument: string) {
        return this.urlApi(
            `document-attachments/all/by-document/${idDocument}`
        );
    }
    getAttachmentByDocumentChiaSe(idDocument: string) {
        return this.urlApi(
            `share-data/document-attachments/all/by-document/${idDocument}`
        );
    }
    getAttachmentFileById(idAttachment: string) {
        return this.urlApi(`document-attachments/${idAttachment}`);
    }
    getPermissionEditRetrieveByDocument(idDocument: string) {
        return this.urlApi(
            `documents/permission-edit-retrieve-license/by-document/${idDocument}`
        );
    }
    getLicenseNewData(idDocument: string) {
        return this.urlApi(`licenses/new-data-by-document/${idDocument}`);
    }
    getChangeInfoLicense(idDocument: string) {
        return this.urlApi(`licenses/change-info-by-document/${idDocument}`);
    }
    searchDocument(event: PageEvent, sort: string = 'modifiedDate,desc') {
        return this.urlApi(
            `documents/search?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllDocument(event: PageEvent, sort: string = 'modifiedDate,desc') {
        return this.urlApi(
            `documents/search-all?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllDocumentChiaSe(
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ) {
        return this.urlApi(
            `share-data/documents/search-all/document-licensed?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchDocumentChiaSe(event: PageEvent, sort: string = 'modifiedDate,desc') {
        return this.urlApi(
            `share-data/documents/search/document-licensed?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    searchAllRequestDocument(
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ) {
        return this.urlApi(
            `request-document-license/all-requests?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    getFilePdfByLicense(idLicense: string, isView: boolean = true) {
        return this.urlApi(
            `licenses/pdf-file/by-license/${idLicense}?isView=${isView}`
        );
    }
    getFileBase64ByLicense(idLicense: string) {
        return this.urlApi(`licenses/pdf-base64/by-license/${idLicense}`);
    }
    getSignatureInformationByCurrentUser() {
        return this.urlApi(`signature-informations/by-current-user`);
    }
    getFileBase64EditLicenseByDocument(idDocument: string) {
        return this.urlApi(
            `licenses/pdf-base64/by-edit-document/${idDocument}`
        );
    }
    getFileBase64ByDocuments() {
        return this.urlApi(`licenses/pdf-base64/by-documents`);
    }
    searchRequestEditDocumentLicenseByDocument(
        idDocument: string,
        event: PageEvent
    ) {
        return this.urlApi(
            `request-document-license/all-requests-by-document/${idDocument}?page=${event.pageIndex}&size=${event.pageSize}`
        );
    }
    getRequestDocumentById(
        idRequest: string,
        requestType: string,
        event: PageEvent
    ) {
        return this.urlApi(
            `request-document-license/all-history/${idRequest}?requestType=${requestType}&page=${event.pageIndex}&size=${event.pageSize}`
        );
    }
    countAll() {
        return this.urlApi(`documents/count/all`);
    }
    countHoSoCanXuLy() {
        return this.urlApi(`documents/count/need-to-process`);
    }
    countHoSoDaCapPhep() {
        return this.urlApi(`documents/count/licensed`);
    }
    countHoSoXuLyDieuChinh() {
        return this.urlApi(`documents/count/need-to-process-edit-license`);
    }
    countHoSoXuLyThuHoi() {
        return this.urlApi(`documents/count/need-to-process-retrieve-license`);
    }
    countHoSoTheoDoi() {
        return this.urlApi(`documents/count/following`);
    }
    getPdfBase64OfDocuments() {
        return this.urlApi(`licenses/exprot-pdf-base64/by-documents`);
    }
    shareDataGetPdfBase64OfDocuments() {
        return this.urlApi(
            `share-data/licenses/exprot-pdf-base64/by-documents`
        );
    }
    getExportWordBCAOfDocuments(
        // documentNumber: string,
        startDate: string,
        endDate: string,
        userId: string
    ) {
        return this.urlApi(
            `licenses/export-word-bca/by-documents?startDate=${startDate}&endDate=${endDate}&userId=${userId}`
        );
    }
    getExportWordOfDocuments() {
        return this.urlApi(`licenses/export-word/by-documents`);
    }
    getExportPdfOfDocuments() {
        return this.urlApi(`licenses/export-pdf/by-documents`);
    }
    shareDataGetExportWordOfDocuments() {
        return this.urlApi(`share-data/licenses/export-word/by-documents`);
    }
    shareDataGetExportPdfOfDocuments() {
        return this.urlApi(`share-data/licenses/export-pdf/by-documents`);
    }
    ap_searchStepStatus(event: PageEvent, sort: string = 'modifiedDate,desc') {
        return this.urlApi(
            `admin-process/step-statuses/search?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    ap_searchAllStepStatus(
        event: PageEvent,
        sort: string = 'modifiedDate,desc'
    ) {
        return this.urlApi(
            `admin-process/step-statuses/search-all?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    ap_getStepStatus(isDeleted: boolean = false) {
        return this.urlApi(
            `admin-process/step-statuses/all?isDeleted=${isDeleted}`
        );
    }
    ap_createStepStatus() {
        return this.urlApi(`admin-process/step-statuses`);
    }
    ap_updateStepStatus(idStepStatus: string) {
        return this.urlApi(`admin-process/step-statuses/${idStepStatus}`);
    }
    ap_deleteStepStatus(idStepStatus: string) {
        return this.urlApi(`admin-process/step-statuses/${idStepStatus}`);
    }
    ap_getStepStatusById(idStepStatus: string) {
        return this.urlApi(`admin-process/step-statuses/${idStepStatus}`);
    }
    ap_restoreStepStatus(idStepStatus: string) {
        return this.urlApi(
            `admin-process/step-statuses/restore/${idStepStatus}`
        );
    }
    getBase64FileOfDocumentHistoryAttachment(documentHistoryId: string) {
        return this.urlApi(
            `document-histories/base64-data/${documentHistoryId}`
        );
    }
    getHoSoTheoDoi(event: PageEvent, sort: string = 'lastModifiedTime,desc') {
        return this.urlApi(
            `documents/search/processed?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }

    getHoSoDuocChiaSe(event: PageEvent, sort: string = 'lastModifiedTime,desc') {
        return this.urlApi(
            `documents/search/shared?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }

    checkRecallDocOrGiveBackByDocument(idDocument: string) {
        return this.urlApi(
            `documents/recall-or-give-back/by-document/${idDocument}`
        );
    }
    searchCompanyInfo(event: PageEvent, sort: string = 'companyName,asc') {
        return this.urlApi(
            `statistic/company-infos/search?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    getCompanyInfoById(idCompany: string) {
        return this.urlApi(
            `statistic/company-infos/detail-statistic/${idCompany}`
        );
    }
    searchoriginCountry(sort: string = '') {
        return this.urlApi(`origin-countries/search?sort=${sort}`);
    }
    getAllCountries() {
        return this.urlApi(`public/origin-countries/all`);
    }
    searchProvince(sort: string = '') {
        return this.urlApi(`public/addresses/province/search?sort=${sort}`);
    }
    searchDistrictByProvince(idProvince: string) {
        return this.urlApi(
            `public/addresses/district/search?provinceId=${idProvince}`
        );
    }
    searchWardByDistrict(idDistrict: string) {
        return this.urlApi(
            `public/addresses/ward/search?districtId=${idDistrict}`
        );
    }

    checkGiveBackByDocuments() {
        return this.urlApi(
            `documents/has-give-back-request/by-documents`
        );
    }

    hasGiveBackRequestByDocuments(
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `documents/has-give-back-request/by-documents?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }

    allGiveBackByDocument(
        idDocument: string,
        event: PageEvent,
        sort: string = 'lastModifiedTime,desc'
    ) {
        return this.urlApi(
            `give-back-request?documentId=${idDocument}&page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }

    viewPdfGiveBack(giveBackId: string) {
        return this.urlApi(
            `give-back-request/exprot-pdf-base64?giveBackId=${giveBackId}`
        );
    }

    checkGiveBack(documentId: string) {
        return this.urlApi(`give-back-request/check?documentId=${documentId}`);
    }

    base64GiveBack(giveBackId: string) {
        return this.urlApi(`give-back-request/base64?giveBackId=${giveBackId}`);
    }

    countGiveBackByDocument(documentId: string) {
        return this.urlApi(`give-back-request/count?documentId=${documentId}`);
    }

    base64FileService(fileId: string) {
        return this.urlApi(`file-service/base64-data/${fileId}`);
    }
    base64FileChangeByReqEditDocId(fileChangeId: string, reqEditDocId: string) {
        return this.urlApi(
            `/request-edit-docs/file-change/${fileChangeId}/by-request-edit-doc/${reqEditDocId}`
        );
    }
    chiaSebase64FileService(fileId: string) {
        return this.urlApi(`share-data/file-service/base64-data/${fileId}`);
    }
    chiaSeLicenseByDocument(documentId: string) {
        return this.urlApi(`share-data/licenses/by-document/${documentId}`);
    }
    allTienChat() {
        return this.urlApi(`statistic/drug-precursors/all`);
    }
    searchTienChat(event: PageEvent) {
        return this.urlApi(
            `statistic/drug-precursor-infos/search?page=${event.pageIndex}&size=${event.pageSize}`
        );
    }
    getDetailTienChatById(id: string) {
        return this.urlApi(
            `statistic/drug-precursor-infos/detail-statistic/${id}`
        );
    }
    getDocumentFullData() {
        return this.urlApi(`documents/by-ids/full-data`);
    }
    searchTerms(event: PageEvent) {
        return this.urlApi(
            `admin-process/terms/search?page=${event.pageIndex}&size=${event.pageSize}`
        );
    }
    searchAllTerms(event: PageEvent, sort: string = 'syncNSWTime,desc') {
        return this.urlApi(
            `admin-process/terms/search-all?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    syncTermToNSW(idTerm: string) {
        return this.urlApi(`admin-process/terms/${idTerm}/sync-to-nsw`);
    }
    getTermById(id: string) {
        return this.urlApi(`admin-process/terms/${id}`);
    }
    createTerm() {
        return this.urlApi(`admin-process/terms`);
    }
    updateTermById(id: string) {
        return this.urlApi(`admin-process/terms/${id}`);
    }
    deleteTermById(id: string) {
        return this.urlApi(`admin-process/terms/${id}`);
    }
    searchAllTienChat(event: PageEvent, sort: string = 'modifiedDate,desc') {
        return this.urlApi(
            `admin-process/drug-precursors/search-all?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    syncTienChatToNSW() {
        return this.urlApi(`admin-process/drug-precursors/sync-to-nsw`);
    }
    getTienChatById(id: string) {
        return this.urlApi(`admin-process/drug-precursors/${id}`);
    }
    createTienChat() {
        return this.urlApi(`admin-process/drug-precursors`);
    }
    updateTienChatById(id: string) {
        return this.urlApi(`admin-process/drug-precursors/${id}`);
    }
    deleteTienChatById(id: string) {
        return this.urlApi(`admin-process/drug-precursors/${id}`);
    }
    restoreTienChat(id: string) {
        return this.urlApi(`admin-process/drug-precursors/restore/${id}`);
    }
    getInfoUserById(idUser: string) {
        return this.urlApi(`private-info/users/info/${idUser}`);
    }
    updateUserInfo(idUser: string) {
        return this.urlApi(`private-info/users/update-info/${idUser}`);
    }
    getDispatchNumberByDocument(idDocument: string) {
        return this.urlApi(
            `documents/dispatch-number/by-document/${idDocument}`
        );
    }
    getDispatchNumeberByDocuments() {
        return this.urlApi(`documents/dispatch-number/by-documents`);
    }
    exportExcel() {
        return this.urlApi(`statistic/drug-precursor-infos/export-file/base64-data`);
    }
    searchAllDocumentTypes(event: PageEvent, sort: string = 'modifiedDate,desc') {
        return this.urlApi(
            `admin-process/document-types/search-all?page=${event.pageIndex}&size=${event.pageSize}&sort=${sort}`
        );
    }
    deleteDocumentTypeById(id: string) {
        return this.urlApi(`admin-process/document-types/${id}`);
    }
    restoreDocumentType(id: string) {
        return this.urlApi(`admin-process/document-types/restore/${id}`);
    }
    getAllTemplateSupportDocByDocTypeCode(
        documentTypeCode: string,
        isActivated: boolean
    ) {
        return this.urlApi(
            `template-support-documents/all/by-document-type-code/${documentTypeCode}?isActivated=${isActivated}`
        );
    }
    downloadTemplateFileSupportDocByDoc(
        id: string,
    ) {
        return this.urlApi(
            `template-support-documents/download-template-file/${id}`
        );
    }
    downloadTemplateFileSupportDocByDocument(
        id: string,
        documentId: string
    ) {
        return this.urlApi(
            `template-support-documents/download-support-document/by-template/${id}?documentId=${documentId}`
        );
    }
    getAllSDocumentByDocumentId(
        documentId: string
    ) {
        return this.urlApi(
            `support-documents/all/by-document/${documentId}`
        );
    }
    getAllDocumentPaymentHistoryByDocumentId(
        documentId: string
    ) {
        return this.urlApi(
            `document-payment-histories/all/by-document/${documentId}`
        );
    }
    getDocumentPaymentInfoByDocumentId(
        documentId: string
    ) {
        return this.urlApi(
            `document-payment-infos/one/by-document/${documentId}`
        );
    }
    createSupportDocumentCustom() {
        return this.urlApi(`support-documents`);
    }
    updateSupportDocumentCustom(id: string) {
        return this.urlApi(`support-documents/${id}`);
    }
    getSupportDocumentCustom(id: string) {
        return this.urlApi(`support-documents/${id}`);
    }
    createSupportDocumentByTemplate(templateId: string, documentId: string) {
        return this.urlApi(`template-support-documents/create-support-document/by-template/${templateId}?documentId=${documentId}`);
    }
    getDocumentDetail(documentTypeCode: string, documentId: string) {
        return this.urlApi(`documents/detail/${documentTypeCode}/${documentId}`);
    }
    downloadSupportDocumentCustom(
        id: string,
    ) {
        return this.urlApi(
            `support-documents/download/${id}`
        );
    }
    viewFileService(fileId: string) {
        return this.urlApi(`file-service/base64-data/${fileId}`);
    }
    downloadFilePayment(
        id: string,
        fileName: string
    ) {
        return this.urlApi(
            `file-service/download/${id}?fileName=${fileName}`
        );
    }
    getSupportDocumentCustomBase64Data() {
        return this.urlApi(
            `support-documents/pdf/base64-data/by-ids`
        );
    }
    getSupportDocumentPdfByDocumentIds() {
        return this.urlApi(
            `support-documents/pdf/base64-data/by-documentIds`
        );
    }
    getAllDocumentType(isDeleted: boolean) {
        return this.urlApi(
            `document-types/all?isDeleted=${isDeleted}`
        );
    }
    getAllStepStatus(isDeleted: boolean) {
        return this.urlApi(
            `step-statuses/all`
        );
    }

    getSupportDocumentEditorConfig(supportDocumentId: string) {

        return this.urlApi(
            `support-documents/editor-config/${supportDocumentId}?baseUrl=${this._configService.config.API_URL}`)
    }

    getAllUserDocumentSharedByDocumentId(documentId: string) {
        return this.urlApi(
            `user-document-shareds/all/by-document/${documentId}`
        );
    }

    getPaymentRecepitByNswCode(nswCode: string) {
        return this.urlApi(
            `payment-receipt/${nswCode}`
        );
    }

}


