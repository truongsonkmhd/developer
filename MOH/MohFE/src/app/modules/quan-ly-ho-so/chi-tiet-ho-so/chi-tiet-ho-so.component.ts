import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { QuanLyHoSoService } from '../quan-ly-ho-so.service';
import {
    HinhThucValue,
    IDocumentModel,
    LoaiGiayToMuaBan,
    LoaiHinhENUM,
} from 'app/models/Document.Model';
import { takeUntil } from 'rxjs';
import { ShareModule } from 'app/core/share.module';
import { PageDirect, PageUrl } from 'app/models/PageDirection.Model';
import { DocumentHistoryModel } from 'app/models/DocumentHistory.Model';
import { IAttachmentModel } from 'app/models/AttachmentFile.Model';
import { LoaiQuyTrinh } from 'app/models/Processes.Model';
import { IStepDocModel } from 'app/models/StepDoc.Model';
import { MatTableModule } from '@angular/material/table';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';
import { MatDialog } from '@angular/material/dialog';
import { PopupCapGiayPhepComponent } from '../popup-cap-giay-phep/popup-cap-giay-phep.component';
import { MatChipsModule } from '@angular/material/chips';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Tthc01Component } from '../../../common/van-ban/tthc-01/tthc-01.component';
import { Tthc04Component } from '../../../common/van-ban/tthc-04/tthc-04.component'
import { Tthc09Component } from 'app/common/van-ban/tthc-09/tthc-09.component';
import { Tthc03Component } from 'app/common/van-ban/tthc-03/tthc-03.component';

@Component({
    selector: 'app-chi-tiet-ho-so',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTableModule,
        MatChipsModule,
        MatTooltipModule,
        Tthc01Component,
        Tthc04Component,
        Tthc09Component,
        Tthc03Component,
    ],
    templateUrl: './chi-tiet-ho-so.component.html',
    styleUrls: ['./chi-tiet-ho-so.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ChiTietHoSoComponent extends BaseComponent {
    attachments: any[] = [];
    borderGates: any[] = [];
    customFormalitys: any[] = [];
    currentStepRole: IStepDocModel;
    dataSource: any = [];
    document: IDocumentModel;
    displayedColumns: string[] = [
        'stt',
        'traceName',
        'englishName',
        'casCode',
        'formulaChemical',
        'concentration',
        'quantityUnitName',
        'quantity',
        'describe',
    ];
    datasourceHis: DocumentHistoryModel[] = [];
    displayColumnAttachment: string[] = [
        'stt',
        'attachmentType',
        'name',
        'action',
    ];
    datasourceAttachment: IAttachmentModel[] = [];
    isHoSoDeXuat: boolean = false;
    loaiHinh = LoaiHinhENUM;
    loaiGiayTo = LoaiGiayToMuaBan;
    loaiQuyTrinh = LoaiQuyTrinh;
    vehicles: any[] = [];
    showQuyTrinh: boolean = false;
    showAttachment: boolean = false;
    stepDocs: IStepDocModel[] = [];
    pageDir = PageDirect;
    pageUrl = PageUrl;
    pageIndex: number = 0;
    urlFromQuery = '';
    file: any;
    fileName: any;
    fileType: any;
    hinhThucHoSo = HinhThucValue;
    isXuatNhapKhau: string = '';
    isChiaSeBackPage: boolean = false;
    viewDetailTienChat: boolean = false;
    dataDocumentDetail: any = null;
    documentTypeCode = null;
    isPhieuTrinh: boolean = false;
    slPhieuTrinh: number = 0;
    isLoading: boolean = false;
    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private _dialog: MatDialog
    ) {
        super();
        this.pageIndex = this._route.snapshot.queryParamMap.get('pageIndex')
            ? parseInt(this._route.snapshot.queryParamMap.get('pageIndex'))
            : 0;
        this.urlFromQuery = this._route.snapshot.queryParamMap.get('pageBack');

        this.isChiaSeBackPage = this.urlFromQuery === this.pageDir.CHIASE;

        // this.isXuatNhapKhau =
        //     this._route.snapshot.queryParamMap.get('hinhThuc') ??
        //     this.hinhThucHoSo.NHAPKHAU;
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this._quanLyHoSoService.document
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((document: any) => {
                this.isHoSoDeXuat =
                    this._route.snapshot.queryParamMap.get('isHoSoDeXuat') ==
                        'true'
                        ? true
                        : false;
                if (document && !this.document) {
                    this.document = document.data;
                    this.setInterValCheckDom();
                    this.getDocumentDetail();
                    if (this.isChiaSeBackPage) {
                        this.btnShowAttachment();
                        this.getShareDataDrugPrecursor();
                        this.getShareDataBorderGates();
                        this.getShareDataCustomFormality();
                        this.getShareDataVehicles();
                    } else {
                        this.getCurrentStep();
                        this.getAllStepByDocument();
                        this.getDrugPrecursor();
                        this.getBorderGates();
                        this.getCustomFormality();
                        this.getVehicles();
                    }
                    if (this.document?.id) {
                        this.documentTypeCode = this.document.documentTypeCode
                    }
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    btnShowAttachment() {
        this.showAttachment = true;
        this.showQuyTrinh = false;
        if (this.isChiaSeBackPage) {
            this._quanLyHoSoService
                .getAttachmentByDocumentChiaSe(this.document.id)
                .subscribe((response) => {
                    if (response.status) {
                        let data = response.data;

                        // Cắt phần tử đầu tiên nếu là thủ tục 1
                        if (this.document.documentTypeCode === '1.001422') {
                            data = data.slice(1);
                        }

                        let stt = 1;
                        this.datasourceAttachment = data.filter((ele) => {
                            ele.stt = stt++;
                            return ele;
                        });
                    }
                    this.changeDetectorRef.markForCheck();
                });
        } else {
            this._quanLyHoSoService
                .getAttachmentByDocument(this.document.id)
                .subscribe((response) => {
                    if (response.status) {
                        let data = response.data;

                        // Cắt phần tử đầu tiên nếu là thủ tục 1
                        if (this.document.documentTypeCode === '1.001422') {
                            data = data.slice(1);
                        }

                        let stt = 1;
                        this.datasourceAttachment = data.filter((ele) => {
                            ele.stt = stt++;
                            return ele;
                        });
                    }
                    this.changeDetectorRef.markForCheck();
                });
        }
    }
    setInterValCheckDom() {
        let checkDom = setInterval(() => {
            var children = window.document.querySelectorAll('#term');
            children.forEach((child) => {
                child.firstElementChild.classList.add('inline');
                child.lastElementChild.classList.add('inline');
                if (child.firstElementChild) {
                    clearInterval(checkDom);
                }
            });
        }, 1000);
    }
    btnXuLy(role) {
        const isEditLicense =
            this.urlFromQuery === this.pageDir.DIEUCHINHGIAYPHEP
                ? this.document.isProcessingEditLicense
                : false;

        const dialogRef = this._dialog.open(PopupCapGiayPhepComponent, {
            width: '80vw',
            data: {
                action: role.action_key,
                document: this.document,
                drug: this.dataSource,
                borderGates: this.borderGates,
                formalities: this.customFormalitys,
                vehicles: this.vehicles,
                isView: true,
                isEditLicense: isEditLicense,
            },
            panelClass: 'overflow-auto',
            disableClose: true,
        });
        dialogRef.afterClosed().subscribe((result) => {
            console.log('result: ', result);
        });
    }
    btnViewHoSoChiaSe() {
        this._quanLyHoSoService
            .chiaSeLicenseByDocument(this.document.id)
            .subscribe({
                next: (response) => {
                    this._quanLyHoSoService
                        .chiaSebase64FileService(response.data.idInFileServer)
                        .subscribe({
                            next: (response) => {
                                this.previewFile(
                                    response.data,
                                    response.data.licenseFileName
                                );
                            },
                            error: (error) => {
                                console.error(
                                    'Error fetching PDF base64:',
                                    error
                                );
                            },
                        });
                },
                error: (error) => {
                    console.error('Error fetching PDF base64:', error);
                },
            });
    }
    clickToShowQuyTrinh() {
        this.showQuyTrinh = true;
        this.showAttachment = false;
    }
    clickToPreviewFile(file: any) {
        if (this.isChiaSeBackPage) {
            this._quanLyHoSoService
                .chiaSebase64FileService(file.idInFileServer)
                .subscribe({
                    next: (response) => {
                        this.previewFile(response.data, file.fileName);
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                    },
                });
        } else {
            this._quanLyHoSoService
                .base64FileService(file.idInFileServer)
                .subscribe({
                    next: (response) => {
                        this.previewFile(response.data, file.fileName);
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                    },
                });
        }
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

    getDrugPrecursor() {
        this._quanLyHoSoService
            .getDrugPrecursorByDocument(this.document.id)
            .subscribe((response) => {
                if (response.status) {
                    this.dataSource = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getShareDataDrugPrecursor() {
        this._quanLyHoSoService
            .getShareDataDrugPrecursorByDocument(this.document.id)
            .subscribe((response) => {
                if (response.status) {
                    this.dataSource = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getBorderGates() {
        this._quanLyHoSoService
            .getBorderGateByDocument(this.document.id)
            .subscribe((response) => {
                if (response.status) {
                    this.borderGates = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getShareDataBorderGates() {
        this._quanLyHoSoService
            .getShareDataBorderGateByDocument(this.document.id)
            .subscribe((response) => {
                if (response.status) {
                    this.borderGates = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getCustomFormality() {
        this._quanLyHoSoService
            .getCustomFormalityByDocument(this.document.id)
            .subscribe((response) => {
                if (response.status) {
                    this.customFormalitys = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getShareDataCustomFormality() {
        this._quanLyHoSoService
            .getShareDataCustomFormalityByDocument(this.document.id)
            .subscribe((response) => {
                if (response.status) {
                    this.customFormalitys = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getVehicles() {
        this._quanLyHoSoService
            .getVehiclesByDocument(this.document.id)
            .subscribe((response) => {
                if (response.status) {
                    this.vehicles = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getShareDataVehicles() {
        this._quanLyHoSoService
            .getShareDataVehiclesByDocument(this.document.id)
            .subscribe((response) => {
                if (response.status) {
                    this.vehicles = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getAllStepByDocument() {
        let _loaiQuyTrinh = this.loaiQuyTrinh.XULY;

        if (this.urlFromQuery == this.pageDir.CHIASE) {
            return;
        }

        if (
            this.urlFromQuery == this.pageDir.THUHOIGIAYPHEP ||
            this.document?.isProcessingRetrieveLicense
        ) {
            _loaiQuyTrinh = this.loaiQuyTrinh.THUHOI;
        } else if (
            this.urlFromQuery == this.pageDir.DIEUCHINHGIAYPHEP ||
            this.document?.isProcessingEditLicense
        ) {
            _loaiQuyTrinh = this.loaiQuyTrinh.DIEUCHINH;
        }
        this._quanLyHoSoService
            .getAllStep(this.document.id, _loaiQuyTrinh)
            .subscribe((response) => {
                this.showQuyTrinh = true;
                this.stepDocs = response.data;
                this.changeDetectorRef.markForCheck();
            });
    }
    getCurrentStep() {
        let _loaiQuyTrinh = this.loaiQuyTrinh.XULY;

        if (
            this.urlFromQuery == this.pageDir.THUHOIGIAYPHEP ||
            this.document?.isProcessingRetrieveLicense
        ) {
            _loaiQuyTrinh = this.loaiQuyTrinh.THUHOI;
        } else if (
            this.urlFromQuery == this.pageDir.DIEUCHINHGIAYPHEP ||
            this.document?.isProcessingEditLicense
        ) {
            _loaiQuyTrinh = this.loaiQuyTrinh.DIEUCHINH;
        }
        this._quanLyHoSoService
            .getCurrentStepByDocument(this.document.id, _loaiQuyTrinh)
            .subscribe((result) => {
                if (result.status) {
                    this.currentStepRole = result?.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    backPage() {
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
            case this.pageDir.TRACUU:
                _url = this.pageUrl.TRACUU;
                break;
            case this.pageDir.THEODOI:
                _url = this.pageUrl.THEODOI;
                break;
            case this.pageDir.CHIASE:
                _url = this.pageUrl.CHIASE;
                break;
            default:
                _url = this.pageUrl.CANXULY;
                break;
        }

        this._router.navigate([`ho-so/${_url}`], {
            queryParams: {
                pageIndex: this.pageIndex,
                isHoSoDeXuat: this.isHoSoDeXuat,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });
    }
    clickToDowload(attachmentModel: any) {
        if (this.isChiaSeBackPage) {
            this._quanLyHoSoService
                .chiaSebase64FileService(attachmentModel.idInFileServer)
                .subscribe({
                    next: (response) => {
                        this.file = response.data;
                        this.fileName = attachmentModel?.fileName;
                        this.fileType = attachmentModel?.extension;
                        this.downloadFileFromBase64(
                            this.file,
                            this.fileName,
                            this.fileType
                        );
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                    },
                });
        } else {
            this._quanLyHoSoService
                .base64FileService(attachmentModel.idInFileServer)
                .subscribe({
                    next: (response) => {
                        this.file = response.data;
                        this.fileName = attachmentModel?.fileName;
                        this.fileType = attachmentModel?.extension;
                        this.downloadFileFromBase64(
                            this.file,
                            this.fileName,
                            this.fileType
                        );
                    },
                    error: (error) => {
                        console.error('Error fetching PDF base64:', error);
                    },
                });
        }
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
    clickToViewDetailTienChat() {
        this.viewDetailTienChat = true;
    }
    getDocumentDetail() {
        this._quanLyHoSoService
            .getDocumentDetail(this.document.documentTypeCode, this.document.id)
            .subscribe({
                next: (response) => {
                    this.dataDocumentDetail = response.data || null;
                    this.changeDetectorRef.markForCheck();
                },
                error: (error) => {
                    console.error('Error fetching document detail:', error);
                    this.dataDocumentDetail = null;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    btnViewThongTinHoSo() {
        if (!this.isHoSoDeXuat) {

            this.isPhieuTrinh = false;
            let _url = '';
            switch (this.urlFromQuery) {
                case this.pageDir.CANXULY:
                    _url = 'ho-so/can-xu-ly/detail';
                    break;
                case this.pageDir.THEODOI:
                    _url = 'ho-so/theo-doi/detail';
                    break;
                default:
                    _url = 'ho-so/can-xu-ly/detail';
                    break;
            }

            this._router.navigate([_url], {
                queryParams: {
                    pageIndex: this.pageIndex,
                    pageBack: this.urlFromQuery,
                    id: this.document.id
                },
            });
        }
    }

    btnViewPhieuTrinh() {
        this.isPhieuTrinh = true;
        let _url = '';
        switch (this.urlFromQuery) {
            case this.pageDir.CANXULY:
                _url = 'ho-so/can-xu-ly/phieu-trinh/detail';
                break;
            case this.pageDir.DACAPGIAYPHEP:
                _url = 'ho-so/da-cap-giay-phep/phieu-trinh/detail';
                break;
            case this.pageDir.THEODOI:
                _url = 'ho-so/theo-doi/phieu-trinh/detail';
                break;
            case this.pageDir.DIEUCHINHGIAYPHEP:
                _url = 'ho-so/dang-dieu-chinh/phieu-trinh/detail';
                break;
            case this.pageDir.THUHOIGIAYPHEP:
                _url = 'ho-so/dang-thu-hoi/phieu-trinh/detail';
                break;
            default:
                _url = 'ho-so/can-xu-ly/phieu-trinh/detail';
                break;
        }
        console.log("_url", _url),
            this._router.navigate([_url, this.document.id], {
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
                _url = 'ho-so/can-xu-ly/van-ban/detail';
                break;
            case this.pageDir.DACAPGIAYPHEP:
                _url = 'ho-so/da-cap-giay-phep/van-ban/detail';
                break;
            case this.pageDir.THEODOI:
                _url = 'ho-so/theo-doi/van-ban/detail';
                break;
            case this.pageDir.DIEUCHINHGIAYPHEP:
                _url = 'ho-so/dang-dieu-chinh/van-ban/detail';
                break;
            case this.pageDir.THUHOIGIAYPHEP:
                _url = 'ho-so/dang-thu-hoi/van-ban/detail';
                break;
            default:
                _url = 'ho-so/can-xu-ly/van-ban/detail';
                break;
        }

        this._router.navigate([_url, this.document.id], {
            queryParams: {
                pageIndex: this.pageIndex,
                pageBack: this.urlFromQuery,
                // hinhThuc: this.isXuatNhapKhau,
            },
        });

    }

    soLuongPhieuTrinh() {
        this._quanLyHoSoService
            .countGiveBackByDocument(this.document.id)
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
