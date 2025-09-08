import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, Inject, ViewChild } from '@angular/core';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatPaginator, MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterModule } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDocumentModel } from 'app/models/Document.Model';
import { DocumentHistoryModel } from 'app/models/DocumentHistory.Model';
import { QuanLyHoSoService } from '../../quan-ly-ho-so.service';
import { PageDirect, PageUrl } from 'app/models/PageDirection.Model';
@Component({
    selector: 'app-lich-su-xu-ly',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatPaginatorModule,
        RouterModule,
        MatTableModule,
        MatSelectModule,
        MatDatepickerModule,
        MatNativeDateModule,
        MatTooltipModule,
    ],

    templateUrl: './lich-su-xu-ly.component.html',
    styleUrls: ['./lich-su-xu-ly.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LichSuXyLyComponent extends BaseComponent {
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
    pageDir = PageDirect;
    pageUrl = PageUrl;
    document: IDocumentModel;
    isShowPreview: boolean = false;
    file: any;
    fileName: any;
    length: number = 0;
    stt: number = 1;
    isLoading: boolean = false;
    lengthHoso: number = 0;
    lichSus: DocumentHistoryModel[] = [];
    documentId: string | undefined;
    slPhieuTrinh: number = 0;
    isHoSoDeXuat: boolean = false;
    isPhieuTrinh: boolean = true;
    urlFromQuery = '';
    pageIndex: number = 0;
    constructor(
        private _quanLyHoSoService: QuanLyHoSoService
    ) {
        super();
        this.pageIndex = this._route.snapshot.queryParamMap.get('pageIndex')
            ? parseInt(
                this._route.snapshot.queryParamMap.get('pageIndex') as string,
                10
            )
            : 0;
        this.urlFromQuery =
            this._route.snapshot.queryParamMap.get('pageBack') || '';
        this.documentId = this._route.snapshot.paramMap.get('id') || '';
        this.getLichSuPaging();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void { }
    getLichSuPaging() {
        this._quanLyHoSoService
            .getHistoryByDocument(this.documentId, {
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
            .getHistoryByDocument(this.documentId, event)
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
    btnViewThongTinHoSo() {
        if (!this.isHoSoDeXuat) {
            this.isPhieuTrinh = false;
            let _url = '';
            switch (this.urlFromQuery) {
                case this.pageDir.CANXULY:
                    _url = 'ho-so/can-xu-ly/';
                    break;
                case this.pageDir.THEODOI:
                    _url = 'ho-so/theo-doi/';
                    break;
                default:
                    _url = 'ho-so/can-xu-ly/';
                    break;
            }
            this._router.navigate([_url, this.documentId], {
                queryParams: {
                    pageIndex: this.pageIndex,
                    pageBack: this.urlFromQuery,
                },
            });
        }
    }
    btnViewPhieuTrinh() {
        this.isPhieuTrinh = true;
        let _url = '';
        switch (this.urlFromQuery) {
            case this.pageDir.CANXULY:
                _url = 'ho-so/can-xu-ly/phieu-trinh/';
                break;
            case this.pageDir.DACAPGIAYPHEP:
                _url = 'ho-so/da-cap-giay-phep/phieu-trinh/';
                break;
            case this.pageDir.THEODOI:
                _url = 'ho-so/theo-doi/phieu-trinh/';
                break;
            case this.pageDir.DIEUCHINHGIAYPHEP:
                _url = 'ho-so/dang-dieu-chinh/phieu-trinh/';
                break;
            case this.pageDir.THUHOIGIAYPHEP:
                _url = 'ho-so/dang-thu-hoi/phieu-trinh/';
                break;
            default:
                _url = 'ho-so/can-xu-ly/phieu-trinh/';
                break;
        }

        this._router.navigate([_url, this.documentId], {
            queryParams: {
                pageIndex: this.pageIndex,
                pageBack: this.urlFromQuery,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });
    }
    btnViewVanBan() {
        this.isPhieuTrinh = true;
        let _url = '';
        switch (this.urlFromQuery) {
            case this.pageDir.CANXULY:
                _url = 'ho-so/can-xu-ly/van-ban/';
                break;
            case this.pageDir.DACAPGIAYPHEP:
                _url = 'ho-so/da-cap-giay-phep/van-ban/';
                break;
            case this.pageDir.THEODOI:
                _url = 'ho-so/theo-doi/van-ban/';
                break;
            case this.pageDir.DIEUCHINHGIAYPHEP:
                _url = 'ho-so/dang-dieu-chinh/van-ban/';
                break;
            case this.pageDir.THUHOIGIAYPHEP:
                _url = 'ho-so/dang-thu-hoi/van-ban/';
                break;
            default:
                _url = 'ho-so/can-xu-ly/van-ban/';
                break;
        }

        this._router.navigate([_url, this.documentId], {
            queryParams: {
                pageIndex: this.pageIndex,
                pageBack: this.urlFromQuery,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });

    }
    btnViewLichSuXuLy() {
        this.isPhieuTrinh = true;
        let _url = '';
        switch (this.urlFromQuery) {
            case this.pageDir.CANXULY:
                _url = 'ho-so/can-xu-ly/lich-su/';
                break;
            case this.pageDir.DACAPGIAYPHEP:
                _url = 'ho-so/da-cap-giay-phep/lich-su/';
                break;
            case this.pageDir.THEODOI:
                _url = 'ho-so/theo-doi/lich-su/';
                break;
            case this.pageDir.DIEUCHINHGIAYPHEP:
                _url = 'ho-so/dang-dieu-chinh/lich-su/';
                break;
            case this.pageDir.THUHOIGIAYPHEP:
                _url = 'ho-so/dang-thu-hoi/lich-su/';
                break;
            default:
                _url = 'ho-so/can-xu-ly/lich-su/';
                break;
        }

        this._router.navigate([_url, this.documentId], {
            queryParams: {
                pageIndex: this.pageIndex,
                pageBack: this.urlFromQuery,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });

    }
    backPage() {
        if (this.isLoading) return;
        let _url = '';
        switch (this.urlFromQuery) {
            case this.pageDir.CANXULY:
                _url = this.pageUrl.CANXULY;
                break;
            case this.pageDir.DACAPGIAYPHEP:
                _url = this.pageUrl.DACAPGIAYPHEP;

                break;
            case this.pageDir.DIEUCHINHGIAYPHEP:
                _url = this.pageUrl.DIEUCHINHGIAYPHEP;
                break;
            case this.pageDir.THUHOIGIAYPHEP:
                _url = this.pageUrl.THUHOIGIAYPHEP;
                break;
            case this.pageDir.THEODOI:
                _url = this.pageUrl.THEODOI;
                break;

            default:
                _url = this.pageUrl.CANXULY;
                break;
        }

        this._router.navigate([`ho-so/${_url}`], {
            queryParams: {
                pageIndex: this.pageIndex,
                isHoSoDeXuat: this.isHoSoDeXuat,
            },
        });
    }
}
