import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { UntypedFormGroup, FormControl, FormBuilder } from '@angular/forms';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import {
    IDocumentModel,
    HinhThucHoSo,
    LoaiHoSoEnum,
    HinhThucValue,
} from 'app/models/Document.Model';
import { PageDirect } from 'app/models/PageDirection.Model';
import { takeUntil } from 'rxjs';
import { QuanLyHoSoService } from '../../quan-ly-ho-so.service';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterModule } from '@angular/router';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { ViewLichSuHoSoComponent } from '../../view-lich-su-ho-so/view-lich-su-ho-so.component';
import { MatDialog } from '@angular/material/dialog';
import { differenceInCalendarDays } from 'date-fns';

@Component({
    selector: 'app-danh-sach-ho-so-duoc-chia-se',
    templateUrl: './danh-sach-ho-so-duoc-chia-se.component.html',
    styleUrls: ['./danh-sach-ho-so-duoc-chia-se.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatPaginatorModule,
        RouterModule,
        MatTableModule,
        MatSelectModule,
        MatTooltipModule,
        MatDatepickerModule,
        MatNativeDateModule,
    ],
})
export class DanhSachHoSoDuocChiaSeComponent extends BaseComponent {
    displayedColumns: string[] = [
        'stt',
        'loaiThuTuc',
        // 'purpose',
        'code',
        'companyName',
        'ngayTiepNhan',
        'ngayTra',
        'processername',
        'stepStatusName',
        'thaoTac',
    ];
    isNangCao: boolean = false;
    lengthHoso: number = 0;
    loaiHoSos = LoaiHoSoEnum;
    hoSos: IDocumentModel[] = [];
    hinhThucs = HinhThucHoSo;
    stt: number = 0;
    searchForm: UntypedFormGroup;
    searchObject: IDocumentModel = {};
    searchControl = new FormControl('');
    searchLoaiHoSo = new FormControl(null);
    toolTipStatus = 'Duowng \r\n Tora ';
    pageIndex: number = 0;
    pageDir = PageDirect;
    hinhThucHoSo = HinhThucValue;
    isXuatNhapKhau: string = '';
    searchLoaiThuTuc = new FormControl(null);
    searchTrangThai = new FormControl(null);
    loaiThuTucs: [];
    stepStatus: [];
    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private _formBuilder: FormBuilder,
        private _dialog: MatDialog
    ) {
        super();
        // this.getHoSoPaging({ pageIndex: 0, pageSize: 10, length: 10 });
        this.pageIndex = this._route.snapshot.queryParamMap.get('pageIndex')
            ? parseInt(this._route.snapshot.queryParamMap.get('pageIndex'))
            : 0;

        this.isXuatNhapKhau =
            this._route.snapshot.queryParamMap.get('hinhThuc') ??
            this.hinhThucHoSo.NHAPKHAU;
        // this.searchObject.hinhThuc = this.isXuatNhapKhau;
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.searchForm = this._formBuilder.group({
            nswCode: [''],
            companyName: [''],
            receiveTime: [null],
            receiveTime_End: [null],
            loaiHoSo: [null],
            stepStatusName: [null],
            address: [''],
            stepStatus: [null],
            documentType: [null],
            purpose: [''],
        });
        this.loadDocumentTypes();
        this.getAllStepStatus();
        this._quanLyHoSoService.hoSoDuocChiaSes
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
            },
        });
        this.stt = this.pageIndex * 10;
        this._quanLyHoSoService
            .getHoSoDuocChiaSe(this.searchObject, event)
            .subscribe({
                error: (err) => {
                    this._quanLyHoSoService.hoSos.next([]);
                },
            });
    }
    searchAllHoSoPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;
        this._router.navigate([], {
            queryParams: {
                pageIndex: event.pageIndex,
            },
        });
        this.stt = this.pageIndex * 10;
        this._quanLyHoSoService
            .searchAllHoSoDuocChiaSe(this.searchObject, event)
            .subscribe({
                error: (err) => {
                    this._quanLyHoSoService.hoSos.next([]);
                },
            });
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
                // hinhThuc: this.isXuatNhapKhau,
            };
            this.searchAllHoSoPaging({
                pageIndex: 0,
                pageSize: 10,
                length: 10,
            });
        }
    }
    btnOpenLichSu(element: IDocumentModel) {
        const dialogRef = this._dialog.open(ViewLichSuHoSoComponent, {
            width: '80vw',
            data: element,
            disableClose: true,
            panelClass: 'overflow-auto',
        });
    }
    clickToViewHoSo(hoSo: IDocumentModel) {
        this._quanLyHoSoService.document.next(null);
        this._router.navigate([`ho-so/theo-doi/detail`], {
            queryParams: {
                pageIndex: this.pageIndex,
                pageBack: this.pageDir.THEODOI,
                // hinhThuc: this.isXuatNhapKhau,
                id: hoSo.id,
            },
        });
    }
    clickToXuLyHoSo(hoSo: IDocumentModel) {
        this._quanLyHoSoService.document.next(null);
        this._router.navigate([`ho-so/theo-doi`, hoSo.id], {
            queryParams: {
                pageIndex: this.pageIndex,
                pageBack: this.pageDir.THEODOI,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });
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
    btnClear() {
        this.searchForm.reset();
        this.searchLoaiThuTuc.reset();
        this.searchTrangThai.reset();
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
        this._router.navigate(['/ho-so/theo-doi'], {
            queryParams: {
                pageIndex: 0,
                // hinhThuc: type,
            },
        });
        this.btnSearch();
    }
}
