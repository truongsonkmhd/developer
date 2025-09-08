import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { ShareModule } from './../../../core/share.module';
import { CommonModule } from '@angular/common';
import { Component, ElementRef, Inject, ViewChild } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { IDocumentModel } from 'app/models/Document.Model';
import { QuanLyHoSoService } from '../quan-ly-ho-so.service';
import {
    MatPaginator,
    MatPaginatorModule,
    PageEvent,
} from '@angular/material/paginator';
import { MatDrawer, MatSidenavModule } from '@angular/material/sidenav';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';
import { DocumentHistoryModel } from 'app/models/DocumentHistory.Model';
import { MatTooltipModule } from '@angular/material/tooltip';

@Component({
    selector: 'app-view-lich-su-ho-so',
    templateUrl: './view-lich-su-ho-so.component.html',
    styleUrls: ['./view-lich-su-ho-so.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTableModule,
        MatPaginatorModule,
        MatSidenavModule,
        ViewPdfComponent,
        MatTooltipModule,
    ],
})
export class ViewLichSuHoSoComponent extends BaseComponent {
    @ViewChild('paginator', { static: true }) paginator: MatPaginator;

    datasourceHis = new MatTableDataSource([]);
    displayColumnHis: string[] = [
        'stt',
        'title',
        'lydo',
        'processorName',
        'ngayxuly',
        'trangThaiXuLy',
        'fileName',
        'thaotac',
    ];
    document: IDocumentModel;
    isShowPreview: boolean = false;
    file: any;
    fileName: any;
    length: number = 0;
    stt: number = 1;
    isLoading: boolean = false;
    lengthHoso: number = 0;
    lichSus: DocumentHistoryModel[] = [];
    constructor(
        private dialogRef: MatDialogRef<ViewLichSuHoSoComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private _quanLyHoSoService: QuanLyHoSoService
    ) {
        super();
        this.document = this.data;
        this.getLichSuPaging();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void { }
    getLichSuPaging() {
        this._quanLyHoSoService
            .getHistoryByDocument(this.document.id, {
                pageIndex: 0,
                pageSize: 10,
                length: 10,
            })
            .subscribe((lichSus: any) => {
                if (lichSus.status) {
                    this.stt = 0;
                    this.processingData(lichSus);
                } else {
                    this.lichSus = [];
                    this.length = 0;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }

    downloadFile(documentAttachmentHistoryDTO: any): void {
        console.log('documentAttachmentHistoryDTO:', documentAttachmentHistoryDTO)
        console.log('File name:', documentAttachmentHistoryDTO?.fileName);
        console.log('File url:', documentAttachmentHistoryDTO?.fileUrl);

        if (
            !documentAttachmentHistoryDTO ||
            !documentAttachmentHistoryDTO.fileName
        ) {
            console.error('File information is missing.');
            return;
        }
        this._quanLyHoSoService
            .getBase64FileOfDocumentHistoryAttachment(
                documentAttachmentHistoryDTO.id
            )
            .subscribe({
                next: (response) => {
                    this.isLoading = false;
                    this.downloadFileFromBase64(
                        response.data,
                        documentAttachmentHistoryDTO.fileName,
                        documentAttachmentHistoryDTO.extension
                    );
                },
                error: (error) => {
                    console.error('Error fetching PDF base64:', error);
                    this.isLoading = false;
                },
            });
    }

    downloadFileFromBase64(
        base64Data: string,
        fileName: string,
        fileType: string
    ): void {
        const byteCharacters = atob(base64Data);
        const byteNumbers = new Array(byteCharacters.length);
        for (let i = 0; i < byteCharacters.length; i++) {
            byteNumbers[i] = byteCharacters.charCodeAt(i);
        }
        const byteArray = new Uint8Array(byteNumbers);
        const blob = new Blob([byteArray], { type: fileType });

        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = fileName;
        link.click();

        window.URL.revokeObjectURL(url);
    }

    getHoSoPaging(event: PageEvent) {
        this.stt = event.pageIndex * 10;
        this._quanLyHoSoService
            .getHistoryByDocument(this.document.id, event)
            .subscribe({
                next: (response) => {
                    this.processingData(response);
                },
                error: (err) => {
                    this._quanLyHoSoService.hoSos.next([]);
                },
            });
    }
    processingData(response) {
        this.lichSus = response.data.filter((ele) => {
            this.stt++;
            ele.stt = this.stt;
            return ele;
        });
        this.lengthHoso = response.totalRecord;
        this.changeDetectorRef.markForCheck();
    }
    clickToPreview(file) {
        this._quanLyHoSoService.base64FileService(file.idInFileServer).subscribe({
            next: (response) => {
                this.file = response.data;
                this.fileName = file.fileName;
                this.isShowPreview = true;
            },
            error: (error) => {
                console.error('Error fetching PDF base64:', error);
            },
        });
    }
    closePopup() {
        this.dialogRef.close();
    }
}
