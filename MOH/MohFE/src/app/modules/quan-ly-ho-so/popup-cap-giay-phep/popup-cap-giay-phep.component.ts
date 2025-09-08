import { CommonModule, DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, Inject } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { QuanLyHoSoService } from '../quan-ly-ho-so.service';
import {
    MAT_DIALOG_DATA,
    MatDialog,
    MatDialogModule,
    MatDialogRef,
} from '@angular/material/dialog';
import { ShareModule } from 'app/core/share.module';
import { HinhThucValue, IDocumentModel } from 'app/models/Document.Model';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { ILicenseModel } from 'app/models/Licenses.Model';
import { FormControl } from '@angular/forms';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { BlurFormatDateService } from 'app/services/blurFormatDate.service';
import { ActionCode } from 'app/models/RoleStepInProcess.Model';
import { GiayPhepNhapKhauComponent } from './giay-phep-nhap-khau/giay-phep-nhap-khau.component';
import { GiayPhepXuatKhauComponent } from './giay-phep-xuat-khau/giay-phep-xuat-khau.component';
import { CapGiayPhepComponent } from './cap-giay-phep/cap-giay-phep.component';
import { IDrugPrecursorModel } from 'app/models/DrugPrecursor.Model';
import { PopupDongYXuLyComponent } from '../ho-so-can-xu-ly/xu-ly-ho-so/popup-dong-y-xu-ly/popup-dong-y-xu-ly.component';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { NgxExtendedPdfViewerModule } from 'ngx-extended-pdf-viewer';
import { HttpClient } from '@angular/common/http';
import { forkJoin, throwError } from 'rxjs';
import { UserService } from 'app/core/user/user.service';
import { IStepDocModel } from 'app/models/StepDoc.Model';
import { LoaiQuyTrinh } from 'app/models/Processes.Model';
import { PhuLucCapGiayPhepComponent } from './cap-giay-phep/phu-luc-cap-giay-phep/phu-luc-cap-giay-phep.component';
@Component({
    selector: 'app-popup-cap-giay-phep',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatDatepickerModule,
        MatNativeDateModule,
        MatDialogModule,
        GiayPhepNhapKhauComponent,
        GiayPhepXuatKhauComponent,
        CapGiayPhepComponent,
        PhuLucCapGiayPhepComponent,
        MatProgressSpinnerModule,
        NgxExtendedPdfViewerModule,
    ],
    providers: [DatePipe],
    templateUrl: './popup-cap-giay-phep.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopupCapGiayPhepComponent extends BaseComponent {
    arrChangeFormat: any[] = [];
    actionKey: string = '';
    actionCode = ActionCode;
    borderGates: any[] = [];
    vehicles: any[] = [];
    customFormalitys: any[] = [];
    selectVehicles: any[] = [];
    selectDrugPrecursors: any[] = [];
    selectBorderGates: any[] = [];
    selectCustomFormalitysList: any[] = [];
    _changeInfoLicense: any[] = [];
    document: IDocumentModel;
    drugPrecursors: any[] = [];
    editDrugPrecursors: IDrugPrecursorModel[] = [];
    fileBase64: any;
    hightLightKey: any = {};
    isView: boolean = false;
    isEdit: boolean = false;
    isRetrive: boolean = false;
    isLoading: boolean = false;
    isEditLicense: boolean = false;
    isViewButtonXemGiayPhepGoc: boolean = false;
    hinhThuc = HinhThucValue;
    license: ILicenseModel | null;
    licenseDefault: ILicenseModel | undefined;
    licenseEdit: ILicenseModel | undefined;
    nextUserId: string = '';
    ngayHetHanCtrl = new FormControl(null);
    soKyHieuCtrl = new FormControl();
    signatureInformation: any;
    token: string = '';
    urlLicense: string = '';
    nextStepDoc: IStepDocModel;
    loaiQuyTrinh = LoaiQuyTrinh;
    oldValueString: string = '';
    newValueString: string = '';
    oldValueStringVehicle: string = '';
    newValueStringVehicle: string = '';
    oldValueStringDocumentCustomFormality: string = '';
    newValueStringDocumentCustomFormality: string = '';
    vehiclesStr: string = '';

    isViewBorberGate: boolean = false;
    isViewVehicle: boolean = false;
    isViewCustomFormality: boolean = false;
    showTableChangeInfo: boolean = false;

    ngayHetHan: any;
    soKyHieu: any;
    companyName: any;
    address: any;
    companyPhoneNumber: any;
    companyFax: any;
    certBussinessRegistryNumber: any;
    certBussinessRegistryIssuedBy: any;
    certBussinessRegistryIssuedDate: any;
    contractNumber: any;
    contractSignedDate: any;
    purpose: any;
    transportationInfo: any;
    imExportStartDate: any;
    imExportEndDate: any;
    imExportNumberOfTimes: any;
    drugPrecursorsList: any;
    customFormalitysList: any;
    changeInfors: any[] = [];
    drugPrecursorChanges: any[] = [];
    changeAllFors: any[] = [];
    changeInfo: any = {};

    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private _dialogRef: MatDialogRef<PopupCapGiayPhepComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private _fuseConfirmService: FuseConfirmationService,
        private _dialog: MatDialog,
        private _datePipe: DatePipe,
        private _httpClient: HttpClient,
        private _userService: UserService,
        private _blurFormatDateService: BlurFormatDateService
    ) {
        super();
        this.document = this.data.document;

        this.borderGates = this.data.borderGates;
        this.drugPrecursors = this.data.drug;
        this.vehicles = this.data.vehicles;
        this.customFormalitys = this.data.formalities;
        this.actionKey = this.data.action;
        this.isView = this.data.isView;
        this.isEdit = this.data.isEdit;
        this.isRetrive = this.data.isRetrieve;
        this.isEditLicense = this.data.isEditLicense;
        this.token = localStorage.getItem('accessToken');

        // if (this.actionKey != this.actionCode.DIEUCHINHGIAYPHEP) {
        //     this.getNextStep();
        // }
        this.getLicenseByDocument();
        if (this.isEditLicense) {
            this.getLicenseEditByDocument();
            this.getChangeInforLicense();
        }
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit() {
        // this._httpClient.get(this._api.testWait()).subscribe((response) => {
        //     console.log('response: ', response);
        // });
    }
    getLicenseByDocument() {
        this._quanLyHoSoService
            .getLicenseByDocument(this.document.id, true)
            .subscribe((result) => {
                if (result.data) {
                    this.licenseDefault = result.data;
                    this.license = this.licenseDefault;

                    if (this.isView) {
                        this.urlLicense = this._api.getFilePdfByLicense(
                            this.license.id
                        );
                        this.drugPrecursors = this.license.drugPrecursorLists;
                    }
                    if (this.actionKey == this.actionCode.CAPGIAYPHEP) {
                        this.urlLicense = this._api.getFilePdfByLicense(
                            this.license.id,
                            false
                        );
                    }
                    this.soKyHieuCtrl.setValue(this.license.licenseNumber);
                    this.ngayHetHanCtrl.setValue(this.license.expiryDate);
                    this.borderGates = this.license.borderGateLists
                        ? this.license.borderGateLists
                        : this.data.bordergates;
                } else if (this.isView) {
                    this._toast.error(
                        this._translocoService.translate('licenseNotFound')
                    );
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    getFileBase64() {
        this._quanLyHoSoService
            .getFileBase64(this.license.id)
            .subscribe((response) => {
                if (response.status) {
                    this.fileBase64 = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getLicenseEditByDocument() {
        this._quanLyHoSoService
            .getLicenseEditByDocument(this.document.id)
            .subscribe((response) => {
                if (response.status) {
                    this.licenseEdit = response.data;
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    getChangeInforLicense() {
        this._quanLyHoSoService
            .getChangeInfoLicenseByDocument(this.document.id)
            .subscribe((response) => {
                if (response.status) {
                    let _changeInfo = JSON.parse(response.data);

                    this._changeInfoLicense = [];
                    this.hightLightKey = {};
                    this.changeInfors = [];
                    this.changeAllFors = [];
                    this.changeInfo = {};
                    this.drugPrecursorChanges = [];

                    for (let key in _changeInfo) {
                        if (Array.isArray(_changeInfo[key])) {
                            _changeInfo[key].forEach((item: any) => {
                                if (key === 'drugPrecursorLists') {
                                    this.drugPrecursorChanges.push(item);
                                }
                                for (let subKey in item) {
                                    if (subKey === 'isEdit') {
                                        continue;
                                    }

                                    const fullFieldName = `${key}_${subKey}`;

                                    this.changeInfors.push({
                                        fieldName: subKey,
                                        oldValue: item[subKey].oldValue,
                                        newValue: item[subKey].newValue,
                                    });

                                    if (
                                        !this._changeInfoLicense.includes(key)
                                    ) {
                                        this._changeInfoLicense.push(key);
                                    }

                                    if (
                                        key !== 'drugPrecursorLists' &&
                                        key !== 'customFormalityLists'
                                    ) {
                                        this.changeAllFors.push({
                                            fieldName: fullFieldName,
                                            oldValue: item[subKey].oldValue,
                                            newValue: item[subKey].newValue,
                                        });
                                    }

                                    this.hightLightKey[fullFieldName] =
                                        item[subKey];

                                    if (
                                        item[subKey].newValue !== undefined &&
                                        item[subKey].newValue !== null
                                    ) {
                                        this.changeInfo[fullFieldName] =
                                            item[subKey].oldValue !==
                                                undefined &&
                                            item[subKey].oldValue !== null
                                                ? item[subKey].oldValue
                                                : '';
                                    }
                                }
                            });
                        } else {
                            const subKey = key;

                            if (subKey === 'isEdit') {
                                continue;
                            }

                            this.changeInfors.push(_changeInfo[key]);

                            if (!this._changeInfoLicense.includes(key)) {
                                this._changeInfoLicense.push(key);
                            }

                            this.changeAllFors.push({
                                fieldName: subKey,
                                oldValue: _changeInfo[key].oldValue,
                                newValue: _changeInfo[key].newValue,
                            });

                            if (
                                _changeInfo[key].newValue !== undefined &&
                                _changeInfo[key].newValue !== null
                            ) {
                                this.hightLightKey[subKey] = subKey;
                                this.changeInfo[subKey] =
                                    _changeInfo[key].oldValue !== undefined &&
                                    _changeInfo[key].oldValue !== null
                                        ? _changeInfo[key].oldValue
                                        : '';
                            }
                        }
                    }
                }

                this.getFieldValueBordergate();
                this.getFieldValueVehicle();
                this.getFieldValueCustomFormality();

                this.changeDetectorRef.markForCheck();
            });
    }
    getFieldValueBordergate() {
        this.changeAllFors.forEach((change) => {
            if (change.fieldName === 'borderGateLists_name') {
                if (change.oldValue) {
                    this.oldValueString += change.oldValue + ', ';
                }
                if (change.newValue) {
                    this.newValueString += change.newValue + ', ';
                }
            }
        });

        this.oldValueString = this.oldValueString.trim();
        if (this.oldValueString.endsWith(',')) {
            this.oldValueString = this.oldValueString.slice(0, -1);
        }

        this.newValueString = this.newValueString.trim();
        if (this.newValueString.endsWith(',')) {
            this.newValueString = this.newValueString.slice(0, -1);
        }

        this.isViewBorberGate = this.isSameContentDifferentOrder(
            this.oldValueString,
            this.newValueString
        );
    }

    getFieldValueCustomFormality() {
        this.changeAllFors.forEach((change) => {
            if (change.fieldName === 'documentCustomFormalityDTOList_name') {
                if (change.oldValue) {
                    this.oldValueStringDocumentCustomFormality +=
                        change.oldValue + ', ';
                }
                if (change.newValue) {
                    this.newValueStringDocumentCustomFormality +=
                        change.newValue + ', ';
                }
            }
        });

        this.oldValueStringDocumentCustomFormality =
            this.oldValueStringDocumentCustomFormality.trim();
        if (this.oldValueStringDocumentCustomFormality.endsWith(',')) {
            this.oldValueStringDocumentCustomFormality =
                this.oldValueStringDocumentCustomFormality.slice(0, -1);
        }

        this.newValueStringDocumentCustomFormality =
            this.newValueStringDocumentCustomFormality.trim();
        if (this.newValueStringDocumentCustomFormality.endsWith(',')) {
            this.newValueStringDocumentCustomFormality =
                this.newValueStringDocumentCustomFormality.slice(0, -1);
        }

        this.isViewCustomFormality = this.isSameContentDifferentOrder(
            this.oldValueStringDocumentCustomFormality,
            this.newValueStringDocumentCustomFormality
        );
    }

    getFieldValueVehicle() {
        this.changeAllFors.forEach((change) => {
            if (change.fieldName === 'documentVehicleDTOList_name') {
                if (change.oldValue) {
                    this.oldValueStringVehicle += change.oldValue + ', ';
                }
                if (change.newValue) {
                    this.newValueStringVehicle += change.newValue + ', ';
                }
            }
        });

        this.oldValueStringVehicle = this.oldValueStringVehicle.trim();
        if (this.oldValueStringVehicle.endsWith(',')) {
            this.oldValueStringVehicle = this.oldValueStringVehicle.slice(
                0,
                -1
            );
        }

        this.newValueStringVehicle = this.newValueStringVehicle.trim();
        if (this.newValueStringVehicle.endsWith(',')) {
            this.newValueStringVehicle = this.newValueStringVehicle.slice(
                0,
                -1
            );
        }

        this.isViewVehicle = this.isSameContentDifferentOrder(
            this.oldValueStringVehicle,
            this.newValueStringVehicle
        );
    }

    isSameContentDifferentOrder(oldString: string, newString: string): boolean {
        const oldList = oldString
            .split(',')
            .map((s) => s.trim())
            .filter((s) => s.length > 0);
        const newList = newString
            .split(',')
            .map((s) => s.trim())
            .filter((s) => s.length > 0);

        const oldSet = new Set(oldList);
        const newSet = new Set(newList);

        if (oldSet.size !== newSet.size) {
            return true;
        }

        for (let item of oldSet) {
            if (!newSet.has(item)) {
                return true;
            }
        }

        for (let i = 0; i < oldList.length; i++) {
            if (oldList[i] !== newList[i]) {
                return false;
            }
        }

        return true;
    }

    blurDate(event, formGroup, formCtrlName, arrStringFormat) {
        this._blurFormatDateService.blurFormatDate(
            event,
            this[formGroup],
            formCtrlName,
            this[arrStringFormat]
        );
    }
    btnSave(isSend: boolean = false) {
        if (this.isLoading) return;
        this.isLoading = true;

        let _license: ILicenseModel = {
            drugPrecursorLists:
                this.editDrugPrecursors.length > 0
                    ? this.editDrugPrecursors
                    : this.drugPrecursors,
            borderGateLists: this.borderGates,
            document: { id: this.document.id },
            transportationInfo: 'đảm bảo an toàn đi',
            imExportStartDate: this.document.imExportStartDate,
            imExportEndDate: this.document.imExportEndDate,
            imExportNumberOfTimes: this.document.imExportNumberOfTimes,
            hinhThuc: this.document.hinhThuc,
            loaiHoSo: this.document.loaiHoSo,
            loaiHinh: this.document.loaiHinh,
            expiryDate: this.ngayHetHanCtrl.value,
            issuedByName: this._translocoService.translate(
                'cucTruongCucHoaChat'
            ),
            governingBodyName: this._translocoService.translate('cucHoaChat'),
            licenseNumber: this.soKyHieuCtrl.value,
            purpose: this.document.purpose,
            loaiGiayToMuaBan: this.document.loaiGiayToMuaBan,
            contractNumber: this.document.contractNumber,
            contractSignedDate: this.document.contractSignedDate,
            contractCompanyName: this.document.contractCompanyName,
        };
        let dialogRef: MatDialogRef<any>;
        if (this.license?.id) {
            _license = {
                id: this.license.id,
                drugPrecursorLists:
                    this.editDrugPrecursors.length > 0
                        ? this.editDrugPrecursors
                        : this.drugPrecursors,
                borderGateLists: this.borderGates,
                document: { id: this.document.id },
                transportationInfo: 'đảm bảo an toàn đi',
                imExportStartDate: this.license.imExportStartDate,
                imExportEndDate: this.license.imExportEndDate,
                imExportNumberOfTimes: this.license.imExportNumberOfTimes,
                hinhThuc: this.license.hinhThuc,
                loaiHoSo: this.license.loaiHoSo,
                loaiHinh: this.license.loaiHinh,
                expiryDate: this.ngayHetHanCtrl.value,
                issuedByName: this._translocoService.translate(
                    'cucTruongCucHoaChat'
                ),
                governingBodyName:
                    this._translocoService.translate('cucHoaChat'),
                licenseNumber: this.soKyHieuCtrl.value,
                purpose: this.license.purpose,
                signDate: this.license.signDate,
                loaiGiayToMuaBan: this.license.loaiGiayToMuaBan,
            };
        }
        let _obj2 = {
            documentId: this.document.id,
            action: this.actionKey,
            license: _license,
            nextUserId: this.data?.nextUserId,
        };

        if (isSend) {
            _obj2.action = this.actionCode.GUIGIAYPHEP;
            dialogRef = this._dialog.open(PopupDongYXuLyComponent, {
                width: '40vw',
                data: {
                    title: this._translocoService.translate('dongYVaGui'),
                    obj: _obj2,
                    idUserGroup: this.data.idUserGroup,
                    disableClose: true,
                },
            });
            dialogRef.afterClosed().subscribe((result) => {
                this.isLoading = false;

                if (result) {
                    this.closePopup(true);
                } else [this.changeDetectorRef.markForCheck()];
            });
        } else {
            dialogRef = this._fuseConfirmService.open({
                title: this._translocoService.translate('banCoChacChan'),
                message: 'Cấp giấy phép',
                icon: {
                    color: 'primary',
                },
                actions: {
                    confirm: {
                        label: this._translocoService.translate('dongY'),
                        color: 'primary',
                    },
                },
            });
            dialogRef.afterClosed().subscribe((result) => {
                if (result) {
                    this._quanLyHoSoService
                        .processDocument(_obj2)
                        .subscribe((result) => {
                            if (result.status) {
                                this.isLoading = false;
                                if (this.isView) {
                                    this.closePopup(true);
                                } else {
                                    this.closePopup(false);
                                }
                            }
                        });
                } else {
                    this.isLoading = false;
                    this.changeDetectorRef.markForCheck();
                }
            });
        }
    }
    btnXuLyDieuChinhThuHoi(isDieuChinh: boolean = true) {
        let _license: any = {
            drugPrecursorLists:
                this.editDrugPrecursors.length > 0
                    ? this.editDrugPrecursors
                    : this.drugPrecursors,
            borderGateLists: this.borderGates,
            document: { id: this.document.id },
            transportationInfo: this.license?.transportationInfo,
            imExportNumberOfTimes: this.document.imExportNumberOfTimes,
            hinhThuc: this.document.hinhThuc,
            loaiHoSo: this.document.loaiHoSo,
            loaiHinh: this.document.loaiHinh,
            expiryDate: this.ngayHetHanCtrl.value,
            issuedByName: this.license?.issuedByName,
            governingBodyName: this._translocoService.translate('cucHoaChat'),
            licenseNumber: this.soKyHieuCtrl.value,
            purpose: this.document.purpose,
            loaiGiayToMuaBan: this.document.loaiGiayToMuaBan,
            contractNumber: this.document.contractNumber,
            contractSignedDate: this.document.contractSignedDate,
            contractCompanyName: this.companyName
                ? this.companyName
                : this.document.contractCompanyName,
            address: this.address ? this.address : this.document.address,
        };

        if (this.license?.id) {
            _license = {
                id: this.license.id,
                document: { id: this.document.id },
                contractCompanyName: this.companyName
                    ? this.companyName
                    : this.license.contractCompanyName,
                address: this.address ? this.address : this.license.address,
                contractNumber: this.contractNumber
                    ? this.contractNumber
                    : this.license.contractNumber,
                contractSignedDate: this.contractSignedDate
                    ? this.contractSignedDate
                    : this.license.contractSignedDate,
                purpose: this.purpose ? this.purpose : this.license.purpose,
                transportationInfo: this.transportationInfo
                    ? this.transportationInfo
                    : this.license?.transportationInfo,
                imExportStartDate:
                    this.imExportStartDate ?? this.license?.imExportStartDate,
                imExportEndDate:
                    this.imExportEndDate ?? this.license?.imExportEndDate,
                imExportNumberOfTimes: this.imExportNumberOfTimes
                    ? this.imExportNumberOfTimes
                    : this.license.imExportNumberOfTimes,
                hinhThuc: this.license.hinhThuc,
                loaiHoSo: this.license.loaiHoSo,
                loaiHinh: this.license.loaiHinh,
                expiryDate: this.ngayHetHanCtrl.value,
                signName: this.license?.signName,
                idInFileServer: this.license?.idInFileServer,
                licenseFileName: this.license?.licenseFileName,
                licenseFileContent: this.license?.licenseFileContent,
                issuedByName: this.license?.issuedByName,
                governingBodyName:
                    this._translocoService.translate('cucHoaChat'),
                licenseNumber: this.soKyHieuCtrl.value,
                signDate: this.license.signDate,
                loaiGiayToMuaBan: this.license.loaiGiayToMuaBan,
                borderGateLists: this.selectBorderGates?.length
                    ? this.selectBorderGates
                    : this.borderGates,
                drugPrecursorLists: this.selectDrugPrecursors?.length
                    ? this.selectDrugPrecursors
                    : this.drugPrecursors,

                // // các trường còn thiếu
                name: this.license?.name,
                code: this.license?.code,
                version: this.license?.version,
                issuedDate: this.license?.issuedDate,
                effectiveDate: this.license?.effectiveDate,
                isSendLicense: this.license?.isSendLicense,
                isEditLicense: this.license?.isEditLicense,
                isRetrieveLicense: this.license?.isRetrieveLicense,
                createdDate: this.license?.createdDate,
                createdName: this.license?.createdName,
                modifiedDate: this.license?.modifiedDate,
                modifiedName: this.license?.modifiedName,
                soHuuLoaiGiayToMuaBan: this.license?.soHuuLoaiGiayToMuaBan,
                taxCode: this.license?.taxCode,
                textDeligateSign: this.license?.textDeligateSign,
                textRankSign: this.license?.textRankSign,
                provinceCode: this.license?.provinceCode,
                districtCode: this.license?.districtCode,
                wardCode: this.license?.wardCode,
                issuedBy: this.license?.issuedBy,
                created: this.license?.created,
                modified: this.license?.modified,
                reasonEdit: this.license?.reasonEdit,
            };
        }
        let _obj = {
            action: 'REQUEST_EDIT_LICENSE_NSW_DOC',
            nextUserId: this.data?.nextUserId,
            documentId: this.document.id,
            idUserGroup: this.data?.idUserGroup,
            license: _license,
            createOrUpdateDocumentDto: undefined,
        };
        if (!isDieuChinh) {
            _obj.action = 'REQUEST_RETRIEVE_LICENSE_NSW_DOC';
        }
        if (isDieuChinh) {
            _obj.createOrUpdateDocumentDto = {
                purpose: this.purpose ? this.purpose : this.document?.purpose,
                imExportStartDate:
                    this.imExportStartDate ?? this.document?.imExportStartDate,
                imExportEndDate:
                    this.imExportEndDate ?? this.document?.imExportEndDate,
                imExportNumberOfTimes:
                    this.imExportNumberOfTimes ??
                    this.document?.imExportNumberOfTimes,
                documentVehicleDTOList: this.selectVehicles?.length
                    ? this.selectVehicles
                    : this.vehicles,
                documentDrugPrecursorDTOList: this.selectDrugPrecursors?.length
                    ? this.selectDrugPrecursors
                    : this.drugPrecursors,
            };
        }

        const dialogRef = this._dialog.open(PopupDongYXuLyComponent, {
            width: '40vw',
            data: {
                title: this._translocoService.translate('dongY'),
                obj: _obj,
                idUserGroup: this.data?.idUserGroup,
                nextUserId: this.data?.nextUserId,
            },
        });
        dialogRef.afterClosed().subscribe((result) => {
            this.isLoading = false;
            if (result.status) {
                this.closePopup(true);
            }
        });
    }
    getDataFromForm(event) {
        if (event.expiryDate) {
            this.ngayHetHanCtrl.setValue(event.expiryDate);
        }
        if (event.soKyHieu) {
            this.soKyHieuCtrl.setValue(event.soKyHieu);
        }
        if (event.drugPrecursorsList) {
            this.selectDrugPrecursors = event.drugPrecursorsList;
        }
        if (event.companyName != null) {
            this.companyName = event.companyName;
        }

        if (event.address != null) {
            this.address = event.address;
        }
        if (event.transportationInfo != null) {
            this.transportationInfo = event.transportationInfo;
        }

        if (event.companyPhoneNumber != null) {
            this.companyPhoneNumber = event.companyPhoneNumber;
        }

        if (event.companyFax != null) {
            this.companyFax = event.companyFax;
        }

        if (event.certBussinessRegistryNumber != null) {
            this.certBussinessRegistryNumber =
                event.certBussinessRegistryNumber;
        }

        if (event.certBussinessRegistryIssuedBy != null) {
            this.certBussinessRegistryIssuedBy =
                event.certBussinessRegistryIssuedBy;
        }

        if (
            event.certBussinessRegistryIssuedDateDay != null &&
            event.certBussinessRegistryIssuedDateMonth != null &&
            event.certBussinessRegistryIssuedDateYear != null
        ) {
            const day = event.certBussinessRegistryIssuedDateDay;
            const month = event.certBussinessRegistryIssuedDateMonth - 1;
            const year = event.certBussinessRegistryIssuedDateYear;

            const dateObj = new Date(Date.UTC(year, month, day));

            this.certBussinessRegistryIssuedDate =
                dateObj.toISOString().split('T')[0] + 'T00:00:00Z';
        }

        if (event.contractNumber != null) {
            this.contractNumber = event.contractNumber;
        }

        if (event.contractSignedDate != null) {
            this.contractSignedDate = event.contractSignedDate;
        }

        if (event.purpose != null) {
            this.purpose = event.purpose;
        }

        if (event.imExportStartDate != null) {
            this.imExportStartDate = event.imExportStartDate;
        }

        if (event.imExportEndDate != null) {
            this.imExportEndDate = event.imExportEndDate;
        }

        if (event.imExportNumberOfTimes != null) {
            this.imExportNumberOfTimes = event.imExportNumberOfTimes;
        }

        if (event.vehicles) {
            this.selectVehicles = event.vehicles;
            this.vehiclesStr = event.vehicles
                .map((item) => item.name)
                .join(', ');
        }
        if (event.borderGates) {
            this.selectBorderGates = event.borderGates;
        }
        if (event.customFormalitys) {
            this.selectCustomFormalitysList = event.customFormalitys;
        }
        this.showTableChangeInfo = event.showTableChangeInfo;

        this.changeDetectorRef.markForCheck();
    }
    btnToggleLicense() {
        if (this.isViewButtonXemGiayPhepGoc) {
            this.license = Object.assign({}, this.licenseDefault);
        } else {
            this.license = Object.assign({}, this.licenseEdit);
        }
        this.isViewButtonXemGiayPhepGoc = !this.isViewButtonXemGiayPhepGoc;

        this.changeDetectorRef.markForCheck();
    }
    btnCapPhep() {
        if (this.isLoading) return;
        this.isLoading = true;

        let _obj = {
            documentId: this.document.id,
            action: this.actionKey,
            nextUserId: this.data?.nextUserId, // this.nextStepDoc?.defaultUser?.id,
        };

        let dialogRefDongYXuLy = this._dialog.open(PopupDongYXuLyComponent, {
            width: '40vw',
            data: {
                title: 'Cấp phép',
                obj: _obj,
                idUserGroup: this.data?.idUserGroup, // this.nextStepDoc?.userGroup?.id,
                isKySo: true,
                license: this.license,
                document: this.document,
            },
            disableClose: true,
        });

        dialogRefDongYXuLy.afterClosed().subscribe({
            next: (result) => {
                if (result) {
                    this.isLoading = false;
                    if (this.isView) {
                        this.closePopup(true);
                    } else {
                        this.closePopup(false);
                    }
                } else {
                    this.isLoading = false;
                    this.changeDetectorRef.markForCheck();
                }
            },
        });
    }
    btnPheDuyet() {
        if (this.isLoading) return;
        this.isLoading = true;

        if (!this.document.isProcessingRetrieveLicense) {
            let _license: ILicenseModel = {
                id: this.license.id,
                drugPrecursorLists:
                    this.editDrugPrecursors.length > 0
                        ? this.editDrugPrecursors
                        : this.drugPrecursors,
                borderGateLists: this.borderGates,
                document: { id: this.document.id },
                transportationInfo: 'đảm bảo an toàn đi',
                imExportNumberOfTimes: this.license.imExportNumberOfTimes,
                hinhThuc: this.license.hinhThuc,
                loaiHoSo: this.license.loaiHoSo,
                loaiHinh: this.license.loaiHinh,
                expiryDate: this.ngayHetHanCtrl.value,
                issuedByName: this._translocoService.translate(
                    'cucTruongCucHoaChat'
                ),
                governingBodyName:
                    this._translocoService.translate('cucHoaChat'),
                licenseNumber: this.soKyHieuCtrl.value,
                purpose: this.license.purpose,
                signDate: this.license.signDate,
                loaiGiayToMuaBan: this.license.loaiGiayToMuaBan,
            };

            forkJoin(
                [
                    this._quanLyHoSoService.getFileBase64(this.license.id), //lấy file giấy phép dạng base64
                    this._quanLyHoSoService.getVCGAInfo(), // lấy thông tin chữ ký trog usb
                    this._quanLyHoSoService.getSignatureInformationByUser(), // lấy thông tin chữ ký số của user (ảnh chữ ký)
                ],
                (
                    responseFile: any,
                    responseUSB: any,
                    responseSignatureInfor: any
                ) => {
                    return {
                        fileBase64: responseFile?.data,
                        responseUSB: responseUSB,
                        signatureInfo: responseSignatureInfor?.data,
                    };
                }
            ).subscribe({
                next: (response) => {
                    this.isLoading = false;
                    let dataSerial = JSON.parse(response.responseUSB);
                    if (!response.signatureInfo) {
                        this._toast.error(
                            this._translocoService.translate(
                                'loiThongTinKySoNguoiDung'
                            )
                        );
                        this.changeDetectorRef.markForCheck();
                        return;
                    }
                    if (!dataSerial?.CertInfo?.SerialNumber) {
                        return;
                    }
                    var dataSign = {
                        fileData: response.fileBase64.base64Content,
                        certSerial: dataSerial?.CertInfo?.SerialNumber
                            ? dataSerial?.CertInfo?.SerialNumber
                            : '',
                        signDate: null,
                        fieldName: '',
                        typeSign: '4',
                        page: `${1}`,
                        px: 0,
                        py:
                            response.fileBase64.pageInfoDtoList[0].pageHeight -
                            response.signatureInfo.imageHeight,
                        pw: response.signatureInfo.imageWidth,
                        ph: response.fileBase64.pageInfoDtoList[0].pageHeight,
                        imageData: response.signatureInfo.imageSignBase64,
                    }; // set vị trí thông tin file chữ ký
                    this._httpClient
                        .post(
                            `http://localhost:6704/api/mobi/signpdf`,
                            dataSign
                        ) // ký (nhét chữ ký vào ảnh cần ký)
                        .subscribe((response: any) => {
                            let _obj2: any = {
                                documentId: this.document.id,
                                action: this.actionKey,
                                license: _license,
                                nextUserId: this.data?.nextUserId,
                                licenseSignedBase64: response.FileDataSigned,
                            };
                            if (this.fileBase64) {
                                _obj2.documentAttachmentHistoryDTO = {
                                    fileName: "",
                                    fileBase64Content:
                                        this.fileBase64.split(',')[1],
                                };
                            }
                            this._quanLyHoSoService
                                .processDocument(_obj2) // gửi lại server
                                .subscribe((result) => {
                                    if (result.status) {
                                        this.isLoading = false;
                                        if (this.isView) {
                                            this.closePopup(true);
                                        } else {
                                            this.closePopup(false);
                                        }
                                    }
                                });
                        });
                },
                error: (err) => {
                    this.isLoading = false;
                    this._toast.error(err.message);
                    this.changeDetectorRef.markForCheck();
                },
            });
        } else {
            let _license: ILicenseModel = {
                id: this.license.id,
                drugPrecursorLists:
                    this.editDrugPrecursors.length > 0
                        ? this.editDrugPrecursors
                        : this.drugPrecursors,
                borderGateLists: this.borderGates,
                document: { id: this.document.id },
                transportationInfo: 'đảm bảo an toàn đi',
                imExportNumberOfTimes: this.license.imExportNumberOfTimes,
                hinhThuc: this.license.hinhThuc,
                loaiHoSo: this.license.loaiHoSo,
                loaiHinh: this.license.loaiHinh,
                expiryDate: this.ngayHetHanCtrl.value,
                issuedByName: this._translocoService.translate(
                    'cucTruongCucHoaChat'
                ),
                governingBodyName:
                    this._translocoService.translate('cucHoaChat'),
                licenseNumber: this.soKyHieuCtrl.value,
                purpose: this.license.purpose,
                loaiGiayToMuaBan: this.license.loaiGiayToMuaBan,
            };

            let _obj2 = {
                documentId: this.document.id,
                action: this.actionKey,
                license: _license,
                nextUserId: this.data?.nextUserId,
                licenseSignedBase64: '',
            };
            this._quanLyHoSoService
                .processDocument(_obj2) // gửi lại server
                .subscribe((result) => {
                    if (result.status) {
                        this.isLoading = false;
                        if (this.isView) {
                            this.closePopup(true);
                        } else {
                            this.closePopup(false);
                        }
                    }
                });
        }
    }
    closePopup(result: any = false) {
        if (this.isLoading) return;
        this._dialogRef.close(result);
    }
    getNextStep() {
        if (this.document.isProcessingRetrieveLicense) {
            this._quanLyHoSoService
                .getNextStepByDocument(
                    this.document.id,
                    this.loaiQuyTrinh.THUHOI
                )
                .subscribe((result) => {
                    if (result) {
                        this.nextStepDoc = result?.data;
                        this.changeDetectorRef.markForCheck();
                    }
                });
        } else if (this.document.isProcessingEditLicense) {
            this._quanLyHoSoService
                .getNextStepByDocument(
                    this.document.id,
                    this.loaiQuyTrinh.DIEUCHINH
                )
                .subscribe((result) => {
                    if (result) {
                        this.nextStepDoc = result?.data;
                        this.changeDetectorRef.markForCheck();
                    }
                });
        } else {
            this._quanLyHoSoService
                .getNextStepByDocument(this.document.id)
                .subscribe((result) => {
                    if (result) {
                        this.nextStepDoc = result?.data;
                        this.changeDetectorRef.markForCheck();
                    }
                });
        }
    }

    shouldDisplayField(fieldName: string): boolean {
        return !this.hiddenFields.includes(fieldName);
    }

    hiddenFields = [
        'documentVehicleDTOList_code',
        'document',
        'id',
        'code',
        'stt',
        'name',
        'documentVehicleDTOList_name',
        'borderGateLists_name',
        'documentCustomFormalityDTOList_name',
        'documentCustomFormalityDTOList_code',
        'imExportDateAndNumberOfTimes',
    ];
}
