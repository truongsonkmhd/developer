import { CommonModule } from '@angular/common';
import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { NgxExtendedPdfViewerModule } from 'ngx-extended-pdf-viewer';
import { DoanhNghiepService } from '../doanh-nghiep.service';
import { takeUntil } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { PopupNhapLyDoXuLyComponent } from '../popup-nhap-ly-do-xu-ly/popup-nhap-ly-do-xu-ly.component';
import { MatDialog } from '@angular/material/dialog';

@Component({
    selector: 'app-yeu-cau-khac-phuc',
    templateUrl: './yeu-cau-khac-phuc.component.html',
    styleUrls: ['./yeu-cau-khac-phuc.component.scss'],
    standalone: true,
    imports: [
        MatSelectModule,
        ReactiveFormsModule,
        ShareModule,
        MatDatepickerModule,
        MatNativeDateModule,
        CommonModule,
        MatSnackBarModule,
        NgxExtendedPdfViewerModule,
    ],
})
export class YeuCauKhacPhucComponent extends BaseComponent {
    title: string = '';
    @Input() isPopup: boolean = false;
    urlLicense: string = '';
    base64Pdf: string = '';
    @Input() documentId: string = '';
    @Input() nswCode: string = '';
    @Input() statusCode: string = '';
    attachs: any[] = [];
    idSelected: string = '';
    isShowImage: boolean = false;
    file: any;
    imageExtensions = ['jpg', 'jpeg', 'png'];
    fileName: any;
    constructor(
        private _doanhNghiepService: DoanhNghiepService,
        private _http: HttpClient,
        private dialog: MatDialog
    ) {
        super();
    }
    ngOnInit(): void {
        if (this.documentId) {
            this._doanhNghiepService
                .getRemedyReqFileByDocument(this.documentId, 'remedy')
                .pipe(takeUntil(this._unsubscribeAll))
                .subscribe({
                    next: (res: any) => {
                        if (res.status) {
                            console.log(res);

                            this.attachs = res.data;
                            if (this.attachs.length)
                                this.clickToPreview(
                                    this.attachs[0].idInFileServer,
                                    this.attachs[0].fileName
                                );
                        }
                    },
                });
        }
    }

    reloadData() {
        console.log('Reloading data for documentId:', this.documentId);
        this._doanhNghiepService
            .getRemedyReqFileByDocument(this.documentId, 'remedy')
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe({
                next: (res: any) => {
                    if (res.status) {
                        console.log('Data reloaded:', res);
                        this.attachs = res.data;
                        if (this.attachs.length)
                            this.clickToPreview(
                                this.attachs[0].idInFileServer,
                                this.attachs[0].fileName
                            );
                    }
                },
            });
    }

    reloadData1(documentId: string) {
        this._doanhNghiepService
            .getRemedyReqFileByDocument(documentId, 'remedy')
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe({
                next: (res: any) => {
                    if (res.status) {
                        console.log('Data reloaded:', res);
                        this.attachs = res.data;
                        if (this.attachs.length)
                            this.clickToPreview(
                                this.attachs[0].idInFileServer,
                                this.attachs[0].fileName
                            );
                    }
                },
            });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    clickToPreview(fileId: string, fileName: string) {
        const extension = fileName.split('.').pop().toLowerCase();
        if (fileId == this.idSelected) return;
        if (this.imageExtensions.includes(extension)) {
            this.isShowImage = true;
        } else {
            this.isShowImage = false;
        }
        this.idSelected = fileId;
        this._http
            .get(this._api.getBase64ByAttachId(fileId))
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe({
                next: (res: any) => {
                    if (res.status) {
                        this.urlLicense = null;
                        this.base64Pdf = res.data.fileBase64Content;
                        this.changeDetectorRef.detectChanges();
                    }
                },
            });
    }
    clickToDownload(idInFileServer: string, fileName: string) {
        this._http
            .get(this._api.downloadFile(idInFileServer, fileName), {
                responseType: 'blob',
            })
            .subscribe({
                next: (blob: Blob) => {
                    const url = window.URL.createObjectURL(blob);
                    const a = document.createElement('a');
                    a.href = url;
                    a.download = fileName;
                    a.click();
                    window.URL.revokeObjectURL(url); // giải phóng bộ nhớ
                },
            });
    }
    isExtensionPdf(fileName: string) {
        var names = fileName.split('.');
        var extension = names[names.length - 1];
        return extension.toLocaleLowerCase().includes('pdf');
    }

    onReportFix() {
        let _obj = {
            documentId: this.documentId,
            action: "REPORT_FIX",
            nswCode: this.nswCode,
        };

        const dialogRef = this.dialog.open(PopupNhapLyDoXuLyComponent, {
            width: '40vw',
            data: {
                title: 'Báo cáo khắc phục',
                action: 'REPORT_FIX',
                obj: _obj,
            },
            disableClose: true,
        });

        dialogRef.afterClosed().subscribe((result) => {
            console.log('The dialog was closed', result);
            if (result) {
                console.log('Kết quả sau khi đóng dialog:', result);
                // TODO: xử lý dữ liệu trả về nếu cần
            }
        });
    }
}
