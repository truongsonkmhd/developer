import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { UntypedFormGroup, FormControl, FormBuilder } from '@angular/forms';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { RouterModule } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import {
    IDocumentModel,
    HinhThucHoSo,
    LoaiHoSoEnum,
    HinhThucValue,
} from 'app/models/Document.Model';
import { QuanLyHoSoService } from '../../quan-ly-ho-so.service';
import { takeUntil } from 'rxjs';
import { PageDirect } from 'app/models/PageDirection.Model';
import { MatDialog } from '@angular/material/dialog';
import { DanhSachHoSoGuiDeXuatComponent } from '../danh-sach-ho-so-gui-de-xuat/danh-sach-ho-so-gui-de-xuat.component';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { ViewLichSuHoSoComponent } from '../../view-lich-su-ho-so/view-lich-su-ho-so.component';
import { MatTooltipModule } from '@angular/material/tooltip';

@Component({
    selector: 'app-danh-sach-ho-so-cap-phep',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatPaginatorModule,
        RouterModule,
        MatTableModule,
        MatSelectModule,
        DanhSachHoSoGuiDeXuatComponent,
        MatNativeDateModule,
        MatDatepickerModule,
        MatTooltipModule,
    ],
    templateUrl: './danh-sach-ho-so-cap-phep.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DanhSachHoSoCapPhepComponent extends BaseComponent {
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
    isHoSoDeXuat: boolean = false;
    lengthHoso: number = 0;
    hoSoDaCapPheps: IDocumentModel[] = [];
    loaiHoSos = LoaiHoSoEnum;
    hinhThucs = HinhThucHoSo;
    stt: number = 0;
    searchForm: UntypedFormGroup;
    searchObject: IDocumentModel = {};
    searchControl = new FormControl('');
    searchLoaiHoSo = new FormControl(null);
    pageIndex: number = 0;
    pageDir = PageDirect;
    hinhThucHoSo = HinhThucValue;
    isXuatNhapKhau: string = '';
    loaiThuTucs: [];
    stepStatus: [];
    searchLoaiThuTuc = new FormControl(null);
    searchTrangThai = new FormControl(null);

    permissionData: {
        [key: string]: { isEditLicense: boolean; isRetrieveLicense: boolean };
    } = {};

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
        this.isHoSoDeXuat =
            this._route.snapshot.queryParamMap.get('isHoSoDeXuat') == 'true'
                ? true
                : false;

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
            stepStatusName: [null],
            address: [''],
            documentType: [null],
            stepStatus: [null],
            purpose: [''],
        });
        this.isHoSoDeXuat =
            this._route.snapshot.queryParamMap.get('isHoSoDeXuat') == 'true'
                ? true
                : false;
        this.loadDocumentTypes();
        this.getAllStepStatus();
        this._quanLyHoSoService.hoSoDaCapPheps
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((hoSos: any) => {
                this.isHoSoDeXuat =
                    this._route.snapshot.queryParamMap.get('isHoSoDeXuat') ==
                        'true'
                        ? true
                        : false;
                if (this.isHoSoDeXuat) {
                    this.getHoSoGuiDeXuatPaging({
                        pageIndex: 0,
                        pageSize: 10,
                        length: 10,
                    });
                } else {
                    if (hoSos && hoSos.status) {
                        this.stt = this.pageIndex * 10;

                        const documentIds = hoSos.data.map(
                            (ele: any) => ele.id
                        );

                        this.getPermissionEditRetrieveLicenses(documentIds);

                        this.hoSoDaCapPheps = hoSos.data.filter((ele) => {
                            this.stt++;
                            ele.stt = this.stt;
                            return ele;
                        });
                        this.lengthHoso = hoSos.totalRecord;
                    } else {
                        this.hoSoDaCapPheps = [];
                        this.lengthHoso = 0;
                    }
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
    getHoSoPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;
        this._router.navigate([], {
            queryParams: {
                pageIndex: event.pageIndex,
            },
        });
        this.stt = this.pageIndex * 10;

        // Lấy danh sách hồ sơ và xử lý documentIds
        this._quanLyHoSoService
            .getHoSoDaCapGiayPhep(this.searchObject, event)
            .subscribe();
    }

    searchAllHoSoPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;
        this._router.navigate([], {
            queryParams: {
                pageIndex: event.pageIndex,
            },
        });
        this.stt = this.pageIndex * 10;

        // Lấy danh sách hồ sơ và xử lý documentIds
        this._quanLyHoSoService
            .searchAllHoSoCoDaCapGiayPhep(this.searchObject, event)
            .subscribe();
    }

    getPermissionEditRetrieveLicenses(documentIds: any = []) {
        if (!documentIds.length) return;

        this._quanLyHoSoService
            .getPermissionEditRetrieveLicenses(documentIds)
            .subscribe({
                next: (response: any) => {
                    this.permissionData = response?.data;
                    this.changeDetectorRef.detectChanges();
                },
                error: (err) => {
                    console.error('Error fetching permissions:', err);
                },
            });
    }

    hasPermission(documentId: string): boolean {
        const permission = this.permissionData[documentId];
        return permission
            ? permission.isEditLicense || permission.isRetrieveLicense
            : false;
    }

    getHoSoGuiDeXuatPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;
        this._router.navigate([], {
            queryParams: {
                pageIndex: event.pageIndex,
                isHoSoDeXuat: this.isHoSoDeXuat,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });
        // this.searchObject.hinhThuc = this.isXuatNhapKhau;
        this.stt = this.pageIndex * 10;
        this._quanLyHoSoService
            .getHoSoCoDeXuatGiayPhep(this.searchObject, event)
            .subscribe();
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
    btnClear() {
        this.searchForm.reset();
        this.searchLoaiHoSo.reset();
        this.searchLoaiThuTuc.reset();
        this.searchTrangThai.reset();
    }
    btnViewHoSoGuiDeXuat() {
        this.isHoSoDeXuat = true;
        this.getHoSoGuiDeXuatPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    btnViewHoSoCapPhep() {
        this.isHoSoDeXuat = false;
        this.btnSearch();
    }
    btnOpenLichSu(element: IDocumentModel) {
        const dialogRef = this._dialog.open(ViewLichSuHoSoComponent, {
            width: '80vw',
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
                // hinhThuc: this.isXuatNhapKhau,
                id: hoSo.id,
            },
        });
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
        this._router.navigate(['/ho-so/da-cap-giay-phep'], {
            queryParams: {
                pageIndex: 0,
                isHoSoDeXuat: this.isHoSoDeXuat,
                // hinhThuc: type,
            },
        });
        if (this.isHoSoDeXuat) {
            this._quanLyHoSoService
                .getHoSoCoDeXuatGiayPhep(this.searchObject, {
                    pageIndex: 0,
                    pageSize: 10,
                    length: 10,
                })
                .subscribe();
        } else {
            this.btnSearch();
        }
    }
}
