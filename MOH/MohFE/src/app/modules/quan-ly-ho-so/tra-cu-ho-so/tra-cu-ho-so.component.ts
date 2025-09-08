import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { takeUntil } from 'rxjs';
import { QuanLyHoSoService } from '../quan-ly-ho-so.service';
import {
    HinhThucValue,
    IDocumentModel,
    LoaiHoSoEnum,
} from 'app/models/Document.Model';
import { FormBuilder, FormControl, UntypedFormGroup } from '@angular/forms';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MAT_DATE_LOCALE, MatNativeDateModule } from '@angular/material/core';
import { MatTableModule } from '@angular/material/table';
import { MatSelectModule } from '@angular/material/select';
import { MatTooltipModule } from '@angular/material/tooltip';
import { ViewLichSuHoSoComponent } from '../view-lich-su-ho-so/view-lich-su-ho-so.component';
import { PageDirect } from 'app/models/PageDirection.Model';
import { PopupXuatFilePDFComponent } from './xuat-file-pdf/xuat-file-pdf.component';
import { differenceInCalendarDays } from 'date-fns';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';

@Component({
    selector: 'app-tra-cu-ho-so',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatPaginatorModule,
        MatTableModule,
        MatSelectModule,
        MatTooltipModule,
        MatDatepickerModule,
        MatNativeDateModule,
        MatDialogModule,
    ],

    templateUrl: './tra-cu-ho-so.component.html',
    styleUrls: ['./tra-cu-ho-so.component.scss'],
    providers: [{ provide: MAT_DATE_LOCALE, useValue: 'en-Gb' }],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TraCuHoSoComponent extends BaseComponent {
    displayedColumns: string[] = [
        'stt',
        'loaiThuTuc',
        'code',
        'companyName',
        'ngayTiepNhan',
        'ngayTra',
        'processername',
        'stepStatusName',
        'thaoTac',
    ];
    lengthHoso: number = 0;
    loaiHoSos = LoaiHoSoEnum;
    hoSos: IDocumentModel[] = [];
    isNangCao: boolean = false;
    pageIndex: number = 0;
    pageDir = PageDirect;
    stt: number = 0;
    searchForm: UntypedFormGroup;
    searchObject: IDocumentModel = {};
    searchControl = new FormControl('');
    searchLoaiHoSo = new FormControl(null);
    hinhThucHoSo = HinhThucValue;
    isXuatNhapKhau: string = '';
    isChiaSe: boolean = false;
    searchLoaiThuTuc = new FormControl(null);
    searchTrangThai = new FormControl(null);
    loaiThuTucs: [];
    stepStatus: [];
    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private _dialog: MatDialog,
        private _formBuilder: FormBuilder
    ) {
        super();
        this.isXuatNhapKhau =
            this._route.snapshot.queryParamMap.get('hinhThuc') ??
            this.hinhThucHoSo.NHAPKHAU;

        this.pageIndex = this._route.snapshot.queryParamMap.get('pageIndex')
            ? parseInt(this._route.snapshot.queryParamMap.get('pageIndex'))
            : 0;

        // this.searchObject.hinhThuc = this.isXuatNhapKhau;
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.isChiaSe = this._router.url.includes('chia-se');
        if (this.isChiaSe) {
            this.displayedColumns = this.displayedColumns.filter(
                (col) =>
                    col !== 'processername' &&
                    col !== 'stepStatusName' &&
                    col !== 'ngayTiepNhan' &&
                    col !== 'ngayTra'
            );
        }
        this.searchForm = this._formBuilder.group({
            nswCode: [''],
            companyName: [''],
            receiveTime: [null],
            receiveTime_End: [null],
            loaiHoSo: [null],
            stepStatusName: [null],
            address: [''],
            documentType: [null],
            stepStatus: [null],
            purpose: [''],
        });
        this.loadDocumentTypes();
        this.getAllStepStatus();
        this._quanLyHoSoService.hoSos
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((hoSos: any) => {
                if (hoSos && hoSos.data) {
                    this.stt = this.pageIndex * 10;
                    this.hoSos = hoSos.data.filter((ele) => {
                        this.stt++;
                        ele.stt = this.stt;
                        return ele;
                    });
                    this.lengthHoso = hoSos.totalRecord;
                } else {
                    this.hoSos = [];
                    this.lengthHoso = 0;
                }

                this.changeDetectorRef.markForCheck();
            });
    }

    onPageChange(event: PageEvent): void {
        if (this.isNangCao) {
            this.getHoSoPaging(event);
        } else {
            this.searchAllHoSoPaging(event);
        }
    }

    getHoSoPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;

        this._router.navigate([], {
            queryParams: {
                pageIndex: event.pageIndex,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });
        this.stt = this.pageIndex * 10;
        if (this.isChiaSe) {
            this._quanLyHoSoService
                .searchHoSoChiaSe(this.searchObject, event)
                .subscribe();
        } else {
            this._quanLyHoSoService
                .searchHoSo(this.searchObject, event)
                .subscribe();
        }
    }
    searchAllHoSoPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;

        this._router.navigate([], {
            queryParams: {
                pageIndex: event.pageIndex,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });
        this.stt = this.pageIndex * 10;
        if (this.isChiaSe) {
            this._quanLyHoSoService
                .searchAllHoSoChiaSe(this.searchObject, event)
                .subscribe();
        } else {
            this._quanLyHoSoService
                .searchAllHoSo(this.searchObject, event)
                .subscribe();
        }
    }
    loadDocumentTypes() {
        this._quanLyHoSoService.getAllDocumentType(false)
            .subscribe((response: any) => {
                if (response && response.data) {
                    this.loaiThuTucs = response.data
                    this.changeDetectorRef.markForCheck();
                } else {
                    this.loaiThuTucs = []
                }
            });
    }
    getAllStepStatus() {
        this._quanLyHoSoService.getAllStepStatus(false)
            .subscribe((response: any) => {
                if (response && response.data) {
                    this.stepStatus = response.data
                    this.changeDetectorRef.markForCheck();
                } else {
                    this.stepStatus = []
                }
            });
    }
    btnClear() {
        this.searchForm.reset();
        this.searchLoaiHoSo.reset();
        this.searchLoaiThuTuc.reset();
        this.searchTrangThai.reset();
    }
    btnSearch() {
        if (this.isNangCao) {
            this.searchObject = this._api.getValue(this.searchForm, [
                {
                    name: 'nswCode',
                    type: 'string',
                },
                {
                    name: 'companyName',
                    type: 'string',
                },
                {
                    name: 'receiveTime',
                    type: 'date',
                },
                {
                    name: 'receiveTime_End',
                    type: 'dateEnd',
                },
                {
                    name: 'stepStatusName',
                },
                {
                    name: 'address',
                    type: 'string',
                },
                {
                    name: 'purpose',
                    type: 'string',
                },
            ]);
            this.searchObject.documentType = this.searchLoaiThuTuc.value ? {
                id: this.searchLoaiThuTuc.value
            } : null;
            this.searchObject.stepStatus = this.searchTrangThai.value ? {
                id: this.searchTrangThai.value
            } : null;
            this.getHoSoPaging({ pageIndex: 0, pageSize: 10, length: 10 });
        } else {
            this.searchObject = {
                nswCode: this.searchControl.value?.trim(),
                address: this.searchControl.value?.trim(),
                companyName: this.searchControl.value?.trim(),
                purpose: this.searchControl.value?.trim(),
                code: this.searchControl.value?.trim(),
            };
            this.searchAllHoSoPaging({
                pageIndex: 0,
                pageSize: 10,
                length: 10,
            });
        }
    }
    btnOpenLichSu(element: IDocumentModel) {
        this._dialog.open(ViewLichSuHoSoComponent, {
            width: '80vw',
            maxHeight: '90vh',
            data: element,
            disableClose: true,
            panelClass: 'overflow-auto',
        });
    }

    btnXuatFile() {
        const _dialogRef = this._dialog.open(PopupXuatFilePDFComponent, {
            width: '80vw',
            data: {
                type: this.isXuatNhapKhau,
                chiaSe: this.isChiaSe,
            },
            disableClose: true,
            panelClass: 'overflow-auto',
        });
        _dialogRef.afterClosed().subscribe((result) => {
            // if (this.isNangCao) {
            //     this.searchObject = this._api.getValue(this.searchForm, [
            //         {
            //             name: 'nswCode',
            //             type: 'string',
            //         },
            //         {
            //             name: 'companyName',
            //             type: 'string',
            //         },
            //         {
            //             name: 'receiveTime',
            //             type: 'date',
            //         },
            //         {
            //             name: 'receiveTime_End',
            //             type: 'dateEnd',
            //         },
            //         {
            //             name: 'stepStatusName',
            //         },
            //         {
            //             name: 'address',
            //             type: 'string',
            //         },
            //         {
            //             name: 'purpose',
            //             type: 'string',
            //         },
            //     ]);
            //     this.searchObject.loaiHoSo = this.searchLoaiHoSo.value;
            //     this.searchObject.hinhThuc = this.isXuatNhapKhau;
            // } else {
            //     this.searchObject = {
            //         nswCode: this.searchControl.value?.trim(),
            //         address: this.searchControl.value?.trim(),
            //         companyName: this.searchControl.value?.trim(),
            //         purpose: this.searchControl.value?.trim(),
            //         code: this.searchControl.value?.trim(),
            //         hinhThuc: this.isXuatNhapKhau,
            //     };
            // }
            // this.onPageChange({ pageIndex: 0, pageSize: 10, length: 10 });
        });
    }

    clickToViewHoSo(hoSo: IDocumentModel) {
        this._quanLyHoSoService.document.next(null);

        if (this.isChiaSe) {
            this.viewGiayPhep(hoSo);
        } else {
            this._router.navigate(['/ho-so/tra-cuu/detail'], {
                queryParams: {
                    pageIndex: this.pageIndex,
                    pageBack: this.pageDir.TRACUU,
                    // hinhThuc: this.isXuatNhapKhau,
                    id: hoSo.id,
                },
            });
        }
    }

    isNearDeadline(document: IDocumentModel): boolean {
        if (document?.isLicensed) {
            return false;
        }
        const currentTime = new Date();
        const difference = differenceInCalendarDays(
            new Date(document?.processDeadlineTime),
            currentTime
        );
        return difference <= 2 && difference >= 0;
    }

    isOverdue(document: IDocumentModel): boolean {
        if (document?.isLicensed) {
            return false;
        }
        const currentTime = new Date();
        if (!document?.processDeadlineTime) {
            return false;
        }

        return new Date(document.processDeadlineTime) < currentTime;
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
        // this.searchObject.hinhThuc = type;

        const targetUrl = this.isChiaSe ? '/ho-so/chia-se' : '/ho-so/tra-cuu';

        this._router.navigate([targetUrl], {
            queryParams: {
                pageIndex: 0,
                // hinhThuc: type,
            },
        });

        this.btnSearch();
    }

    viewGiayPhep(hoSo: IDocumentModel) {
        this._quanLyHoSoService.chiaSeLicenseByDocument(hoSo.id).subscribe({
            next: (response) => {
                this._quanLyHoSoService
                    .chiaSebase64FileService(response.data.idInFileServer)
                    .subscribe({
                        next: (response) => {
                            this.previewFile(
                                response.data,
                                response.data.licenseFileName
                            );
                        },
                        error: (error) => {
                            console.error('Error fetching PDF base64:', error);
                        },
                    });
            },
            error: (error) => {
                console.error('Error fetching PDF base64:', error);
            },
        });
    }

    previewFile(file: string, fileName: string) {
        const dialogView = this._dialog.open(ViewPdfComponent, {
            width: '80vw',
            data: {
                base64Pdf: file,
                title: fileName,
            },
        });
        dialogView.afterClosed().subscribe((result) => {
            console.log('result: ', result);
        });
    }
}
