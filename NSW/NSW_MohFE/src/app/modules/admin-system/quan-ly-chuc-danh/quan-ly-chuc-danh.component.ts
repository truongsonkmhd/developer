import { CommonModule } from '@angular/common';
import { Component, ViewChild } from '@angular/core';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatDrawer, MatSidenavModule } from '@angular/material/sidenav';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterOutlet, RouterLink } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IChucDanhModel } from 'app/models/ChucDanh.Model';
import { QuanLyChucDanhService } from './quan-ly-chuc-danh.service';
import { FormControl } from '@angular/forms';
import { takeUntil } from 'rxjs';
import { FuseConfirmationService } from '@fuse/services/confirmation';

@Component({
    selector: 'app-quan-ly-chuc-danh',
    templateUrl: './quan-ly-chuc-danh.component.html',
    styleUrls: ['./quan-ly-chuc-danh.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatSidenavModule,
        RouterOutlet,
        RouterLink,
        MatPaginatorModule,
        MatTableModule,
        MatTooltipModule,
    ],
})
export class QuanLyChucDanhComponent extends BaseComponent {
    @ViewChild('matDrawer', { static: true }) _detailDrawer: MatDrawer;
    displayColumn: string[] = [
        'stt',
        'code',
        'name',
        'textDeligateSign',
        'textRankSign',
        'thaotac',
    ];
    isCreating: boolean = false;
    length: number = 0;
    searchRankCtrl = new FormControl('');
    selectedRank: IChucDanhModel;
    searchRankObj: IChucDanhModel = {};
    ranks: IChucDanhModel[] = [];
    rank: IChucDanhModel = {};
    constructor(
        private _quanLyChucDanhService: QuanLyChucDanhService,
        private _fuseConfirm: FuseConfirmationService
    ) {
        super();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this._quanLyChucDanhService.ranks
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((result: any) => {
                if (result.status) {
                    this.isCreating = false;
                    this.length = result.totalRecord;
                    let i = 1;
                    this.ranks = result.data.filter((ele) => {
                        ele.stt = i;
                        i++;
                        return ele;
                    });
                } else {
                    this.length = 0;
                    this.ranks = [];
                }
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyChucDanhService.rank
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response) {
                    this.selectedRank = response.data;
                } else {
                    this.selectedRank = null;
                }
                this.changeDetectorRef.markForCheck();
            });

        this._detailDrawer.openedChange.subscribe((opened) => {
            if (!opened) {
                this.selectedRank = null;
                this.changeDetectorRef.markForCheck();
            }
        });
    }
    btnAddRank() {
        if (this.isCreating) return;
        this.isCreating = true;
        this._quanLyChucDanhService.editMode.next(true);
        this._quanLyChucDanhService.rank.next(null);
        this._router.navigate(['create'], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    btnSearch() {
        this.searchRankObj = {
            name: this.searchRankCtrl.value?.trim(),
            textDeligateSign: this.searchRankCtrl.value?.trim(),
            textRankSign: this.searchRankCtrl.value?.trim(),
            code: this.searchRankCtrl.value?.trim(),
            isDeleted: false,
        };
        this.searchRanks({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    clickToDetail(rank: IChucDanhModel) {
        this.isCreating = false;
        this._quanLyChucDanhService.editMode.next(false);
        this._router.navigate(['./', rank.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: false,
            },
        });
    }
    clickToEdit(rank: IChucDanhModel) {
        this._quanLyChucDanhService.rank.next(null);
        this._quanLyChucDanhService.editMode.next(true);
        this.isCreating = false;
        this._router.navigate(['./', rank.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    clickToDelete(rank: IChucDanhModel) {
        const dialogRef = this._fuseConfirm.open({
            title: this._translocoService.translate('banCoChacChan'),
            message: rank.name,
        });
        dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this._quanLyChucDanhService
                    .deleteRank(rank.id)
                    .subscribe((response: any) => {
                        if (response.status) {
                            this._toast.success(
                                this._translocoService.translate(
                                    response.message
                                )
                            );
                            this.onBackdropClicked();
                            this._quanLyChucDanhService
                                .getRanks(
                                    { isDeleted: false },
                                    { pageIndex: 0, pageSize: 10, length: 10 }
                                )
                                .subscribe();
                        }
                    });
            }
        });
    }
    searchRanks(event: PageEvent) {
        this._quanLyChucDanhService
            .getRanks(this.searchRankObj, event)
            .subscribe();
    }
    onBackdropClicked() {
        this._router.navigate(['./'], { relativeTo: this._route });
        this.isCreating = false;
        // Mark for check
        this.changeDetectorRef.markForCheck();
    }
}
