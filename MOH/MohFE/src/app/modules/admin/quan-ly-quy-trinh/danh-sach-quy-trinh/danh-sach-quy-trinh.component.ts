import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { RouterLink } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { QuanLyQuyTrinhService } from '../quan-ly-quy-trinh.service';
import { takeUntil } from 'rxjs';
import { IProcessesModel, LoaiQuyTrinh } from 'app/models/Processes.Model';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { MatTableModule } from '@angular/material/table';
import { MatMenuModule } from '@angular/material/menu';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatTooltipModule } from '@angular/material/tooltip';
import { FormControl } from '@angular/forms';
import { Bm01Component } from 'app/common/van-ban/bm-01/bm-01.component';
import { Bm03Component } from 'app/common/van-ban/bm-03/bm-03.component';

@Component({
    selector: 'app-danh-sach-quy-trinh',
    standalone: true,
    imports: [
        CommonModule,
        RouterLink,
        ShareModule,
        MatTableModule,
        MatMenuModule,
        MatPaginatorModule,
        MatTooltipModule,
    ],
    templateUrl: './danh-sach-quy-trinh.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DanhSachQuyTrinhComponent extends BaseComponent {
    displayedColumns: string[] = [
        'stt',
        'code',
        'name',
        'loaiQuyTrinh',
        'thaotac',
    ];
    isDeletedView: boolean = false;
    loaiQuyTrinh = LoaiQuyTrinh;
    length: number = 0;
    pageIndex: number = 0;
    quyTrinhs: IProcessesModel[] = [];
    searchQuyTrinhObj: IProcessesModel = {};
    searchCtrl = new FormControl('');
    sortQuyTrinh: string = 'modifiedDate,desc';
    stt: number = 0;
    constructor(
        private _quanLyQuyTrinhService: QuanLyQuyTrinhService,
        private _fuseConfirmService: FuseConfirmationService,
        private _dialog: MatDialog,
    ) {
        super();
        this.pageIndex = this._route.snapshot.queryParamMap.get('pageIndex')
            ? parseInt(this._route.snapshot.queryParamMap.get('pageIndex'))
            : 0;
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        // this.quyTrinhs = [
        //     {
        //         id: 901289089012,
        //         tenQuyTrinh: 'Kiểm duyệt hồ sơ',
        //         ngayCapNhat: '20/05/2024',
        //         tenDonVi: 'Bộ Công Thương',
        //     },
        // ];
        this._quanLyQuyTrinhService.quyTrinhs
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.stt = this.pageIndex * 10;
                    this.quyTrinhs = response.data.filter((ele) => {
                        this.stt++;
                        ele.stt = this.stt;
                        return ele;
                    });
                    this.length = response.totalRecord;
                } else {
                    this.quyTrinhs = [];
                    this.length = 0;
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    btnSearchQuyTrinh() {
        this.searchQuyTrinhObj = {
            name: this.searchCtrl.value?.trim(),
            code: this.searchCtrl.value?.trim(),
            isDeleted: this.isDeletedView,
        };
        this.searchQuyTrinh({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    searchQuyTrinh(event: PageEvent) {
        this._quanLyQuyTrinhService
            .searchAllQuyTrinh(this.searchQuyTrinhObj, event, this.sortQuyTrinh)
            .subscribe();
    }
    clickToThemMoiQuyTrinh(loaiQuyTrinh: string) {
        this._router.navigate(['/quy-trinh/create'], {
            queryParams: {
                loaiQuyTrinh: loaiQuyTrinh,
            },
        });
    }
    clickToDeTailQuyTrinh(quyTrinh: IProcessesModel, isEdit: boolean = true) {
        this._quanLyQuyTrinhService.quyTrinh.next(null);
        this._router.navigate(['/quy-trinh', quyTrinh.id], {
            queryParams: {
                loaiQuyTrinh: quyTrinh.loaiQuyTrinh,
                editMode: isEdit,
            },
        });
    }
    clickToDelete(quyTrinh: IProcessesModel) {
        const dialogRef = this._fuseConfirmService.open({
            title: this._translocoService.translate('banCoChacChan'),
            message: quyTrinh.name,
        });
        dialogRef.afterClosed().subscribe((res) => {
            if (res) {
                this._quanLyQuyTrinhService
                    .deleteQuyTrinh(quyTrinh.id)
                    .subscribe(
                        (res) => {
                            if (res.status) {
                                this._toast.success(res.message);
                                this.searchQuyTrinh({
                                    pageIndex: 0,
                                    pageSize: 10,
                                    length: 10,
                                });
                            }
                        },
                        (err) => {
                            this._toast.error(err.message);
                        }
                    );
            }
        });
    }
    clickToRestore(quyTrinh: IProcessesModel) {
        const dialogRef = this._fuseConfirmService.open({
            title: this._translocoService.translate('banCoChacChan'),
            message: quyTrinh.name,
            actions: {
                confirm: {
                    label: this._translocoService.translate('restore'),
                },
            },
            icon: {
                color: 'primary',
            },
        });
        dialogRef.afterClosed().subscribe((res) => {
            if (res) {
                this._quanLyQuyTrinhService
                    .restoreQuyTrinh(quyTrinh.id)
                    .subscribe(
                        (res) => {
                            if (res.status) {
                                this._toast.success(res.message);
                                this.searchQuyTrinh({
                                    pageIndex: 0,
                                    pageSize: 10,
                                    length: 10,
                                });
                            }
                        },
                        (err) => {
                            this._toast.error(err.message);
                        }
                    );
            }
        });
    }
    activatedView() {
        this.isDeletedView = false;
        this.searchQuyTrinhObj.isDeleted = this.isDeletedView;
        this.searchQuyTrinh({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    deletedView() {
        this.isDeletedView = true;
        this.searchQuyTrinhObj.isDeleted = this.isDeletedView;
        this.searchQuyTrinh({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    // btnUpdateProfile() {
    //     const _dialogRef = this._dialog.open(Bm01Component, {
    //         width: '50vw',
    //     });
    //     _dialogRef.afterClosed().subscribe((result) => {
    //         console.log('result: ', result);
    //     });
    // }
}
