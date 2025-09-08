import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { QuanLyHoSoService } from '../../quan-ly-ho-so.service';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { RouterModule } from '@angular/router';
import { UntypedFormGroup, FormControl, FormBuilder } from '@angular/forms';
import {
    HinhThucValue,
    IDocumentModel,
    LoaiHoSoEnum,
} from 'app/models/Document.Model';
import { PageDirect } from 'app/models/PageDirection.Model';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { takeUntil } from 'rxjs';
import { ViewLichSuHoSoComponent } from '../../view-lich-su-ho-so/view-lich-su-ho-so.component';
import { MatDialog } from '@angular/material/dialog';

@Component({
    selector: 'app-danh-sach-ho-so-gui-de-xuat',
    templateUrl: './danh-sach-ho-so-gui-de-xuat.component.html',
    styleUrls: ['./danh-sach-ho-so-gui-de-xuat.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatPaginatorModule,
        RouterModule,
        MatTableModule,
        MatSelectModule,
        MatDatepickerModule,
        MatNativeDateModule,
    ],
})
export class DanhSachHoSoGuiDeXuatComponent extends BaseComponent {
    displayedColumns: string[] = [
        'stt',
        'loaiThuTuc',
        'purpose',
        'code',
        'companyName',
        'ngayTiepNhan',
        'ngayTra',
        'processername',
        'stepStatusName',
        'thaoTac',
    ];
    isNangCao: boolean = false;
    hoSos: IDocumentModel[] = [];
    lengthHoso: number = 0;
    loaiHoSos = LoaiHoSoEnum;
    stt: number = 0;
    searchForm: UntypedFormGroup;
    searchObject: IDocumentModel = {};
    searchControl = new FormControl('');
    searchLoaiHoSo = new FormControl(null);
    pageIndex: number = 0;
    pageDir = PageDirect;
    isHoSoDeXuat: boolean = true;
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
            stepStatus: [null],
            documentType: [null],
            address: [''],
            purpose: [''],
        });
        this.loadDocumentTypes();
        this.getAllStepStatus();
        this._quanLyHoSoService.hoSoCoYeuCauDeXuats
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
                // {
                //     name: 'tenTienChat',
                //     type: 'string',
                // },
                {
                    name: 'purpose',
                    type: 'string',
                },
                {
                    name: 'address',
                    type: 'string',
                },
            ]);
            this.searchObject.documentType = this.searchLoaiThuTuc.value ? {
                id: this.searchLoaiThuTuc.value
            } : null;
            this.searchObject.stepStatus = this.searchTrangThai.value ? {
                id: this.searchTrangThai.value
            } : null;
            this.getHoSoGuiDeXuatPaging({
                pageIndex: 0,
                pageSize: 10,
                length: 10,
            });
        } else {
            this.searchObject = {
                nswCode: this.searchControl.value?.trim(),
                address: this.searchControl.value?.trim(),
                companyName: this.searchControl.value?.trim(),
                purpose: this.searchControl.value?.trim(),
                code: this.searchControl.value?.trim(),
                // hinhThuc: this.isXuatNhapKhau,
            };
            this.searchAllHoSoGuiDeXuatPaging({
                pageIndex: 0,
                pageSize: 10,
                length: 10,
            });
        }
    }
    btnClear() {
        this.searchForm.reset();
        this.searchLoaiHoSo.reset();
        this.searchLoaiThuTuc.reset();
        this.searchTrangThai.reset();
    }
    btnOpenLichSu(element: IDocumentModel) {
        const dialogRef = this._dialog.open(ViewLichSuHoSoComponent, {
            width: '60vw',
            data: element,
            disableClose: true,
            panelClass: 'overflow-auto',
        });
    }
    clickToXuLyHoSo(hoSo: IDocumentModel) {
        this._quanLyHoSoService.document.next(null);
        this._router.navigate([`ho-so/da-cap-giay-phep`, hoSo.id], {
            queryParams: {
                pageIndex: this.pageIndex,
                pageBack: this.pageDir.DACAPGIAYPHEP,
                isHoSoDeXuat: true,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });
    }
    clickToViewHoSo(hoSo: IDocumentModel) {
        this._quanLyHoSoService.document.next(null);
        this._router.navigate([`ho-so/da-cap-giay-phep/detail`], {
            queryParams: {
                pageIndex: this.pageIndex,
                pageBack: this.pageDir.DACAPGIAYPHEP,
                isHoSoDeXuat: true,
                // hinhThuc: this.isXuatNhapKhau,
                id: hoSo.id,
            },
        });
    }
    onPageChange(event: PageEvent): void {
        if (this.isNangCao) {
            this.getHoSoGuiDeXuatPaging(event);
        } else {
            this.searchAllHoSoGuiDeXuatPaging(event);
        }
    }
    getHoSoGuiDeXuatPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;
        this._router.navigate([], {
            queryParams: {
                pageIndex: event.pageIndex,
                isHoSoDeXuat: true,
            },
        });
        this.stt = this.pageIndex * 10;
        this._quanLyHoSoService
            .getHoSoCoDeXuatGiayPhep(this.searchObject, event)
            .subscribe({
                error: (err) => {
                    this._quanLyHoSoService.hoSoCoYeuCauDeXuats.next([]);
                },
            });
    }
    searchAllHoSoGuiDeXuatPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;
        this._router.navigate([], {
            queryParams: {
                pageIndex: event.pageIndex,
                isHoSoDeXuat: true,
            },
        });
        this.stt = this.pageIndex * 10;
        this._quanLyHoSoService
            .searchAllHoSoCoDeXuatGiayPhep(this.searchObject, event)
            .subscribe({
                error: (err) => {
                    this._quanLyHoSoService.hoSoCoYeuCauDeXuats.next([]);
                },
            });
    }

    btnViewHoSoGuiDeXuat() {
        // this.isHoSoDeXuat = true;
        // this.getHoSoGuiDeXuatPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    btnViewHoSoCapPhep() {
        this._router.navigate(['/ho-so/da-cap-giay-phep'], {
            queryParams: {
                pageIndex: 0,
                isHoSoDeXuat: false,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });
        // this.searchObject.hinhThuc = this.isXuatNhapKhau;
        this._quanLyHoSoService
            .getHoSoDaCapGiayPhep(this.searchObject, {
                pageIndex: 0,
                pageSize: 10,
                length: 10,
            })
            .subscribe();
    }
}
