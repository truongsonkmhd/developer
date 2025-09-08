import { MatDrawer, MatSidenavModule } from '@angular/material/sidenav';
import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, ViewChild } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { FormControl } from '@angular/forms';
import { RouterOutlet } from '@angular/router';
import { IStepStatusModel } from 'app/models/StepStatus.Model';
import { QuanLyTrangThaiService } from './quan-ly-trang-thai.service';
import { takeUntil } from 'rxjs';
import { ShareModule } from 'app/core/share.module';
import { MatTableModule } from '@angular/material/table';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';

@Component({
    selector: 'app-quan-ly-trang-thai',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatSidenavModule,
        RouterOutlet,
        MatTableModule,
        MatPaginatorModule,
    ],
    templateUrl: './quan-ly-trang-thai.component.html',
    styleUrls: ['./quan-ly-trang-thai.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class QuanLyTrangThaiComponent extends BaseComponent {
    @ViewChild('matDrawer', { static: true }) _detailDrawer: MatDrawer;
    displayColumn: string[] = ['stt', 'code', 'name', 'thaotac'];
    isCreating: boolean = false;
    isDeletedView: boolean = false;
    length: number = 0;
    searchObj: IStepStatusModel = {};
    stepStatuses: IStepStatusModel[] = [];
    searchControl = new FormControl('');
    selectedTrangThai: IStepStatusModel = {};
    stt: number = 0;
    pageIndex: number = 0;
    constructor(
        private _quanLyTrangThaiService: QuanLyTrangThaiService,
        private _fuseConfirm: FuseConfirmationService
    ) {
        super();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this._quanLyTrangThaiService.stepStatuses
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((result: any) => {
                if (result.status) {
                    this.isCreating = false;
                    this.length = result.totalRecord;
                    this.stt = this.pageIndex * 10;
                    this.stepStatuses = result.data.filter((ele) => {
                        this.stt++;
                        ele.stt = this.stt;
                        return ele;
                    });
                } else {
                    this.length = 0;
                    this.stepStatuses = [];
                }
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyTrangThaiService.stepStatus
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response) {
                    this.selectedTrangThai = response.data;
                } else {
                    this.selectedTrangThai = null;
                }
                this.changeDetectorRef.markForCheck();
            });

        this._detailDrawer.openedChange.subscribe((opened) => {
            if (!opened) {
                this.selectedTrangThai = null;
                this.changeDetectorRef.markForCheck();
            }
        });
    }
    getTrangThaiPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;
        this.searchObj = {
            name: this.searchControl.value?.trim(),

            code: this.searchControl.value?.trim(),
            isDeleted: this.isDeletedView,
        };
        this._quanLyTrangThaiService
            .searchStepStatus(this.searchObj, event)
            .subscribe();
    }
    btnSearch() {
        this.searchObj = {
            name: this.searchControl.value?.trim(),

            code: this.searchControl.value?.trim(),
            isDeleted: this.isDeletedView,
        };
        this.getTrangThaiPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    btnAdd() {
        if (this.isCreating) return;
        this.isCreating = true;
        this._quanLyTrangThaiService.editMode.next(true);
        this._quanLyTrangThaiService.stepStatus.next(null);
        this._router.navigate(['create'], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    clickToDetail(stepStatus: IStepStatusModel) {
        this.isCreating = false;
        this._quanLyTrangThaiService.editMode.next(false);
        this._router.navigate(['./', stepStatus.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: false,
            },
        });
    }
    clickToEdit(stepStatus: IStepStatusModel) {
        this._quanLyTrangThaiService.stepStatus.next(null);
        this._quanLyTrangThaiService.editMode.next(true);
        this.isCreating = false;
        this._router.navigate(['./', stepStatus.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    clickToDelete(stepStatus: IStepStatusModel) {
        const dialogRef = this._fuseConfirm.open({
            title: this._translocoService.translate('banCoChacChan'),
            message: stepStatus.name,
        });
        dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this._quanLyTrangThaiService
                    .deleteStepStatus(stepStatus.id)
                    .subscribe((response: any) => {
                        if (response.status) {
                            this._toast.success(response.message);
                            // this.onBackdropClicked();
                            // this._quanLyTrangThaiService
                            //     .getStepStatus()
                            //     .subscribe();
                            this.getTrangThaiPaging({
                                pageIndex: 0,
                                pageSize: 10,
                                length: 10,
                            });
                        }
                    });
            }
        });
    }
    clickToRestore(trangThai: any) {
        this._quanLyTrangThaiService
            .restoreStepStatus(trangThai.id)
            .subscribe((response) => {
                this.activatedView();
                this._toast.success(
                    this._translocoService.translate('khoiPhucThanhCong')
                );
            });
    }
    activatedView() {
        this.isDeletedView = false;
        this.searchObj.isDeleted = this.isDeletedView;
        this.getTrangThaiPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    deletedView() {
        this.isDeletedView = true;
        this.searchObj.isDeleted = this.isDeletedView;
        this.getTrangThaiPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    onBackdropClicked() {
        this._router.navigate(['./'], { relativeTo: this._route });
        this.isCreating = false;
        // Mark for check
        this.changeDetectorRef.markForCheck();
    }
}
