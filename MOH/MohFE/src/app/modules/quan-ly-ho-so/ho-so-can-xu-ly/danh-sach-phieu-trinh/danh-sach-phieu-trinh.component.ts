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
import { PopupXuLyPhieuTrinhComponent } from './popup-xu-ly-phieu-trinh/popup-xu-ly-phieu-trinh.component';
import { MatTooltipModule } from '@angular/material/tooltip';
import { HinhThucValue } from 'app/models/Document.Model';
@Component({
    selector: 'app-danh-sach-phieu-trinh',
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

    templateUrl: './danh-sach-phieu-trinh.component.html',
    styleUrls: ['./danh-sach-phieu-trinh.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DanhSachPhieuTrinhComponent extends BaseComponent {
    displayedColumns: string[] = [
        'stt',
        'nguoiTrinh',
        'thoiGianTrinh',
        'lyDo',
        'fileDinhKem',
        'trangThai',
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
    phieuTrinhs: IPhieuTrinhModel[] = [];
    pageBack: string;
    pageIndexPhieuTrinh: number = 0;
    checkXuLy: boolean = false;
    hinhThucHoSo = HinhThucValue;
    isXuatNhapKhau: string = '';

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
        this.getPhieuTrinhPaging({
            pageIndex: 0,
            pageSize: 10,
            length: 10,
        });

        this._quanLyHoSoService.phieuTrinh
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((phieuTrinhs: any) => {
                if (this.isHoSoDeXuat) {
                    return;
                }
                if (phieuTrinhs && phieuTrinhs.status) {
                    this.stt = this.pageIndexPhieuTrinh * 10;

                    this.phieuTrinhs = phieuTrinhs.data.filter((ele) => {
                        this.stt++;
                        ele.stt = this.stt;
                        return ele;
                    });
                    this.lengthHoso = phieuTrinhs.totalRecord;
                } else {
                    this.phieuTrinhs = [];
                    this.lengthHoso = 0;
                }
                this.changeDetectorRef.markForCheck();
            });

        this.soLuongPhieuTrinh();
        this.checkGiveBack();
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
        // this._router.navigate(['ho-so/phieu-trinh', this.documentId], {
        //     queryParams: {
        //         pageIndex: this.pageIndex,
        //         pageBack: this.urlFromQuery,
        //     },
        // });
    }

    btnView(phieuTrinh: IPhieuTrinhModel) {
        this._quanLyHoSoService.viewPdfGiveBack(phieuTrinh.id).subscribe({
            next: (response) => {
                this.isLoading = false;
                this.previewFile(
                    response.data.base64Content,
                    phieuTrinh.originalFileName
                );
            },
            error: (error) => {
                console.error('Error fetching PDF base64:', error);
                this.isLoading = false;
            },
        });
    }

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

    btnXuLy(phieuTrinh: IPhieuTrinhModel) {
        const data = {
            phieuTrinhId: phieuTrinh.id,
            documentId: this.documentId,
        };

        const _dialogRef = this._dialog.open(PopupXuLyPhieuTrinhComponent, {
            width: '60vw',
            data: data,
            panelClass: 'overflow-auto',
        });

        _dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this.backPage();
            } else {
                this.getPhieuTrinhPaging({
                    pageIndex: this.pageIndex,
                    pageSize: 10,
                    length: 10,
                });
            }
        });
    }

    previewFile(file: string, fileName: string) {
        const dialogView = this._dialog.open(ViewPdfComponent, {
            width: '80vw',
            data: {
                base64Pdf: file,
                title: fileName,
            },
        });
        dialogView.afterClosed().subscribe((result) => {
            console.log('result: ', result);
        });
    }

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

    soLuongPhieuTrinh() {
        this._quanLyHoSoService
            .countGiveBackByDocument(this.documentId)
            .subscribe({
                next: (response) => {
                    this.isLoading = false;
                    this.slPhieuTrinh = response;
                },
                error: (err) => {
                    this.isLoading = false;
                    this._toast.error(err.message);
                },
            });
    }
}
