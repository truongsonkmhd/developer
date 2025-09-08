import { CommonModule } from '@angular/common';
import { Component, ViewChild } from '@angular/core';
import { FormControl } from '@angular/forms';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatDrawer, MatSidenavModule } from '@angular/material/sidenav';
import { RouterOutlet } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { TermModel } from 'app/models/Term.Model';
import { QuanLyDieuKhoanService } from './quan-ly-dieu-khoan.service';
import { takeUntil } from 'rxjs';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';

@Component({
    selector: 'app-quan-ly-dieu-khoan',
    templateUrl: './quan-ly-dieu-khoan.component.html',
    styleUrls: ['./quan-ly-dieu-khoan.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        RouterOutlet,
        MatPaginatorModule,
        MatSidenavModule,
        MatTableModule,
        MatTooltipModule,
    ],
})
export class QuanLyDieuKhoanComponent extends BaseComponent {
    @ViewChild('matDrawer', { static: true }) _detailDrawer: MatDrawer;
    displayColumn: string[] = [
        'stt',
        'description',
        'content',
        'isApplyInNSW',
        'syncNSWTime',
        'thaotac',
    ];
    isCreating: boolean = false;
    isDeletedView: boolean = false;
    length: number = 0;
    pageIndex: number = 0;
    searchObj: any = {
        isDeleted: false,
    };
    stt: number = 0;
    searchControl = new FormControl('');
    selectedTerm: TermModel = null;
    terms: TermModel[] = [];
    constructor(private _quanLyDieuKhoanService: QuanLyDieuKhoanService) {
        super();
    }
    ngOnInit(): void {
        this._quanLyDieuKhoanService.terms
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe({
                next: (response: any) => {
                    if (response.status) {
                        this.terms = response.data;
                        this.length = response.totalRecord;
                    }
                    this.changeDetectorRef.markForCheck();
                },
            });
        this._detailDrawer.openedChange.subscribe((opened) => {
            if (!opened) {
                this.selectedTerm = null;
                this.changeDetectorRef.markForCheck();
            }
        });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    activatedView() {
        this.isDeletedView = false;
        this.searchObj.isDeleted = this.isDeletedView;
        this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    btnAdd() {
        if (this.isCreating) return;
        this.isCreating = true;
        this._quanLyDieuKhoanService.editMode.next(true);
        this._quanLyDieuKhoanService.term.next(null);
        this._router.navigate(['create'], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    btnSearch() {
        this.searchObj = {
            isDeleted: this.isDeletedView,
            description: this.searchControl.value?.trim(),
            content: this.searchControl.value?.trim(),
        };
        this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    btnSync(term: TermModel) {
        this._quanLyDieuKhoanService.syncTerm(term.id).subscribe({
            next: (response) => {
                this._toast.success(
                    this._translocoService.translate('processSuccess')
                );
                this.btnSearch();
            },
            error: (err) => {
                this._toast.error(this._translocoService.translate('fail'));
            },
        });
    }
    clickToDetail(term: TermModel) {
        this.isCreating = false;
        this._quanLyDieuKhoanService.editMode.next(false);
        this._router.navigate(['./', term.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: false,
            },
        });
    }
    clickToEdit(term: TermModel) {
        this._quanLyDieuKhoanService.term.next(null);
        this._quanLyDieuKhoanService.editMode.next(true);
        this.isCreating = false;
        this._router.navigate(['./', term.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    clickToDelete(term: TermModel) {
        this._quanLyDieuKhoanService
            .deleteTerm(term.id)
            .subscribe((response) => {
                if (response.status) {
                    this._toast.success(response.message);
                }
                this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
            });
    }
    deletedView() {
        this.isDeletedView = true;
        this.searchObj.isDeleted = this.isDeletedView;
        this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }

    getDataPaging(event: PageEvent) {
        this._quanLyDieuKhoanService
            .searchAllTerms(this.searchObj, event)
            .subscribe();
    }
    onBackdropClicked() {
        this._router.navigate(['./'], { relativeTo: this._route });
        this.isCreating = false;
        // Mark for check
        this.changeDetectorRef.markForCheck();
    }
}
