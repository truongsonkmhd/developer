import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    ElementRef,
    Inject,
    Renderer2,
} from '@angular/core';
import { MatCheckboxModule } from '@angular/material/checkbox';
import {
    MAT_DIALOG_DATA,
    MatDialog,
    MatDialogRef,
} from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDocumentModel, LoaiHinhENUM } from 'app/models/Document.Model';
import { QuanLyHoSoService } from '../quan-ly-ho-so.service';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { PopupNhapLyDoXuLyComponent } from '../ho-so-can-xu-ly/xu-ly-ho-so/popup-nhap-ly-do-xu-ly/popup-nhap-ly-do-xu-ly.component';
import { PopupDongYXuLyComponent } from '../ho-so-can-xu-ly/xu-ly-ho-so/popup-dong-y-xu-ly/popup-dong-y-xu-ly.component';
import { PopupChuyenTiepBuocXuLyComponent } from '../popup-chuyen-tiep-buoc-xu-ly/popup-chuyen-tiep-buoc-xu-ly.component';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Tthc01Component } from 'app/common/van-ban/tthc-01/tthc-01.component';
import { Tthc04Component } from 'app/common/van-ban/tthc-04/tthc-04.component';
import { Tthc09Component } from 'app/common/van-ban/tthc-09/tthc-09.component';
import { Tthc03Component } from 'app/common/van-ban/tthc-03/tthc-03.component';

@Component({
    selector: 'app-popup-xu-ly-dieu-chinh-ho-so',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatCheckboxModule,
        MatProgressSpinnerModule,
        MatTooltipModule,
        Tthc01Component,
        Tthc04Component,
        Tthc09Component,
        Tthc03Component,
    ],
    templateUrl: './popup-xu-ly-dieu-chinh-ho-so.component.html',
    styleUrls: ['./popup-xu-ly-dieu-chinh-ho-so.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopupXuLyDieuChinhHoSoComponent extends BaseComponent {
    borderGates: any[] = [];
    changeInfors: any[] = [];
    changeAllFors: any[] = [];
    _changeInfoLicense: any[] = [];
    changeDocAttachmentFiles: any[] = [];
    changeInfo: any = {};
    customFormalitys: any[] = [];
    document: IDocumentModel | undefined;
    drugPrecursors: any[] = [];
    hightLightKey: IDocumentModel = {};
    isHandleNswRequestEdit: boolean = false;
    isLoading: boolean = false;
    vehicles: any[] = [];
    showTableChangeInfo: boolean = false;
    loaiHinh = LoaiHinhENUM;
    requestEditDoc: any | {};
    sttCurrentStep: any;

    oldValueString: string = '';
    newValueString: string = '';
    oldValueStringVehicle: string = '';
    newValueStringVehicle: string = '';
    oldValueStringDocumentCustomFormality: string = '';
    newValueStringDocumentCustomFormality: string = '';

    isViewBorberGate: boolean = false;
    isViewVehicle: boolean = false;
    isViewCustomFormality: boolean = false;

    isViewBorber: boolean = false;
    isViewVeh: boolean = false;
    isViewCus: boolean = false;

    hiddenFields = [
        'remainingQuantity',
        'drugPrecursorLists_casCode',
        'drugPrecursorLists_casCode_1',
        'drugPrecursorLists_hsCode',
        'productionWardCode',
        'borderGateLists_code',
        'vehicleLists_code',
        'wardCode',
        'drugPrecursorLists_quantityUnitCode',
        'productionDistrictCode',
        'drugPrecursorLists_originCountryCode',
        'districtCode',
        'borderGateLists_name',
        'documentCustomFormalityDTOList_name',
        'documentCustomFormalityDTOList_code',
        'vehicleLists_name',
        'customFormalityLists_name',
    ];

    dataDocumentDetail: any = null;
    documentTypeCode: string;
    
    constructor(
        private dialogRef: MatDialogRef<PopupXuLyDieuChinhHoSoComponent>,
        private _quanLyHoSoService: QuanLyHoSoService,
        private _dialog: MatDialog,
        private _fuseConfirmService: FuseConfirmationService,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private el: ElementRef,
        private renderer: Renderer2
    ) {
        super();
        this.document = this.data.document;
        this.borderGates = this.data.bordergates;
        this.drugPrecursors = this.data.drug;
        this.customFormalitys = this.data.formalities;
        this.vehicles = this.data.vehicles;
        this.isHandleNswRequestEdit = this.data?.isHandleNswRequestEdit;
        this.sttCurrentStep = this.data?.sttCurrentStep;
        this.getInfoModifyDocument();

    }
    ngOnInit(): void {
        this.getDocumentDetail();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    getInfoModifyDocument() {
        console.log('getInfoModifyDocument', this.document.id);
        this._quanLyHoSoService
            .getInfoModifyDocument(this.document.id)
            .subscribe((response) => {
                console.log('response', response);
                if (response.status) {
                    this.isLoading = false;
                    this.requestEditDoc = response.data;
                    let _document = JSON.parse(this.requestEditDoc.docDataEdit);
                    let _changeInfo = JSON.parse(
                        this.requestEditDoc.changeInfo
                    );

                    this.changeInfors = [];
                    this.changeAllFors = [];
                    this.changeDocAttachmentFiles = [];
                    this.changeInfo = {};
                    this.hightLightKey = {};

                    console.log('_changeInfo', _changeInfo);

                    for (let key in _changeInfo) {
                        if (key == 'documentAttachmentLists') {
                            // TH là so sánh file sẽ nối vào sau cùng của bảng so sánh và hiển thị dạng khác -> cần thêm vào list khác
                            // dữ liệu trong key 'documentAttachmentLists' sẽ có dạnh [ { newValue: '...', oldValue: '...', fieldName: '...' }, { ... }]
                            if (Array.isArray(_changeInfo[key])) {
                                _changeInfo[key].forEach((item: any) => {
                                    this.changeDocAttachmentFiles.push({
                                        fieldName: item.fieldName,
                                        oldValue: item.oldValue,
                                        newValue: item.newValue,
                                    });
                                });
                            }
                            continue;
                        }

                        console.log('key', key);
                        if (Array.isArray(_changeInfo[key])) {
                            console.log('isArray', _changeInfo[key]);

                            _changeInfo[key].forEach((item: any) => {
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

                                    if (key !== 'drugPrecursorLists') {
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

                                console.log('changeInfors', this.changeInfors);
                            });
                        } else {
                            const subKey = key;

                            if (subKey === 'isEdit') {
                                continue;
                            }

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

                    this.document = _document;
                    this.drugPrecursors = _document.drugPrecursorLists;
                    this.borderGates = _document.borderGateLists;
                    this.vehicles = _document.vehicleLists;

                    this.getFieldValueBordergate();
                    this.getFieldValueVehicle();
                    this.getFieldValueCustomFormality();

                    this.changeDetectorRef.markForCheck();
                }
            });
    }

    btnChuyenTiep() {
        if (this.isLoading) return;
        this.isLoading = true;

        let _obj = {
            documentId: this.document.id,
            action: 'ASSIGN_REQUEST_EDIT',
            requestEditDocId: this.requestEditDoc.id,
            nextUserId: this.data?.nextUserId,
        };
        const dialogRef = this._dialog.open(PopupChuyenTiepBuocXuLyComponent, {
            width: '40vw',
            data: {
                title: this._translocoService.translate('chuyenTiep'),
                obj: _obj,
                sttCurrentStep: this.sttCurrentStep,
            },
        });
        dialogRef.afterClosed().subscribe((result) => {
            this.isLoading = false;
            if (result.status) {
                this.closePopup(true);
            }
            this.changeDetectorRef.markForCheck();
        });
    }
    btnSave(isAccept = true) {
        // ACCEPT_REQUEST_EDIT  đồng ý
        // REFUSE_REQUEST_EDIT  từ chối
        if (this.isLoading) return;
        this.isLoading = true;
        let dialogRef: MatDialogRef<any>;
        let _obj = {
            documentId: this.document.id,
            action: 'REFUSE_REQUEST_EDIT',
            requestEditDocId: this.requestEditDoc.id,
            nextUserId: this.data?.nextUserId,
        };

        if (isAccept) {
            _obj.action = 'ACCEPT_REQUEST_EDIT';
            dialogRef = this._dialog.open(PopupDongYXuLyComponent, {
                width: '40vw',
                data: {
                    title: this._translocoService.translate('dongY'),
                    obj: _obj,
                    idUserGroup: this.data?.idUserGroup,
                    isHideSelectNextUser: true,
                },
                disableClose: true,
            });
            dialogRef.afterClosed().subscribe((result) => {
                this.isLoading = false;
                if (result?.status) {
                    // this._toast.success(
                    //     this._translocoService.translate('success')
                    // );
                    this.closePopup(true);
                }
                this.changeDetectorRef.markForCheck();
            });
            // dialogRef = this._fuseConfirmService.open({
            //     title: this._translocoService.translate('banCoChacChan'),
            //     message: this._translocoService.translate('dongY'),
            //     icon: {
            //         name: 'heroicons_outline:check-circle',
            //         color: 'primary',
            //     },
            //     actions: {
            //         confirm: {
            //             label: this._translocoService.translate('dongY'),
            //             color: 'primary',
            //         },
            //     },
            // });
            // dialogRef.afterClosed().subscribe((result) => {
            //     if (result) {
            //         this._quanLyHoSoService.processDocument(_obj).subscribe({
            //             next: (result1) => {
            //                 this.isLoading = false;
            //                 if (result1) this.closePopup(true);
            //             },
            //             error: () => {
            //                 this.isLoading = false;
            //             },
            //         });
            //     } else {
            //         this.isLoading = false;
            //     }
            // });
        } else {
            dialogRef = this._dialog.open(PopupNhapLyDoXuLyComponent, {
                width: '40vw',
                data: {
                    title: this._translocoService.translate('tuChoi'),
                    obj: _obj,
                    action: 'REFUSE_REQUEST_EDIT',
                },
                disableClose: true,
            });
            dialogRef.afterClosed().subscribe((result) => {
                this.isLoading = false;
                if (result.status) {
                    // this._toast.success(
                    //     this._translocoService.translate('success')
                    // );
                    this.closePopup(true);
                }
                this.changeDetectorRef.markForCheck();
            });
        }
    }
    closePopup(result: any = false) {
        if (this.isLoading) return;
        this.dialogRef.close(result);
    }

    isFieldChanged(fieldName: string, value: any): boolean {
        return this.changeInfors.some(
            (change) =>
                change.fieldName === fieldName && change.newValue === value
        );
    }

    shouldDisplayField(fieldName: string): boolean {
        return !this.hiddenFields.includes(fieldName);
    }

    downloadFile(fileChange: any) {
        let url = '';
        if (fileChange.fileChangeId) {
            // nếu có trường fileChangeId -> download file yêu cầu sửa đổi bổ sung -> gọi api của req-edit-docs
            this._quanLyHoSoService
                .base64FileChangeByReqEditDoc(
                    fileChange.fileChangeId,
                    this.requestEditDoc.id
                )
                .subscribe({
                    next: (response) => {
                        this.downloadFileFromBase64(
                            response.data,
                            fileChange.fileName,
                            fileChange.fileExtension
                        );
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                    },
                });
        } else {
            // download file hiện tại của hồ sơ -> call api bình thường
            this._quanLyHoSoService
                .base64FileService(fileChange.fileId)
                .subscribe({
                    next: (response) => {
                        this.downloadFileFromBase64(
                            response.data,
                            fileChange.fileName,
                            fileChange.fileExtension
                        );
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                    },
                });
        }
    }

    downloadFileFromBase64(
        base64Data: string,
        fileName: string,
        fileType: string
    ): void {
        const byteCharacters = atob(base64Data);
        const byteNumbers = new Array(byteCharacters.length);
        for (let i = 0; i < byteCharacters.length; i++) {
            byteNumbers[i] = byteCharacters.charCodeAt(i);
        }
        const byteArray = new Uint8Array(byteNumbers);
        const blob = new Blob([byteArray], { type: fileType });

        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = fileName;
        link.click();

        window.URL.revokeObjectURL(url);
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
                this.isViewBorber = true;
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
            if (change.fieldName === 'customFormalityLists_name') {
                if (change.oldValue) {
                    this.oldValueStringDocumentCustomFormality +=
                        change.oldValue + ', ';
                }
                if (change.newValue) {
                    this.newValueStringDocumentCustomFormality +=
                        change.newValue + ', ';
                }
                this.isViewCus = true;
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
            if (change.fieldName === 'vehicleLists_name') {
                if (change.oldValue) {
                    this.oldValueStringVehicle += change.oldValue + ', ';
                }
                if (change.newValue) {
                    this.newValueStringVehicle += change.newValue + ', ';
                }
                this.isViewVeh = true;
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

    getDocumentDetail() {
        this.isLoading = true;
        this._quanLyHoSoService
            .getDocumentDetail(this.document.documentTypeCode, this.document.id)
            .subscribe({
                next: (response) => {
                    this.dataDocumentDetail = response.data || null;
                    this.isLoading = false;
                    this.documentTypeCode = this.document?.documentTypeCode;
                    console.log('dataDocumentDetail', this.dataDocumentDetail);
                    this.changeDetectorRef.markForCheck();
                },
                error: (error) => {
                    console.error('Error fetching document detail:', error);
                    this.dataDocumentDetail = null;
                    this.isLoading = false;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
}
