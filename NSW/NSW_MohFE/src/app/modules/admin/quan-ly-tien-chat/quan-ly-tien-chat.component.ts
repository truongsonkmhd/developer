import { MatTooltipModule } from '@angular/material/tooltip';
import { FormControl } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Component, ViewChild } from '@angular/core';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatDrawer, MatSidenavModule } from '@angular/material/sidenav';
import { MatTableModule } from '@angular/material/table';
import { RouterOutlet } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDrugPrecursorModel } from 'app/models/DrugPrecursor.Model';
import { trimEnd } from 'lodash';
import { QuanLyTienChatService } from './quan-ly-tien-chat.service';
import { takeUntil } from 'rxjs';

@Component({
    selector: 'app-quan-ly-tien-chat',
    templateUrl: './quan-ly-tien-chat.component.html',
    styleUrls: ['./quan-ly-tien-chat.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatSidenavModule,
        MatTableModule,
        RouterOutlet,
        MatPaginatorModule,
        MatTooltipModule,
    ],
})
export class QuanLyTienChatComponent extends BaseComponent {
    @ViewChild('matDrawer', { static: true }) _detailDrawer: MatDrawer;
    displayComlumn: string[] = [
        'stt',
        'casCode',
        'hsCode',
        'drugPrecursorType',
        'tenKhoaHoc',
        'tenTiengAnh',
        'tenTiengViet',
        'formulaChemical',
        'thaotac',
    ];
    isCreating: boolean = false;
    isDeletedView: boolean = false;
    lengthTC: number = 0;
    searchObj: IDrugPrecursorModel = {
        isDeleted: false,
    };
    searchControl = new FormControl('');
    tienChats: IDrugPrecursorModel[] = [];
    constructor(private _quanLyTienChatService: QuanLyTienChatService) {
        super();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this._quanLyTienChatService.tienChats
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.tienChats = response.data;
                    this.lengthTC = response.totalRecord;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    activatedView() {
        this.isDeletedView = false;
        this.searchObj.isDeleted = this.isDeletedView;
        this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    btnSyncToNSW() {
        this._quanLyTienChatService.syncTienChat().subscribe({
            next: (response) => {
                if (response.status) {
                    this._toast.success(
                        this._translocoService.translate('sync_success')
                    );
                }
                this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
            },
            error: (err) => {
                this._toast.error(this._translocoService.translate('sync_fail'));
            },
        });
    }
    btnSearch() {
        this.searchObj = {
            isDeleted: this.isDeletedView,
            casCode: this.searchControl.value?.trim(),
            hsCode: this.searchControl.value?.trim(),
            iupacName: this.searchControl.value?.trim(),
            englishName: this.searchControl.value?.trim(),
            vietNameseName: this.searchControl.value?.trim(),
            formulaChemical: this.searchControl.value?.trim(),
            describe: this.searchControl.value?.trim(),
        };
        this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    btnAdd() {
        if (this.isCreating) return;
        this.isCreating = true;
        this._quanLyTienChatService.editMode.next(true);
        this._quanLyTienChatService.tienChat.next(null);
        this._router.navigate(['create'], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    clickToDetailTienChat(tienChat: IDrugPrecursorModel) {
        this.isCreating = false;
        this._quanLyTienChatService.editMode.next(false);
        this._router.navigate(['./', tienChat.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: false,
            },
        });
    }
    clickToEdit(tienChat: IDrugPrecursorModel) {
        this._quanLyTienChatService.tienChat.next(null);
        this._quanLyTienChatService.editMode.next(true);
        this.isCreating = false;
        this._router.navigate(['./', tienChat.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    clickToDelete(tienChat: IDrugPrecursorModel) {
        this._quanLyTienChatService
            .deleteTienChat(tienChat.id)
            .subscribe((response: any) => {
                this._toast.success(response.message);
                this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
            });
    }
    clickToRestore(tienChat: IDrugPrecursorModel) {
        this._quanLyTienChatService
            .restoreTienChat(tienChat.id)
            .subscribe((response) => {
                this.activatedView();
            });
    }
    deletedView() {
        this.isDeletedView = true;
        this.searchObj.isDeleted = this.isDeletedView;
        this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    getDataPaging(event: PageEvent) {
        this._quanLyTienChatService
            .searchAllTienChat(this.searchObj, event)
            .subscribe({
                error: (err) => {
                    this.tienChats = [];
                    this.lengthTC = 0;
                    this._toast.error(err.message);
                    this.changeDetectorRef.markForCheck();
                },
            });
    }
    onBackdropClicked() {
        this._router.navigate(['./'], { relativeTo: this._route });
        this.isCreating = false;
        // Mark for check
        this.changeDetectorRef.markForCheck();
    }
}
