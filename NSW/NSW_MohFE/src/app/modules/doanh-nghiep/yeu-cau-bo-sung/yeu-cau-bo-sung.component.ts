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

@Component({
    selector: 'app-yeu-cau-bo-sung',
    templateUrl: './yeu-cau-bo-sung.component.html',
    styleUrls: ['./yeu-cau-bo-sung.component.scss'],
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
export class YeuCauBoSungComponent extends BaseComponent {
    title: string = '';
    @Input() isPopup: boolean = false;
    urlLicense: string = '';
    base64Pdf: string = '';
    @Input() documentId: string = '';
    attachs: any[] = [];
    idSelected: string = '';
    isShowImage: boolean = false;
    file: any;
    imageExtensions = ['jpg', 'jpeg', 'png'];
    fileName: any;
    constructor(
        private _doanhNghiepService: DoanhNghiepService,
        private _http: HttpClient
    ) {
        super();
    }
    ngOnInit(): void {
        if (this.documentId) {
            this._doanhNghiepService
                .getSupplementReqFileByDocument(this.documentId)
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
        console.log('Reloading data for KetQuaComponent');
        this._doanhNghiepService
            .getSupplementReqFileByDocument(this.documentId)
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
        console.log('Reloading data for KetQuaComponent');
        this._doanhNghiepService
            .getSupplementReqFileByDocument(documentId)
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
}
