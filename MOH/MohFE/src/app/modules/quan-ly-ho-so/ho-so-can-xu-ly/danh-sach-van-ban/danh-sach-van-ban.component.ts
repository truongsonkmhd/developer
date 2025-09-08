import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { QuanLyHoSoService } from '../../quan-ly-ho-so.service';
import { takeUntil } from 'rxjs';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { MatDialog } from '@angular/material/dialog';
import { MatTableModule } from '@angular/material/table';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { PageDirect, PageUrl } from 'app/models/PageDirection.Model';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { IPhieuTrinhModel } from 'app/models/PhieuTrinh.Model';
import { MatSelectModule } from '@angular/material/select';
import { RouterModule } from '@angular/router';
import { MatTooltipModule } from '@angular/material/tooltip';
import { HinhThucValue } from 'app/models/Document.Model';
import { PopupXuLyVanBanComponent } from './popup-xu-ly-van-ban/popup-xu-ly-van-ban.component';
import { OnlyofficeEditorComponent } from '../../only-office-editor/onlyoffice-editor.component';
import { IVanBanTaiLieuModel } from 'app/models/VanBanTaiLieuModel';
import { HttpResponse } from '@angular/common/http';
@Component({
    selector: 'app-danh-sach-van-ban',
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

    templateUrl: './danh-sach-van-ban.component.html',
    styleUrls: ['./danh-sach-van-ban.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DanhSachVanBanComponent extends BaseComponent {
    displayedColumns: string[] = [
        'stt',
        'loaiVanBan',
        'thoiGian',
        'fileDinhKem',
        'thaoTac',
    ];

    isPhieuTrinh: boolean = true;
    isLoading: boolean = false;
    urlFromQuery = '';
    pageDir = PageDirect;
    pageUrl = PageUrl;
    pageIndex: number = 0;
    stt: number = 0;
    isHoSoDeXuat: boolean = false;
    documentId: string | undefined;
    lengthHoso: number = 0;
    slPhieuTrinh: number = 0;
    danhSachVanBan: IVanBanTaiLieuModel[] = [];
    pageBack: string;
    pageIndexPhieuTrinh: number = 0;
    checkXuLy: boolean = false;
    hinhThucHoSo = HinhThucValue;
    isXuatNhapKhau: string = '';
    private previewableExtensions = ['pdf', 'jpg', 'jpeg', 'png', 'gif'];
    private editOnlineableExtensions = ['doc', 'docx', 'xls', 'xlsx']

    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private _fuseConfirmService: FuseConfirmationService,
        private _dialog: MatDialog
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

        let type =
            this._route.snapshot.queryParamMap.get('hinhThuc') ??
            this.hinhThucHoSo.NHAPKHAU;

        if (type === this.hinhThucHoSo.NHAPKHAU) {
            this.isXuatNhapKhau = this.hinhThucHoSo.NHAPKHAU;
        } else {
            this.isXuatNhapKhau = this.hinhThucHoSo.XUATKHAU;
        }
    }

    ngOnInit(): void {
        this._quanLyHoSoService.getAllSDocumentByDocumentId(this.documentId)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((result: any) => {
                this.danhSachVanBan = result?.data?.map((item: IVanBanTaiLieuModel, index: number) => ({
                    ...item,
                    stt: index + 1
                })) || [];
                this.lengthHoso = this.danhSachVanBan.length;
                this.changeDetectorRef.markForCheck();
            });
    }

    getPhieuTrinhPaging(event: PageEvent) {
        this.pageIndexPhieuTrinh = event.pageIndex;
        this._quanLyHoSoService
            .allGiveBackByDocument(this.documentId, event)
            .subscribe();
    }

    checkGiveBack() {
        this._quanLyHoSoService
            .checkGiveBack(this.documentId)
            .subscribe((result) => {
                if (result) {
                    this.checkXuLy = result.data;
                    this.changeDetectorRef.markForCheck();
                }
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
    btnViewThongTinHoSo() {
        let _url = '';
        switch (this.urlFromQuery) {
            case this.pageDir.CANXULY:
                _url = 'ho-so/can-xu-ly/';
                break;
            case this.pageDir.DACAPGIAYPHEP:
                _url = 'ho-so/da-cap-giay-phep/';
                break;
            case this.pageDir.THEODOI:
                _url = 'ho-so/theo-doi/';
                break;
            case this.pageDir.DIEUCHINHGIAYPHEP:
                _url = 'ho-so/dang-dieu-chinh/';
                break;
            case this.pageDir.THUHOIGIAYPHEP:
                _url = 'ho-so/dang-thu-hoi/';
                break;
            default:
                _url = 'ho-so/can-xu-ly/';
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

    // btnView(phieuTrinh: IPhieuTrinhModel) {
    //     this._quanLyHoSoService.viewPdfGiveBack(phieuTrinh.id).subscribe({
    //         next: (response) => {
    //             this.isLoading = false;
    //             this.previewFile(
    //                 response.data.base64Content,
    //                 phieuTrinh.originalFileName
    //             );
    //         },
    //         error: (error) => {
    //             console.error('Error fetching PDF base64:', error);
    //             this.isLoading = false;
    //         },
    //     });
    // }

    btnDownload(phieuTrinh: IPhieuTrinhModel) {
        this._quanLyHoSoService.base64GiveBack(phieuTrinh.id).subscribe({
            next: (response) => {
                this.isLoading = false;

                let fileType: string;
                switch (phieuTrinh.extension) {
                    case 'pdf':
                        fileType = 'pdf';
                        break;
                    case 'docx':
                    case 'word':
                        fileType = 'docx';
                        break;
                    case 'xlsx':
                        fileType = 'xlsx';
                        break;
                    case 'png':
                    case 'jpeg':
                    case 'jpg':
                        fileType = 'image/' + phieuTrinh.extension;
                        break;
                    default:
                        console.error(
                            'Unsupported file extension:',
                            phieuTrinh.extension
                        );
                        return;
                }

                this.downloadFileFromBase64(
                    response.data,
                    fileType,
                    phieuTrinh.originalFileName
                );
            },
            error: (error) => {
                console.error('Error fetching file base64:', error);
                this.isLoading = false;
            },
        });
    }
    downloadDocument(doc: any) {
        this._quanLyHoSoService.downloadSupportDocumentCustom(doc.id)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: HttpResponse<Blob>) => {
                console.log("response", response);
                const url = window.URL.createObjectURL(response.body);
                const link = document.createElement('a');
                link.href = url;
                let filename = '';
                const contentDisposition = response.headers.get('content-disposition');
                console.log("contentDisposition", contentDisposition)
                if (contentDisposition) {
                    const filenameRegex = /filename\*=UTF-8''([\w%. -]+)/gmi.exec(contentDisposition);
                    if (filenameRegex && filenameRegex.length > 1) {
                        filename = decodeURIComponent(filenameRegex[1].replace(/['"]/g, ''));
                    } else {
                        filename = contentDisposition.split('filename=')[1]?.trim().replace(/['"]/g, '');
                    }
                }
                link.setAttribute('download', filename);
                document.body.appendChild(link);
                link.click();
                document.body.removeChild(link);
                window.URL.revokeObjectURL(url);
            }, (error) => {
                console.error('Error downloading file:', error);
            });
    }
    // previewFile(file: string, fileName: string) {
    //     const dialogView = this._dialog.open(ViewPdfComponent, {
    //         width: '80vw',
    //         data: {
    //             base64Pdf: file,
    //             title: fileName,
    //         },
    //     });
    //     dialogView.afterClosed().subscribe((result) => {
    //         console.log('result: ', result);
    //     });
    // }

    downloadFileFromBase64(
        base64Data: string,
        fileType: string,
        fileName: string | null
    ): void {
        try {
            const cleanedBase64Data = base64Data.replace(
                /^data:.+;base64,/,
                ''
            );

            const byteCharacters = atob(cleanedBase64Data);
            const byteNumbers = new Array(byteCharacters.length);
            for (let i = 0; i < byteCharacters.length; i++) {
                byteNumbers[i] = byteCharacters.charCodeAt(i);
            }
            const byteArray = new Uint8Array(byteNumbers);
            const blob = new Blob([byteArray], { type: fileType });

            const url = window.URL.createObjectURL(blob);
            const link = document.createElement('a');

            if (!fileName || fileName.trim() === '') {
                fileName = `file.${fileType.split('/')[1]}`;
            }

            link.href = url;
            link.download = fileName;
            link.click();

            window.URL.revokeObjectURL(url);
        } catch (error) {
            console.error('Error downloading file:', error);
        }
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

    btnXuLy() {
        const data = {
            documentId: this.documentId,
        };

        const _dialogRef = this._dialog.open(PopupXuLyVanBanComponent, {
            width: '40vw',
            data: data,
            panelClass: 'overflow-auto',
        });
        _dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this.ngOnInit();
            }
        });

    }

    btnEditVanBan(vanBan: IVanBanTaiLieuModel) {
        const data = {
            documentId: this.documentId,
            supportDocumentId: vanBan.id,
        };
        const _dialogRef = this._dialog.open(PopupXuLyVanBanComponent, {
            width: '40vw',
            data: data,
            panelClass: 'overflow-auto',
        });
        _dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this.ngOnInit();
            }
        });
    }
    clickToPreviewFile(data: any) {
        this._quanLyHoSoService
            .viewFileService(data.idInFileServer)
            .subscribe({
                next: (response) => {
                    if (response && response.status) {
                        this.previewFile(response.data, data.fileName, data.extension);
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

    isEditOnlineable(extension: string): boolean {
        if (!extension) return false;
        return this.editOnlineableExtensions.includes(extension.toLowerCase());
    }

    editDocumentOnline(doc: any) {
        this._dialog.open(OnlyofficeEditorComponent, {
            width: '80vw',
            height: '80vh',
            data: {
                fileId: doc.id,
                fileType: doc.extension,
                title: doc.templateName
            },
        });
    }
}
