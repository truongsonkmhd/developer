import { CommonModule, DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { BaseComponent } from 'app/core/base/Base.component';
import {
    HinhThucHoSo,
    HinhThucValue,
    IDocumentModel,
    LoaiHoSoEnum,
} from 'app/models/Document.Model';
import { takeUntil } from 'rxjs';
import { QuanLyHoSoService } from '../../quan-ly-ho-so.service';
import { ShareModule } from 'app/core/share.module';
import { RouterModule } from '@angular/router';
import { FormBuilder, FormControl, UntypedFormGroup } from '@angular/forms';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { HttpClient } from '@angular/common/http';
import { PageDirect } from 'app/models/PageDirection.Model';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatMenuModule } from '@angular/material/menu';
import { MatDialog, MatDialogRef } from '@angular/material/dialog';
import { PopupXuLyHangLoatComponent } from '../../popup-xu-ly-hang-loat/popup-xu-ly-hang-loat.component';
import { LoaiQuyTrinh } from 'app/models/Processes.Model';
import {
    ActionCode,
    RoleStepInProcessXULY,
} from 'app/models/RoleStepInProcess.Model';
import { ViewLichSuHoSoComponent } from '../../view-lich-su-ho-so/view-lich-su-ho-so.component';
import { differenceInCalendarDays } from 'date-fns';

@Component({
    selector: 'app-danh-sach-ho-so',
    styleUrls: ['./danh-sach-ho-so.component.component.scss'],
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
        MatMenuModule,
        MatNativeDateModule,
    ],
    providers: [DatePipe],
    templateUrl: './danh-sach-ho-so.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DanhSachHoSoComponent extends BaseComponent {
    displayedColumns: string[] = [
        'stt',
        'loaiThuTuc',
        // 'purpose',
        'code',
        'companyName',
        'ngayTiepNhan',
        'ngayTra',
        'stepStatusName',
        'thaoTac',
    ];
    isNangCao: boolean = false;
    lengthHoso: number = 0;
    loaiHoSos = LoaiHoSoEnum;
    loaiQuyTrinh = LoaiQuyTrinh;
    hoSos: IDocumentModel[] = [];
    hinhThucs = HinhThucHoSo;
    hinhThucHoSo = HinhThucValue;
    stt: number = 0;
    searchForm: UntypedFormGroup;
    searchObject: IDocumentModel = {};
    searchControl = new FormControl('');
    searchLoaiThuTuc = new FormControl(null);
    searchTrangThai = new FormControl(null);
    actionCode = ActionCode;
    toolTipStatus = 'Duowng \r\n Tora ';
    pageIndex: number = 0;
    pageDir = PageDirect;
    isXuatNhapKhau: string = '';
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
            documentType: [null],
            stepStatus: [null],
            stepStatusName: [null],
            // tenTienChat: [''],
            purpose: [''],
            address: [''],
        });
        this.loadDocumentTypes();
        this.getAllStepStatus();
        this._quanLyHoSoService.hoSoXuLys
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
                // hinhThuc: this.isXuatNhapKhau,
            },
        });
        this.stt = this.pageIndex * 10;
        this._quanLyHoSoService
            .getHoSoCanXuLy(this.searchObject, event)
            .subscribe({
                error: () => {
                    this._quanLyHoSoService.hoSoXuLys.next([]);
                },
            });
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
        this._quanLyHoSoService
            .searchAllHoSoCanXuLy(this.searchObject, event)
            .subscribe({
                error: () => {
                    this._quanLyHoSoService.hoSoXuLys.next([]);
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
                code: this.searchControl.value?.trim(),
            };
            this.searchAllHoSoPaging({
                pageIndex: 0,
                pageSize: 10,
                length: 10,
            });
        }
    }
    btnClear() {
        this.searchForm.reset();
        this.searchLoaiThuTuc.reset();
        this.searchTrangThai.reset();
    }
    btnXuLyHangLoat(action: string, title) {
        // this.searchObject.hinhThuc = this.isXuatNhapKhau;
        const _dialogRef = this._dialog.open(PopupXuLyHangLoatComponent, {
            width: '80vw',
            data: {
                action: action,
                loaiQuyTrinh: this.loaiQuyTrinh.XULY,
                title: title,
                // type: this.isXuatNhapKhau,
            },
            disableClose: true,
            panelClass: 'overflow-auto',
        });

        _dialogRef.afterClosed().subscribe((result) => {
            this.btnSearch();
        });
    }
    btnOpenLichSu(element: IDocumentModel) {
        this._dialog.open(ViewLichSuHoSoComponent, {
            width: '80vw',
            data: element,
            disableClose: true,
            panelClass: 'overflow-auto',
        });
    }
    clickToXuLyHoSo(hoSo: IDocumentModel) {
        this._quanLyHoSoService.document.next(null);
        this._router.navigate([`ho-so/can-xu-ly`, hoSo.id], {
            queryParams: {
                pageIndex: this.pageIndex,
                pageBack: this.pageDir.CANXULY,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });
    }
    clickToViewHoSo(hoSo: IDocumentModel) {
        this._quanLyHoSoService.document.next(null);
        this._router.navigate([`ho-so/can-xu-ly/detail`], {
            queryParams: {
                pageIndex: this.pageIndex,
                pageBack: this.pageDir.CANXULY,
                // hinhThuc: this.isXuatNhapKhau,
                id: hoSo.id,
            },
        });
    }

    isNearDeadline(document: IDocumentModel): boolean {
        const currentTime = new Date();
        const difference = differenceInCalendarDays(
            new Date(document?.processDeadlineTime),
            currentTime
        );
        return difference <= 2 && difference >= 0;
    }

    isOverdue(document: IDocumentModel): boolean {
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
        this._router.navigate(['/ho-so/can-xu-ly'], {
            queryParams: {
                pageIndex: 0,
                // hinhThuc: type,
            },
        });
        this.btnSearch();
    }
}
