import { CommonModule } from '@angular/common';
import { Component, Inject, ViewChild } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { QuanLyHoSoService } from '../quan-ly-ho-so.service';
import { MatPaginator, MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { TranslocoService } from '@ngneat/transloco';

@Component({
    selector: 'app-popup-danh-sach-de-xuat',
    templateUrl: './popup-danh-sach-de-xuat.component.html',
    styleUrls: ['./popup-danh-sach-de-xuat.component.scss'],
    standalone: true,
    imports: [CommonModule, ShareModule, MatTableModule, MatPaginatorModule, MatTooltipModule],
})
export class PopupDanhSachDeXuatComponent extends BaseComponent {
    displayedColumns: string[] = [
        // 'stt',
        'title',
        'content',
        'userName',
        'processingTime',
    ];
    dataSource: any = [];
    dataSourceAll: any[] = [];
    indexTable: number = -1;
    lengthRequests: number = 0;
    lengthCurrentPage: number = 1;
    lengthRequestHistory: number = 0;
    lengthMaxPage: number = 0;
    selectedRequest: any;
    requestDocumentLicense: any[] = [];
    selectedRowIndex: number | null = null;

    @ViewChild(MatPaginator, { static: true }) paginator: MatPaginator;

    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private dialogRef: MatDialogRef<PopupDanhSachDeXuatComponent>,
        private _transloco: TranslocoService,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.getRequestLicense({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        // this.paginator._intl.nextPageLabel = this._transloco.translate('nextPage');
        // this.paginator._intl.previousPageLabel = this._transloco.translate('prePage');
        
        // this.paginator._intl.getRangeLabel = (page: number, pageSize: number, length: number) => {
        //     const start = page * pageSize + 1;
        //     const end = (page + 1) * pageSize;
        //     return ` ${start} - ${end} ${this._transloco.translate('ofPage')} ${length}`;
        //   };
    }
    getRequestLicense(event: PageEvent) {
        this._quanLyHoSoService
            .searchRequestDocumentLicense(this.data, {}, event)
            .subscribe((response) => {
                if (response.status) {
                    this.requestDocumentLicense = response.data;
                    this.requestDocumentLicense.forEach((ele) => {
                        this.dataSourceAll.push([]);
                    });
                    this.lengthCurrentPage = response.currentPage;
                    this.lengthRequests = response.totalRecord;
                    this.lengthMaxPage = this.requestDocumentLicense.length;
                } else {
                    this.requestDocumentLicense = [];
                    this.lengthRequests = 0;
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    clickFindById(request: any, index: number) {
        if (this.indexTable === index) {
            this.indexTable = -1;
        } else {
            this.selectedRowIndex = index;
            this.indexTable = index;
            this.selectedRequest = request;
            this.pagingRequestHistory({
                pageIndex: 0,
                pageSize: 10,
                length: 10,
            });
        }
    }
    pagingRequestHistory(event: PageEvent) {
        this._quanLyHoSoService
            .getRequestEditById(
                this.selectedRequest.id,
                this.selectedRequest.type,
                event
            )
            .subscribe((response) => {
                let stt = 0;
                this.dataSourceAll[this.indexTable] = response.data.filter(
                    (ele) => {
                        ele.stt = stt + 1;
                        stt++;
                        return ele;
                    }
                );
                this.dataSource = this.dataSourceAll[this.indexTable];
                this.lengthRequestHistory = response.totalRecord;
                this.changeDetectorRef.markForCheck();
            });
            
    }

    closePopup(result: any = false) {
        this.dialogRef.close(result);
    }
}
