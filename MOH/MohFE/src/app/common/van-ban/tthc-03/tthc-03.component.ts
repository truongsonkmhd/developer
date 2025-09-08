import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, Inject, Input } from '@angular/core';
import { FormBuilder, FormsModule } from '@angular/forms';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialog } from '@angular/material/dialog';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatRadioModule } from '@angular/material/radio';
import { MatTableModule } from '@angular/material/table';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IAttachmentModel } from 'app/models/AttachmentFile.Model';
import { LoaiHinhENUM } from 'app/models/Document.Model';
import { QuanLyHoSoService } from 'app/modules/quan-ly-ho-so/quan-ly-ho-so.service';

@Component({
    selector: 'app-tthc-03',
    templateUrl: './tthc-03.component.html',
    styleUrls: ['./tthc-03.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatCheckboxModule,
        MatTableModule,
        MatPaginatorModule,
        MatRadioModule,
        FormsModule,
    ],
})
export class Tthc03Component extends BaseComponent {
    @Input() data: any
    document: any | undefined;
    loaiHinh = LoaiHinhENUM;
    borderGates: any[] = [];
    customFormalitys: any[] = [];
    dataSource: any = [];
    vehicles: any[] = [];
    isDocPass: boolean | null = null;
    datasourceAttachment: IAttachmentModel[] = [];
    displayedColumns: string[] = ['stt', 'tenSanPham', 'soKyHieu', 'ngayTiepNhan'];
    attachemtnFirst: IAttachmentModel;
    private previewableExtensions = ['pdf', 'jpg', 'jpeg', 'png', 'gif'];
    constructor(
        private _httpClient: HttpClient,
        private fb: FormBuilder,
        private _quanLyHoSoService: QuanLyHoSoService,
        private _dialog: MatDialog
    ) {
        super();
    }
    ngOnInit(): void {
    }
    ngOnChanges(): void {
        this.dataSource = this.data
        this.isDocPass = this.dataSource?.documentDTO?.isDocPass;
        if (this.dataSource?.documentDTO?.id) {
            this._quanLyHoSoService
                .getAttachmentByDocument(this.dataSource?.documentDTO?.id)
                .subscribe((response) => {
                    if (response.status) {
                        let stt = 1;
                        this.datasourceAttachment = response.data.map((ele) => {
                            ele.stt = stt++;
                            return ele;
                        });
                        this.attachemtnFirst = this.datasourceAttachment[0];
                        this.changeDetectorRef.markForCheck();
                    }
                });
        }
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    getStampClass(): string {
        switch (this.isDocPass) {
            case null:
                return 'stamp-pending';
            case true:
                return 'stamp-pass';
            case false:
                return 'stamp-fail';
            default:
                return 'stamp-pending';
        }
    }
    clickToPreviewFile(att: any) {
        this._quanLyHoSoService
            .viewFileService(att.idInFileServer)
            .subscribe({
                next: (response) => {
                    if (response && response.status) {
                        this.previewFile(response.data, att.fileName, att.extension);
                    }
                },
                error: (error) => {
                    console.error('Error fetching PDF base64:', error);
                },
            });
    }
    previewFile(data: any, fileName: string, fileExtension: string) {
        const isImage = fileName.toLowerCase().match(/\.(png|jpg|jpeg|webp|gif)$/);
        const MAP_EXTENSION_MIMETYPE = {
            "png": "image/png",
            "jpg": "image/jpeg",
            "jepg": "image/jpeg",
            "gif": "image/gif",
            "webp": "image/webp"
        }
        let mimeType = MAP_EXTENSION_MIMETYPE[fileExtension] ?? "image/png";
        if (isImage) {
            var urlImage = `data:${mimeType};base64,${data}`;
            this._dialog.open(ViewPdfComponent, {
                width: '50vw',
                data: {
                    isViewImage: true,
                    url: urlImage,
                    title: fileName
                },
            });
        } else {
            this._dialog.open(ViewPdfComponent, {
                width: '80vw',
                data: {
                    base64Pdf: data,
                    title: fileName,
                    isViewImage: false
                },
            });
        }
    }
    isPreviewable(extension: string): boolean {
        if (!extension) return false;
        return this.previewableExtensions.includes(extension.toLowerCase());
    }
}
