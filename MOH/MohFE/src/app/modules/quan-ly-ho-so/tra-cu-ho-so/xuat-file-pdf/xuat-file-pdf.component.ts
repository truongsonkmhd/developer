import { CommonModule, DatePipe } from '@angular/common';
import { Component, Inject } from '@angular/core';
import {
    MAT_DIALOG_DATA,
    MatDialog,
    MatDialogRef,
} from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatTableModule } from '@angular/material/table';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { HinhThucValue, IDocumentModel } from 'app/models/Document.Model';
import { FormBuilder, FormControl, FormGroup } from '@angular/forms';
import { debounceTime, takeUntil } from 'rxjs';
import { SelectionModel } from '@angular/cdk/collections';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatSelectModule } from '@angular/material/select';
import { HttpClient } from '@angular/common/http';
import { ILicenseModel } from 'app/models/Licenses.Model';
import { IDrugPrecursorModel } from 'app/models/DrugPrecursor.Model';
import { QuanLyHoSoService } from '../../quan-ly-ho-so.service';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';
import { MatMenuModule } from '@angular/material/menu';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { DateTime } from 'luxon';
import { PopupNhapThongTinXuatBCAComponent } from './nhap-thong-tin-xuat/nhap-thong-tin-xuat.component';
import { BlurFormatDateService } from 'app/services/blurFormatDate.service';

@Component({
    selector: 'app-xuat-file-pdf',
    templateUrl: './xuat-file-pdf.component.html',
    styleUrls: ['./xuat-file-pdf.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatDatepickerModule,
        MatNativeDateModule,
        MatSelectModule,
        MatCheckboxModule,
        MatMenuModule,
        MatTableModule,
        MatPaginatorModule,
    ],
    providers: [DatePipe],
})
export class PopupXuatFilePDFComponent extends BaseComponent {
    displayedColumns: string[] = [
        'select',
        'stt',
        'nswCode',
        'companyName',
        'licensedNumber',
        'issuedDate',
    ];
    hoSos: IDocumentModel[] = [];
    allHoSos: IDocumentModel[] = [];
    isLoading: boolean = false;
    length: number = 0;
    stt: number = 1;
    selectedHoso: any = {};
    searchCtrl = new FormControl('');
    searchObj: any = {};
    selection = new SelectionModel<IDocumentModel>(true, []);
    reasonAllCtrl = new FormControl('');
    pageIndex: number = 0;
    isExportedLicenseToPdfStr: number = 0; // Mặc định là 'Tất cả'
    selectedOption: string = 'tatCa';
    selectedOptionXNK: string = 'tatCaHoSo';
    isView: boolean = false;
    license: ILicenseModel | undefined;
    editDrugPrecursors: IDrugPrecursorModel[] = [];
    drugPrecursors: any[] = [];
    borderGates: any[] = [];
    ngayHetHanCtrl = new FormControl(null);
    soKyHieuCtrl = new FormControl();
    hinhThucHoSo = HinhThucValue;
    isXuatNhapKhau: string = null;
    type: string = '';
    startDateValue: DateTime | null = null;
    endDateValue: DateTime | null = null;
    startDateInValue: any | null = null;
    endDateInValue: any | null = null;
    displayDateValue: string = '';
    displayEndDateValue: string = '';
    checkAll: boolean = false;
    allSl: number = 0;
    currentPage: number = 0;
    isChiaSe: boolean = false;
    arrStringFormat: any[] = [];

    searchForm: FormGroup;

    constructor(
        private dialogRef: MatDialogRef<PopupXuatFilePDFComponent>,
        private _quanLyHoSoService: QuanLyHoSoService,
        private _blurFormatDateService: BlurFormatDateService,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private _httpClient: HttpClient,
        private _datePipe: DatePipe,
        private fb: FormBuilder,
        private _dialog: MatDialog
    ) {
        super();
        this.isChiaSe = this.data.chiaSe;
        this.searchObj = {
            companyName: this.searchCtrl.value?.trim(),
            licensedNumber: this.searchCtrl.value?.trim(),
            nswCode: this.searchCtrl.value?.trim(),
        };
        this.getHoSoPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.searchForm = this.fb.group({
            startDate: [null],
            endDate: [null],
        });

        this.reasonAllCtrl.valueChanges
            .pipe(debounceTime(500))
            .subscribe((newValue) => {
                this.hoSos.map((ele: any) => {
                    if (this.selectedHoso[ele.id]) {
                        ele.reason = newValue;
                    }
                });
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyHoSoService.hoSoXuLyHangLoat
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((hoSos: any) => {
                if (hoSos && hoSos.data) {
                    this.stt = this.pageIndex * 5;
                    this.currentPage = hoSos.currentPage;
                    this.hoSos = hoSos.data.map((ele) => {
                        this.stt++;
                        if (this.selectedHoso[ele.id]) {
                            return this.selectedHoso[ele.id];
                        }
                        ele.stt = this.stt;
                        ele.reason = '';
                        return ele;
                    });
                    this.length = hoSos.totalRecord;
                } else {
                    this.hoSos = [];
                    this.length = 0;
                }
                this.isLoading = false;
                this.changeDetectorRef.markForCheck();
            });
    }
    // btnSearch() {
    //     const convertToUTC = (date: DateTime | null): string | null => {
    //         if (date) {
    //             const dateObj = date.toJSDate();
    //             return new Date(dateObj.getTime()).toISOString();
    //         }
    //         return null;
    //     };

    //     this.startDateInValue = this.startDateValue;
    //     this.endDateInValue = this.endDateValue;

    //     let utcStartDate = convertToUTC(this.startDateValue);
    //     let utcEndDate = convertToUTC(this.endDateValue);
    //     if (utcEndDate) {
    //         const endDate = new Date(utcEndDate);
    //         endDate.setDate(endDate.getDate() + 1);
    //         utcEndDate = endDate.toISOString();
    //     }

    //     this.searchObj = {
    //         companyName: this.searchCtrl.value?.trim(),
    //         licensedNumber: this.searchCtrl.value?.trim(),
    //         nswCode: this.searchCtrl.value?.trim(),
    //         hinhThuc: this.isXuatNhapKhau,
    //         issuedDate_Start: utcStartDate,
    //         issuedDate_End: utcEndDate,
    //     };

    //     this.getHoSoPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    // }

    btnSearch() {
        let _obj: any = this._api.getValue(this.searchForm, [
            {
                name: 'startDate',
                type: 'date',
            },
            {
                name: 'endDate',
                type: 'dateEnd',
            },
        ]);

        this.searchObj = {
            companyName: this.searchCtrl.value?.trim(),
            licensedNumber: this.searchCtrl.value?.trim(),
            nswCode: this.searchCtrl.value?.trim(),
            // hinhThuc: this.isXuatNhapKhau,
            issuedDate_Start: _obj.startDate,
            issuedDate_End: _obj.endDate,
        };

        this.startDateInValue = _obj.startDate;
        this.endDateInValue = _obj.endDate;

        this.getHoSoPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }

    getHoSoPaging(event: PageEvent) {
        if (this.isLoading) return;
        this.isLoading = true;
        this.pageIndex = event.pageIndex;
        if (this.isChiaSe) {
            this._quanLyHoSoService
                .shareDataSearchAllDocumentLicensedAllUser(
                    this.isExportedLicenseToPdfStr,
                    this.searchObj,
                    event
                )
                .subscribe();
        } else {
            this._quanLyHoSoService
                .searchAllDocumentLicensedAllUser(
                    this.isExportedLicenseToPdfStr,
                    this.searchObj,
                    event
                )
                .subscribe();
        }
    }

    selectOption(value: number) {
        if (value === 0) {
            this.selectedOption = 'tatCa';
            this.isExportedLicenseToPdfStr = 0;
        } else if (value === 1) {
            this.selectedOption = 'daIn';
            this.isExportedLicenseToPdfStr = 1;
        } else if (value === 2) {
            this.selectedOption = 'chuaIn';
            this.isExportedLicenseToPdfStr = 2;
        }
        this.getHoSoPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }

    onSelectChange(selectedValue: string) {
        switch (selectedValue) {
            case 'tatCaHoSo':
                this.isXuatNhapKhau = null;
                break;
            case 'hoSoNhapKhau':
                this.isXuatNhapKhau = 'NhapKhau';
                break;
            case 'hoSoXuatKhau':
                this.isXuatNhapKhau = 'XuatKhau';
                break;
            default:
                console.log('Không có lựa chọn hợp lệ');
        }
    }

    closePopup(result: any = false) {
        if (this.isLoading) return;
        this.isLoading = true;
        this.dialogRef.close(result);
    }
    // selectRow(event, element) {
    //     this.selection.toggle(element.id);
    //     if (event.checked) {
    //         if (this.reasonAllCtrl.value) {
    //             element.reason = this.reasonAllCtrl.value;
    //         }
    //         this.selectedHoso[element.id] = element;
    //     } else {
    //         element.reason = '';
    //         delete this.selectedHoso[element.id];
    //     }
    // }

    btnXuatFilePdf() {
        if (!Object.keys(this.selectedHoso).length) {
            return this._toast.error(
                this._translocoService.translate('vuiLongChonHoSoCanIn')
            );
        }
        if (this.isLoading) return;
        this.isLoading = true;
        let documentIdsArray: string[] = [];

        for (const key of Object.keys(this.selectedHoso)) {
            documentIdsArray.push(key);
        }

        this.getPdfBase64OfDocuments(documentIdsArray);
    }

    exportBCA() {
        if (!Object.keys(this.selectedHoso).length) {
            return this._toast.error(
                this._translocoService.translate('vuiLongChonHoSoCanIn')
            );
        }

        if (!this.startDateInValue || !this.endDateInValue) {
            return this._toast.error(
                'Yêu cầu chọn ngày cấp phép từ ngày, đến ngày'
            );
        }

        if (this.startDateInValue > this.endDateInValue) {
            return this._toast.error(
                'Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc'
            );
        }

        if (this.isLoading) return;
        this.isLoading = true;
        let documentIdsArray: string[] = [];

        for (const key of Object.keys(this.selectedHoso)) {
            documentIdsArray.push(key);
        }
        const _dialogRef = this._dialog.open(
            PopupNhapThongTinXuatBCAComponent,
            {
                width: '60vw',
                data: {
                    // type: this.isXuatNhapKhau,
                },
                disableClose: true,
                panelClass: 'overflow-auto',
            }
        );
        _dialogRef.afterClosed().subscribe((result) => {
            this.isLoading = false;
            this.getExportWordBCAOfDocuments(
                documentIdsArray,
                // result.soCongVan,
                result.selectedUser.id
            );
        });
    }

    exportWord() {
        if (!Object.keys(this.selectedHoso).length) {
            return this._toast.error(
                this._translocoService.translate('vuiLongChonHoSoCanIn')
            );
        }
        if (this.isLoading) return;
        this.isLoading = true;
        let documentIdsArray: string[] = [];

        for (const key of Object.keys(this.selectedHoso)) {
            documentIdsArray.push(key);
        }

        this.getExportWordOfDocuments(documentIdsArray);
    }

    exportPdf() {
        if (!Object.keys(this.selectedHoso).length) {
            return this._toast.error(
                this._translocoService.translate('vuiLongChonHoSoCanIn')
            );
        }
        if (this.isLoading) return;
        this.isLoading = true;
        let documentIdsArray: string[] = [];

        for (const key of Object.keys(this.selectedHoso)) {
            documentIdsArray.push(key);
        }

        this.getExportPdfOfDocuments(documentIdsArray);
    }

    getPdfBase64OfDocuments(documentIds: string[]) {
        
        if (this.isChiaSe) {
            this._quanLyHoSoService
                .shareDataGetPdfBase64OfDocuments(documentIds)
                .subscribe({
                    next: (response) => {
                        this.isLoading = false;
                        this.previewFile(response.data.base64Content);
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                        this.isLoading = false;
                    },
                });
        } else {
            this._quanLyHoSoService
                .getPdfBase64OfDocuments(documentIds)
                .subscribe({
                    next: (response) => {
                        this.isLoading = false;
                        this.previewFile(response.data.base64Content);
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                        this.isLoading = false;
                    },
                });
        }
    }

    previewFile(file: string) {
        const dialogView = this._dialog.open(ViewPdfComponent, {
            width: '80vw',
            data: {
                base64Pdf: file,
            },
        });
        dialogView.afterClosed().subscribe((result) => {
            console.log('result: ', result);
        });
    }

    getExportWordBCAOfDocuments(documentIds: string[], userId: string) {
        const startDateValue = this.searchForm.get('startDate')?.value;
        const endDateValue = this.searchForm.get('endDate')?.value;

        const startDate = startDateValue ? new Date(startDateValue) : null;
        const endDate = endDateValue ? new Date(endDateValue) : null;

        if (startDate && endDate) {
            const startYear = startDate.getFullYear();
            const startMonth = String(startDate.getMonth() + 1).padStart(
                2,
                '0'
            );
            const startDay = String(startDate.getDate()).padStart(2, '0');
            const startDateString = `${startYear}-${startMonth}-${startDay}`;

            const endYear = endDate.getFullYear();
            const endMonth = String(endDate.getMonth() + 1).padStart(2, '0');
            const endDay = String(endDate.getDate()).padStart(2, '0');
            const endDateString = `${endYear}-${endMonth}-${endDay}`;

            this._quanLyHoSoService
                .getExportWordBCAOfDocuments(
                    startDateString,
                    endDateString,
                    userId,
                    documentIds
                )
                .subscribe({
                    next: (response) => {
                        this.isLoading = false;
                        this.downloadWord(response.data);
                    },
                    error: (error) => {
                        console.error('Error fetching Word base64:', error);
                        this.isLoading = false;
                    },
                });
        } else {
            console.error('Start date or end date is missing');
        }
    }

    getExportWordOfDocuments(documentIds: string[]) {
        if (this.isChiaSe) {
            this._quanLyHoSoService
                .shareDataGetExportWordOfDocuments(documentIds)
                .subscribe({
                    next: (response) => {
                        this.isLoading = false;
                        this.downloadZip(response.data);
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                        this.isLoading = false;
                    },
                });
        } else {
            this._quanLyHoSoService
                .getExportWordOfDocuments(documentIds)
                .subscribe({
                    next: (response) => {
                        this.isLoading = false;
                        this.downloadZip(response.data);
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                        this.isLoading = false;
                    },
                });
        }
    }

    getExportPdfOfDocuments(documentIds: string[]) {
        if (this.isChiaSe) {
            this._quanLyHoSoService
                .shareDataGetExportPdfOfDocuments(documentIds)
                .subscribe({
                    next: (response) => {
                        this.isLoading = false;
                        this.downloadZip(response.data);
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                        this.isLoading = false;
                    },
                });
        } else {
            this._quanLyHoSoService
                .getExportPdfOfDocuments(documentIds)
                .subscribe({
                    next: (response) => {
                        this.isLoading = false;
                        this.downloadZip(response.data);
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                        this.isLoading = false;
                    },
                });
        }
    }

    downloadWord(base64Data: string) {
        const base64String = base64Data.split(',')[1] || base64Data;

        const byteCharacters = atob(base64String);
        const byteNumbers = new Array(byteCharacters.length);
        for (let i = 0; i < byteCharacters.length; i++) {
            byteNumbers[i] = byteCharacters.charCodeAt(i);
        }
        const byteArray = new Uint8Array(byteNumbers);

        const blob = new Blob([byteArray], {
            type: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        });

        const url = window.URL.createObjectURL(blob);

        const a = document.createElement('a');
        a.href = url;
        a.download = 'Công văn TB hồ sơ đã cấp phép.docx';
        document.body.appendChild(a);
        a.click();

        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);
    }

    downloadZip(base64Data: string) {
        const base64String = base64Data.split(',')[1] || base64Data;

        const binaryString = atob(base64String);

        const byteArray = new Uint8Array(binaryString.length);
        for (let i = 0; i < binaryString.length; i++) {
            byteArray[i] = binaryString.charCodeAt(i);
        }

        const blob = new Blob([byteArray], { type: 'application/zip' });

        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'Danh sách giấy phép.zip';
        document.body.appendChild(a);
        a.click();

        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);
    }

    btnChangeDocumentType(isXuatKhau: boolean = true) {
        let type = '';
        if (isXuatKhau) {
            type = this.hinhThucHoSo.NHAPKHAU;
            this.isXuatNhapKhau = this.hinhThucHoSo.NHAPKHAU;
        } else {
            type = this.hinhThucHoSo.XUATKHAU;
            this.isXuatNhapKhau = this.hinhThucHoSo.XUATKHAU;
        }
        this.searchObj.hinhThuc = type;
        this._quanLyHoSoService
            .searchAllDocumentLicensedAllUser(
                this.isExportedLicenseToPdfStr,
                this.searchObj,
                { pageIndex: 0, pageSize: 10, length: 10 }
            )
            .subscribe();
    }

    onDateChangeStartDate() {
        const startYear = this.startDateValue.year;
        const startMonth = String(this.startDateValue.month).padStart(2, '0');
        const startDay = String(this.startDateValue.day).padStart(2, '0');
        this.displayDateValue = `${startDay}/${startMonth}/${startYear}`;
    }

    onDateChangeEndDate() {
        const startYear = this.endDateValue.year;
        const startMonth = String(this.endDateValue.month).padStart(2, '0');
        const startDay = String(this.endDateValue.day).padStart(2, '0');
        this.displayEndDateValue = `${startDay}/${startMonth}/${startYear}`;
    }

    isAllSelected(): boolean {
        if (Object.keys(this.selectedHoso).length === 0) {
            return false;
        }

        const numSelected = Object.keys(this.selectedHoso).length;
        const numRows = this.allSl;

        return numSelected === numRows;
    }

    masterToggle() {
        if (this.isChiaSe) {
            this._quanLyHoSoService
                .shareDataSearchListAllDocumentLicensedAllUser(
                    this.isExportedLicenseToPdfStr,
                    this.searchObj
                )
                .subscribe({
                    next: (response) => {
                        this.allHoSos = response.data;

                        this.allSl = this.allHoSos.length;

                        if (this.isAllSelected()) {
                            this.selection.clear();
                            this.selectedHoso = {};
                            this.checkAll = false;
                        } else {
                            this.allHoSos.forEach((row) => {
                                this.selection.select(row);
                                this.selectedHoso[row.id] = row;
                            });
                            this.checkAll = true;
                        }

                        this.allHoSos.forEach((row) => {
                            if (!this.selection.isSelected(row)) {
                                delete this.selectedHoso[row.id];
                            }
                        });
                    },
                    error: (err) => {
                        console.error('Đã có lỗi xảy ra:', err);
                    },
                });
        } else {
            this._quanLyHoSoService
                .searchListAllDocumentLicensedAllUser(
                    this.isExportedLicenseToPdfStr,
                    this.searchObj
                )
                .subscribe({
                    next: (response) => {
                        this.allHoSos = response.data;

                        this.allSl = this.allHoSos.length;

                        if (this.isAllSelected()) {
                            this.selection.clear();
                            this.selectedHoso = {};
                            this.checkAll = false;
                        } else {
                            this.allHoSos.forEach((row) => {
                                this.selection.select(row);
                                this.selectedHoso[row.id] = row;
                            });
                            this.checkAll = true;
                        }

                        this.allHoSos.forEach((row) => {
                            if (!this.selection.isSelected(row)) {
                                delete this.selectedHoso[row.id];
                            }
                        });
                    },
                    error: (err) => {
                        console.error('Đã có lỗi xảy ra:', err);
                    },
                });
        }
    }

    isElementSelected(element: any): boolean {
        return !!this.selectedHoso[element.id];
    }

    selectRow(event: any, element: any) {
        if (event.checked) {
            this.selection.select(element);
            this.selectedHoso[element.id] = element;

            if (this.reasonAllCtrl.value) {
                element.reason = this.reasonAllCtrl.value;
            }

            if (!this.allHoSos.some((hoSo) => hoSo.id === element.id)) {
                this.allHoSos.push(element);
            }
        } else {
            this.selection.deselect(element);
            delete this.selectedHoso[element.id];

            element.reason = '';

            this.allHoSos = this.allHoSos.filter(
                (hoSo) => hoSo.id !== element.id
            );
        }
        this.checkAll = this.isAllSelected();
        this.changeDetectorRef.markForCheck();
    }

    blurDate(event, formGroup, formCtrlName, arrStringFormat) {
        this._blurFormatDateService.blurFormatDate(
            event,
            this[formGroup],
            formCtrlName,
            this[arrStringFormat]
        );
        this.btnSearch();
    }
}
