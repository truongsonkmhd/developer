import { CommonModule, DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { FormBuilder, FormControl, UntypedFormGroup } from '@angular/forms';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatMenuModule } from '@angular/material/menu';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterModule } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDocumentModel, LoaiThuTuc } from 'app/models/Document.Model';
import { PageDirect } from 'app/models/PageDirection.Model';
import { ActionCode } from 'app/models/RoleStepInProcess.Model';
import { ViewLichSuHoSoComponent } from 'app/modules/quan-ly-ho-so/view-lich-su-ho-so/view-lich-su-ho-so.component';
import { differenceInCalendarDays } from 'date-fns';
import { takeUntil } from 'rxjs';
import { DoanhNghiepService } from '../doanh-nghiep.service';
import { PopupKetquaComponent } from '../popup-ketqua/popup-ketqua.component';
import { ThanhToanComponent } from '../thanh-toan/thanh-toan.component';
import { ConfirmDialogComponent } from 'app/modules/quan-ly-ho-so/ho-so-can-xu-ly/xu-ly-ho-so/confirm-dialog/confirm-dialog.component';
import { content } from '../../../../../tailwind.config';

@Component({
    selector: 'app-don-thutuc',
    templateUrl: './don-thutuc.component.html',
    styleUrls: ['./don-thutuc.component.scss'],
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
        MatDialogModule,
    ],
    providers: [DatePipe],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DonThutucComponent extends BaseComponent {
    displayedColumns: string[] = [
        'stt',
        'maThuTuc',
        'tenThuTuc',
        'nswCode', // Mã hồ sơ
        // 'loaiThuTuc',
        'companyName',
        'ngayNop',
        // 'ngayTiepNhan',
        'ngayTra',
        'stepStatusName',
        'ketQua',
        'thaoTac',
    ];
    isNangCao: boolean = false;
    lengthHoso: number = 0;
    hoSos: IDocumentModel[] = [];
    stt: number = 0;
    searchForm: UntypedFormGroup;
    searchObject: IDocumentModel = {};
    searchControl = new FormControl('');
    actionCode = ActionCode;
    toolTipStatus = 'Duowng \r\n Tora ';

    pageIndex: number = 0;
    pageDir = PageDirect;
    loaiThuTuc = LoaiThuTuc;
    lastPageEvent!: PageEvent;
    statusDocument: string = '';
    constructor(
        private _doanhNghiepService: DoanhNghiepService,
        private _formBuilder: FormBuilder,
        private _dialog: MatDialog
    ) {
        super();
        // this.getHoSoPaging({ pageIndex: 0, pageSize: 10, length: 10 });
        this.pageIndex = this._route.snapshot.queryParamMap.get('pageIndex')
            ? parseInt(this._route.snapshot.queryParamMap.get('pageIndex'))
            : 0;
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.searchForm = this._formBuilder.group({
            tenThuTuc: [''],
            nswCode: [''],
            loaiThuTuc: [null],
            companyName: [''],
            address: [''],
            receiveTime: [null],
            receiveTime_End: [null],
            stepStatusName: [null],
        });
        this._doanhNghiepService.hoSoXuLys
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((hoSos: any) => {
                if (hoSos && hoSos.data) {
                    this.stt = this.pageIndex * 10;
                    this.hoSos = hoSos.data.filter((ele) => {
                        this.stt++;
                        ele.stt = this.stt;
                        return ele;
                    });
                    console.log(this.hoSos);
                    this.lengthHoso = hoSos.totalRecord;
                } else {
                    this.hoSos = [];
                    this.lengthHoso = 0;
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    onPageChange(event: PageEvent): void {
        this.pageIndex = event.pageIndex;
        if (this.isNangCao) {
            this.getHoSoPaging(event);
        } else {
            this.searchAllHoSoPaging(event);
        }
    }
    // getHoSoPaging(event: PageEvent) {
    //     this.pageIndex = event.pageIndex;
    //     this.stt = this.pageIndex * 10;

    //     const page = event.pageIndex;
    //     const size = event.pageSize;
    //     const sort = ['modifiedDate,desc'];

    //     const dto = {
    //         id: null,
    //         companyName: this.searchForm.get('companyName')?.value,
    //         companyCode: null,
    //         companyFax: null,
    //         address: this.searchForm.get('address')?.value,
    //         nswCode: this.searchForm.get('nswCode')?.value,
    //         status: {
    //             id: null,
    //             name: this.searchForm.get('stepStatusName')?.value,
    //             code: null,
    //         },
    //         tenThuTuc: this.searchForm.get('tenThuTuc')?.value,
    //         loaiThuTuc: this.searchForm.get('loaiThuTuc')?.value,
    //         processDeadlineTime: null,
    //         receiveTime: null,
    //         histories: null,
    //         docAttachmentLists: null,
    //     };

    //     this._doanhNghiepService
    //         .searchThuTuc(
    //             dto,
    //             this.searchForm.get('receiveTime')?.value,
    //             this.searchForm.get('receiveTime_End')?.value,
    //             { page, size, sort }
    //         )
    //         .subscribe({
    //             error: () => {
    //                 this._doanhNghiepService.hoSoXuLys.next([]);
    //             },
    //         });
    // }
    getHoSoPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;
        this.stt = this.pageIndex * 10;
        this.hoSos = []; // Đặt lại danh sách hồ sơ
        this.lengthHoso = 0; // Đặt lại tổng số bản ghi

        const page = event.pageIndex;
        const size = event.pageSize;
        const sort = ['modifiedDate,desc'];

        const dto = {
            id: null,
            companyName: this.searchForm.get('companyName')?.value?.trim() || null,
            companyCode: null,
            companyFax: null,
            address: this.searchForm.get('address')?.value?.trim() || null,
            nswCode: this.searchForm.get('nswCode')?.value?.trim() || null,
            status: {
                id: null,
                name: this.searchForm.get('stepStatusName')?.value?.trim() || null,
                code: null,
            },
            tenThuTuc: this.searchForm.get('tenThuTuc')?.value?.trim() || null,
            loaiThuTuc: this.searchForm.get('loaiThuTuc')?.value || null,
            processDeadlineTime: null,
            receiveTime: null,
            histories: null,
            docAttachmentLists: null,
        };

        // Sử dụng giá trị Date trực tiếp từ form, không dùng toISOString()
        const receiveTime = this.searchForm.get('receiveTime')?.value
            ? new Date(this.searchForm.get('receiveTime')?.value)
            : null;
        const receiveTimeEnd = this.searchForm.get('receiveTime_End')?.value
            ? new Date(this.searchForm.get('receiveTime_End')?.value)
            : null;

        console.log('Dữ liệu tìm kiếm:', dto, receiveTime, receiveTimeEnd);

        this._doanhNghiepService
            .searchThuTuc(dto, receiveTime, receiveTimeEnd, { page, size, sort })
            .subscribe({
                next: (response) => {
                    console.log('Kết quả tìm kiếm:', response);
                    this._doanhNghiepService.hoSoXuLys.next(response);
                },
                error: (err) => {
                    console.error('Lỗi tìm kiếm:', err);
                    this._doanhNghiepService.hoSoXuLys.next([]);
                },
            });
    }
    searchAllHoSoPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;
        this.stt = this.pageIndex * 10;
        this.hoSos = [];
        this.lengthHoso = 0;

        const page = event.pageIndex;
        const size = event.pageSize;
        const sort = ['modifiedDate,desc'];

        this._doanhNghiepService
            .searchThuTucNormal(this.searchControl.value?.trim() || null, { page, size, sort })
            .subscribe({
                next: (response) => {
                    console.log('Kết quả tìm kiếm thông thường:', response);
                    this._doanhNghiepService.hoSoXuLys.next(response);
                },
                error: (err) => {
                    console.error('Lỗi tìm kiếm thông thường:', err);
                    this._doanhNghiepService.hoSoXuLys.next([]);
                },
            });
    }
    // đã sửa đổi, phải set lại cho pageIndex = 0
    btnSearch() {
        this.pageIndex = 0;
        const fakePageEvent: PageEvent = { pageIndex: 0, pageSize: 10, length: 0 };

        if (this.isNangCao) {
            this.getHoSoPaging(fakePageEvent);
        } else {
            this.searchAllHoSoPaging(fakePageEvent);
        }
    }
    btnClear() {
        this.searchForm.reset();
    }

    btnOpenLichSu(element: IDocumentModel) {
        this._dialog.open(ViewLichSuHoSoComponent, {
            width: '80vw',
            data: element,
            disableClose: true,
            panelClass: 'overflow-auto',
        });
    }

    clickToXuLyHoSo(thuTuc: IDocumentModel) {
        const dialogRef = this._dialog.open(ThanhToanComponent, {
            width: '80vw',
            data: thuTuc,
            disableClose: true,
            panelClass: 'overflow-auto',
        });
        dialogRef.afterClosed().subscribe(() => {
            this.btnSearch();
        });
    }

    clickToDuplicate(thuTuc: IDocumentModel) {
        const fakePageEvent: PageEvent = {
            pageIndex: 0,
            pageSize: 10,
            length: 0,
        };

        const dialogRef = this._dialog.open(ConfirmDialogComponent, {
            width: '400px',
            data: {
                title: 'Xác nhận tạo bản sao',
                content: `Bạn có chắc muốn tạo bản sao hồ sơ "${thuTuc.nswCode}" không?`,
            },
        });

        dialogRef.afterClosed().subscribe((result) => {
            if (result === true) {
                this._api.postEntity(
                    this._api.duplicateById(thuTuc.id),
                    null,
                    () => {
                        this._toast.success(this._translocoService.translate('taoBanSaoHoSoThanhCong'));
                        this.searchAllHoSoPaging(fakePageEvent);
                    },
                    (err) => {
                        this._toast.error(this._translocoService.translate('taoBanSaoHoSoThatBai'));
                        console.error(err);
                    }
                );
            }
        });
    }
    clickToDelete(thuTuc: IDocumentModel) {
        const fakePageEvent: PageEvent = {
            pageIndex: 0,
            pageSize: 10,
            length: 0,
        };

        const dialogRef = this._dialog.open(ConfirmDialogComponent, {
            width: '400px',
            data: {
                title: 'Xác nhận xóa',
                content: `Bạn có chắc muốn xóa hồ sơ "${thuTuc.companyName}" không?`,
                confirmText: 'Xóa',
                cancelText: 'Hủy',
            },
        });

        dialogRef.afterClosed().subscribe((result) => {
            if (result === true) {
                this._api.postEntity(
                    this._api.deleteById(thuTuc.id),
                    null,
                    (res) => {
                        if (res?.status) {
                            this._toast.success(
                                res.message || 'Xóa hồ sơ thành công!'
                            );
                            this.searchAllHoSoPaging(fakePageEvent);
                        } else {
                            this._toast.error(
                                res?.message || 'Xóa hồ sơ thất bại!'
                            );
                        }
                    },
                    () => {
                        this._toast.error('Có lỗi xảy ra khi xóa hồ sơ!');
                    }
                );
            }
        });
    }

    navigateToThuTuc(loaiThuTuc: string): void {
        const route = this.thuTucRouteMap[loaiThuTuc];
        localStorage.setItem('component', route);
        localStorage.removeItem('documentId');
        this._router.navigate([`/doanh-nghiep/xu-ly/${route}`]);
    }

    clickToViewHoSo(hoSo: IDocumentModel, status: string) {
        const route = this.thuTucRouteMap[hoSo.loaiThuTuc];
        localStorage.setItem('documentId', hoSo.id);
        localStorage.setItem('statusDocumentForView', status);
        if (route) {
            this._router.navigate([`/doanh-nghiep/xu-ly/${route}`, hoSo.id]);
        } else {
            // xử lý mặc định hoặc hiển thị thông báo
            console.warn(
                'Không có định tuyến cho loại thủ tục:',
                hoSo.loaiThuTuc
            );
        }
    }

    clickXemKetQua(document: IDocumentModel) {
        //
        const dialogRef = this._dialog.open(PopupKetquaComponent, {
            width: '80vw',
            data: {
                documentId: document.id,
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
}
