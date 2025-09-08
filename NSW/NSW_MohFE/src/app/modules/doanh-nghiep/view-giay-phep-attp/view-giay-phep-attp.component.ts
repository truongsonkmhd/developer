import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import {
    ChangeDetectionStrategy,
    ChangeDetectorRef,
    Component,
    Input,
    SimpleChanges,
} from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { MatTableModule } from '@angular/material/table';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { DoanhNghiepService } from '../doanh-nghiep.service';

@Component({
    selector: 'app-view-giay-phep-attp',
    standalone: true,
    imports: [CommonModule, ShareModule, MatTableModule],
    templateUrl: './view-giay-phep-attp.component.html',
    styleUrls: ['./view-giay-phep-attp.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ViewGiayPhepAttpComponent extends BaseComponent {
    @Input() editItem: any = {};
    @Input() documents: any = {};
    displayedColumns: string[] = ['title', 'fileName'];
    day: number | null = null;
    month: number | null = null;
    year: number | null = null;
    imageExtensions = ['jpg', 'jpeg', 'png', 'pdf'];
    signatureImg: SafeUrl | null = null;
    base64Signature: string | null = null;
    signatureWidth: number = 0;
    signatureHeight: number = 0;
    constructor(
        private _dialog: MatDialog,
        private _http: HttpClient,
        private sanitizer: DomSanitizer,
        private cdRef: ChangeDetectorRef,
        private _doanhNghiepService: DoanhNghiepService
    ) {
        super();
    }
    ngOnInit(): void {
        var now = new Date();
        this.day = now.getDate();
        this.month = now.getMonth() + 1;
        this.year = now.getFullYear();
    }

    ngOnChanges(changes: SimpleChanges): void {
        //thanhqn: load ảnh chữ ký cho view, do bọ chạy bất đồng bộ nên phải call api lần nữa
        if (this.editItem?.document?.signatureIdInFileServer) {
            this._doanhNghiepService
                .base64FileService(
                    this.editItem.document.signatureIdInFileServer
                )
                .subscribe((res: any) => {
                    this.base64Signature = res?.data;
                    const unsafeImageUrl = `data:image/png;base64,${res.data}`;
                    this.signatureImg =
                        this.sanitizer.bypassSecurityTrustUrl(unsafeImageUrl);
                    this.editItem.document.signatureFileBase64Content =
                        unsafeImageUrl;
                    this.signatureHeight = 170;
                    const img = new Image();
                    img.onload = () => {
                        this.signatureWidth = (img.width / img.height) * 170;
                    };
                    img.src = unsafeImageUrl;
                    this.cdRef.markForCheck();
                });
        }
    }

    clickToPreview(file: any) {
        if (this.imageExtensions.includes(file?.extension)) {
            this._api.getEntity(
                this._api.base64FileService(file?.idInFileServer),
                (res) => {
                    if (res) {
                        let _data: any = { imageUrl: res.data };
                        if (file?.extension == 'pdf') {
                            _data = {
                                base64Pdf: res.data,
                            };
                        }
                        this._dialog.open(ViewPdfComponent, {
                            width: '60vw',
                            data: _data,
                        });
                    }
                }
            );
        } else {
            //code download
            this._http
                .get(
                    this._api.downloadFile(file.idInFileServer, file.fileName),
                    {
                        responseType: 'blob',
                    }
                )
                .subscribe({
                    next: (blob: Blob) => {
                        const url = window.URL.createObjectURL(blob);
                        const a = document.createElement('a');
                        a.href = url;
                        a.download = file.fileName;
                        a.click();
                        window.URL.revokeObjectURL(url); // giải phóng bộ nhớ
                    },
                });
        }
    }
}
