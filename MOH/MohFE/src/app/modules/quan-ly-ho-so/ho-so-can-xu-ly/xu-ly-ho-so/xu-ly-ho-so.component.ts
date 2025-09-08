import { PopupChiaSeHoSoComponent } from './popup-chia-se-ho-so/popup-chia-se-ho-so.component';
import { style } from '@angular/animations';
import { LoaiQuyTrinh } from './../../../../models/Processes.Model';
import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import {
    HinhThucValue,
    LoaiGiayToMuaBan,
    LoaiHinhENUM,
    TrangThaiHoSo,
} from 'app/models/Document.Model';
import { QuanLyHoSoService } from '../../quan-ly-ho-so.service';
import { interval, takeUntil } from 'rxjs';
import { MatCheckboxModule } from '@angular/material/checkbox';
import {
    ActionCode,
    RoleStepInProcess,
    RoleStepInProcessXULY,
} from 'app/models/RoleStepInProcess.Model';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import {
    MatDialog,
    MatDialogModule,
    MatDialogRef,
} from '@angular/material/dialog';
import { PopupNhapLyDoXuLyComponent } from './popup-nhap-ly-do-xu-ly/popup-nhap-ly-do-xu-ly.component';
import { MatTableModule } from '@angular/material/table';
import { PopupCapGiayPhepComponent } from '../../popup-cap-giay-phep/popup-cap-giay-phep.component';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { PageDirect, PageUrl } from 'app/models/PageDirection.Model';
import { PopupXuLyDieuChinhHoSoComponent } from '../../popup-xu-ly-dieu-chinh-ho-so/popup-xu-ly-dieu-chinh-ho-so.component';
import { PopupXuLyYeuCauRutComponent } from '../../popup-xu-ly-yeu-cau-rut/popup-xu-ly-yeu-cau-rut.component';
import { MatSidenavModule } from '@angular/material/sidenav';
import { DocumentHistoryModel } from 'app/models/DocumentHistory.Model';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { PopupDongYXuLyComponent } from './popup-dong-y-xu-ly/popup-dong-y-xu-ly.component';
import { IStepDocModel } from 'app/models/StepDoc.Model';
import { MatTooltipModule } from '@angular/material/tooltip';
import { IAttachmentModel } from 'app/models/AttachmentFile.Model';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';
import { PopupDanhSachDeXuatComponent } from '../../popup-danh-sach-de-xuat/popup-danh-sach-de-xuat.component';
import { MatChipsModule } from '@angular/material/chips';
import { CongVanChoBcaComponent } from '../cong-van-cho-bca/cong-van-cho-bca.component';
import { PopupDanhSachPhieuTrinhComponent } from '../../popup-xu-ly-hang-loat/popup-danh-sach-phieu-trinh/popup-danh-sach-phieu-trinh.component';
import { PopupPhanCongComponent } from './popup-phan-cong/popup-phan-cong.component';
import { PopupThamDinhHoSoComponent } from './popup-tham-dinh-ho-so/popup-tham-dinh-ho-so.component';
import { PopupTaoVanBanComponent } from './popup-tao-van-ban/popup-tao-van-ban.component';
import { PopupXacNhanThanhToanComponent } from './popup-xac-nhan-thanh-toan/popup-xac-nhan-thanh-toan.component';
import { Tthc01Component } from '../../../../common/van-ban/tthc-01/tthc-01.component';
import { Tthc04Component } from '../../../../common/van-ban/tthc-04/tthc-04.component'
import { PopupCapGiayPhepBytComponent } from './popup-cap-giay-phep/popup-cap-giay-phep.byt.component';
import { PopupKySoComponent } from './popup-ky-so/popup-ky-so.component';
import { PopupTraKetQuaComponent } from './popup-tra-ket-qua/popup-tra-ket-qua.component';
import { Tthc09Component } from 'app/common/van-ban/tthc-09/tthc-09.component';
import { Tthc03Component } from 'app/common/van-ban/tthc-03/tthc-03.component';
@Component({
    selector: 'app-xu-ly-ho-so',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatCheckboxModule,
        MatTableModule,
        MatDatepickerModule,
        MatNativeDateModule,
        MatDialogModule,
        MatSidenavModule,
        HttpClientModule,
        MatTooltipModule,
        MatChipsModule,
        Tthc01Component,
        Tthc04Component,
        Tthc09Component,
        Tthc03Component,
        MatTooltipModule
    ],

    templateUrl: './xu-ly-ho-so.component.html',
    styleUrls: ['./xu-ly-ho-so.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class XuLyHoSoComponent extends BaseComponent {
    actionCode = ActionCode;
    attachments: any[] = [];
    borderGates: any[] = [];
    currentStepRole: IStepDocModel;
    nextStepDoc: IStepDocModel;
    nextStepDocThuHoi: IStepDocModel;

    customFormalitys: any[] = [];
    changeInfo: any | undefined;
    dataSource: any = [];
    displayedColumns: string[] = [
        'stt',
        'casCode',
        'englishName',
        'traceName',
        'formulaChemical',
        'concentration',
        'quantity',
        'quantityUnitName',
        'describe',
        'companyName',
        'nationality',
    ];
    document: any | undefined;

    datasourceHis: DocumentHistoryModel[] = [];
    displayColumnAttachment: string[] = [
        'stt',
        'attachmentType',
        'name',
        'action',
    ];
    datasourceAttachment: IAttachmentModel[] = [];
    isLoading: boolean = false;
    isHoSoDeXuat: boolean = false;
    isPhieuTrinh: boolean = false;
    isVanBan: boolean = false;
    isLicensed: boolean = false;
    loaiHinh = LoaiHinhENUM;
    loaiQuyTrinh = LoaiQuyTrinh;
    loaiGiayTo = LoaiGiayToMuaBan;
    lengthRequests: number = 0;
    slPhieuTrinh: number = 0;
    trangThaiHoSo = TrangThaiHoSo;
    vehicles: any[] = [];
    showQuyTrinh: boolean = false;
    showAttachment: boolean = false;
    roles = RoleStepInProcessXULY;
    requestDocumentLicense: any[] = [];
    pageIndex: number = 0;
    pageDir = PageDirect;
    pageUrl = PageUrl;
    perrmissionEditRetrieve: any = {
        isEditLicense: false,
        isRetrieveLicense: false,
    };
    stepDocs: IStepDocModel[] = [];
    urlFromQuery = '';
    recallOrGiveBack: string = '';
    private popupOpened = false;
    pageBack: string;
    file: any;
    fileName: any;
    fileType: any;
    hinhThucHoSo = HinhThucValue;
    isXuatNhapKhau: string = '';
    viewDetailTienChat: boolean = false;
    dataDocumentDetail: any = null;
    documentTypeCode = null;
    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private _fuseConfirmService: FuseConfirmationService,
        private _dialog: MatDialog
    ) {
        super();
        this.pageIndex = this._route.snapshot.queryParamMap.get('pageIndex')
            ? parseInt(this._route.snapshot.queryParamMap.get('pageIndex'))
            : 0;
        this.urlFromQuery = this._route.snapshot.queryParamMap.get('pageBack');
        if (this.urlFromQuery != this.pageDir.CANXULY) {
            this.roles = RoleStepInProcess;
        }

        this.isXuatNhapKhau =
            this._route.snapshot.queryParamMap.get('hinhThuc') ??
            this.hinhThucHoSo.NHAPKHAU;
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.currentStepRole = undefined;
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
                    // this.setInterValCheckDom();
                    this.getCurrentStep();
                    this.getNextStep();
                    this.getDrugPrecursor();
                    this.getBorderGates();
                    this.getCustomFormality();
                    this.getVehicles();
                    this.getPermisstion();
                    this.getAllStepByDocument();
                    this.soLuongPhieuTrinh();
                    this.getDocumentDetail();
                    if (this.pageDir.THEODOI && !this.document.isLicensed) {
                        this.checkRecallDocOrGiveBackByDocument();
                    }
                    if (this.document?.id) {
                        localStorage.setItem('coded', this.document.documentTypeCode);
                        this.documentTypeCode = this.document.documentTypeCode
                    }
                    this.changeDetectorRef.markForCheck();
                }
            });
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
            this._router.navigate([_url, this.document.id], {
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

        this._router.navigate([_url, this.document.id], {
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
    getCurrentStep() {
        let _loaiQuyTrinh = this.loaiQuyTrinh.XULY;

        if (this.urlFromQuery != this.pageDir.CANXULY) {
            _loaiQuyTrinh = '';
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
    checkRecallDocOrGiveBackByDocument() {
        this._quanLyHoSoService
            .checkRecallDocOrGiveBackByDocument(this.document.id)
            .subscribe((result) => {
                if (result) {
                    this.recallOrGiveBack = result.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getNextStep() {
        if (this.document.isProcessingRetrieveLicense) {
            this._quanLyHoSoService
                .getNextStepByDocument(
                    this.document.id,
                    this.loaiQuyTrinh.THUHOI
                )
                .subscribe((result) => {
                    if (result) {
                        this.nextStepDoc = result?.data;
                        this.changeDetectorRef.markForCheck();
                    }
                });
        } else if (this.document.isProcessingEditLicense) {
            this._quanLyHoSoService
                .getNextStepByDocument(
                    this.document.id,
                    this.loaiQuyTrinh.DIEUCHINH
                )
                .subscribe((result) => {
                    if (result) {
                        this.nextStepDoc = result?.data;
                        this.changeDetectorRef.markForCheck();
                    }
                });
        } else {
            this._quanLyHoSoService
                .getNextStepByDocument(this.document.id)
                .subscribe((result) => {
                    if (result) {
                        this.nextStepDoc = result?.data;
                        this.changeDetectorRef.markForCheck();
                    }
                });
        }
    }
    getPermisstion() {
        this._quanLyHoSoService
            .getPerrmissionEditRetrieveLicense(this.document.id)
            .subscribe((response) => {
                if (response.status) {
                    this.perrmissionEditRetrieve = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getAllStepByDocument() {
        let _loaiQuyTrinh = this.loaiQuyTrinh.XULY;

        if (this.urlFromQuery != this.pageDir.CANXULY) {
            _loaiQuyTrinh = '';
        }
        this._quanLyHoSoService
            .getAllStep(this.document.id, _loaiQuyTrinh)
            .subscribe((response) => {
                this.showQuyTrinh = true;
                this.stepDocs = response.data;
                this.changeDetectorRef.markForCheck();
            });
    }
    btnShowRequestEdit() {
        const _dialogRef = this._dialog.open(PopupDanhSachDeXuatComponent, {
            width: '80vw',
            data: this.document.id,
            panelClass: 'overflow-auto',
            disableClose: true,
        });
        _dialogRef.afterClosed().subscribe((result) => {
            console.log('result: ', result);
        });
    }
    btnXuLy(role: any) {
        // window.alert('hello DuowngTora');
        // this._toast.warning('\r\n hello DuowngTora \r\n', {
        //     duration: 5000,
        // });
        if (this.isLoading) return;
        this.isLoading = true;


        console.log(this.document);
        let _obj = {
            documentId: this.document.id,
            action: role.action_key,
            nextUserId: this.nextStepDoc?.defaultUser?.id,
            nswCode: this.document.nswCode,
        };

        let dialogRef: MatDialogRef<any>;
        switch (role.action_key) {
            case this.actionCode.THUHOIGIAYPHEP:
                this._quanLyHoSoService
                    .getNextStepByDocument(
                        this.document.id,
                        this.loaiQuyTrinh.THUHOI
                    )
                    .subscribe((result) => {
                        if (result) {
                            this.nextStepDocThuHoi = result?.data;
                            _obj.nextUserId =
                                this.nextStepDocThuHoi.defaultUser?.id;
                            if (this.nextStepDocThuHoi.userInStepDocs.length) {
                                _obj.nextUserId =
                                    this.nextStepDocThuHoi.userInStepDocs[0]?.id;
                            }

                            dialogRef = this._dialog.open(
                                PopupDongYXuLyComponent,
                                {
                                    width: '40vw',
                                    data: {
                                        title: role.value,
                                        obj: _obj,
                                        idUserGroup:
                                            this.nextStepDocThuHoi?.userGroup
                                                ?.id,
                                        isRetrieve: true,
                                    },
                                    disableClose: true,
                                }
                            );
                            dialogRef.afterClosed().subscribe({
                                next: (result) => {
                                    this.isLoading = false;
                                    if (result.status) {
                                        this.backPage();
                                    }
                                },
                                error: (err) => {
                                    console.log(err);
                                    this.isLoading = false;
                                },
                            });
                            this.changeDetectorRef.markForCheck();
                        }
                    });
                break;
            case this.actionCode.PHEDUYET:
                dialogRef = this._dialog.open(PopupCapGiayPhepComponent, {
                    width: '80vw',
                    data: {
                        action: role.action_key,
                        document: this.document,
                        drug: this.dataSource,
                        borderGates: this.borderGates,
                        formalities: this.customFormalitys,
                        vehicles: this.vehicles,
                        customFormalitys: this.customFormalitys,
                        isView: true,
                        nextUserId: this.nextStepDoc
                            ? this.nextStepDoc?.defaultUser?.id
                            : null,
                        isEditLicense: this.document.isProcessingEditLicense,
                    },
                    panelClass: 'overflow-auto',
                    disableClose: true,
                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        this.isLoading = false;
                        if (result) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });

                if (!this.popupOpened && this.slPhieuTrinh > 0) {
                    this.popupOpened = true;
                    this._fuseConfirmService.open({
                        title: this._translocoService.translate('xacNhan'),
                        message: this._translocoService.translate(
                            'banCoPhieuTrinhCanXuLy'
                        ),
                    });
                }
                break;
            case this.actionCode.TIEPNHANHOSO:
            case this.actionCode.DONGY:
                dialogRef = this._dialog.open(PopupDongYXuLyComponent, {
                    width: '40vw',
                    data: {
                        title: role.value,
                        obj: _obj,
                        idUserGroup: this.nextStepDoc
                            ? this.nextStepDoc?.userGroup?.id
                            : null,
                    },
                    disableClose: true,
                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        this.isLoading = false;
                        if (result.status) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });
                if (!this.popupOpened && this.slPhieuTrinh > 0) {
                    this.popupOpened = true;
                    this._fuseConfirmService.open({
                        title: this._translocoService.translate('xacNhan'),
                        message: this._translocoService.translate(
                            'banCoPhieuTrinhCanXuLy'
                        ),
                    });
                }
                break;
            case this.actionCode.TUCHOI:
            case this.actionCode.YEUCAUBOSUNG:
            case this.actionCode.YEUCAUKHACPHUC:
            case this.actionCode.TUCHOINSW:
            case this.actionCode.PHEDUYETTHAMXET:
            case this.actionCode.TRALAI:
                dialogRef = this._dialog.open(PopupNhapLyDoXuLyComponent, {
                    width: '40vw',
                    data: {
                        title: role.value,
                        action: role.action_key,
                        obj: _obj,
                    },
                    disableClose: true,
                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        this.isLoading = false;
                        if (result.status) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });

                if (!this.popupOpened && this.slPhieuTrinh > 0) {
                    this.popupOpened = true;
                    this._fuseConfirmService.open({
                        title: this._translocoService.translate('xacNhan'),
                        message: this._translocoService.translate(
                            'banCoPhieuTrinhCanXuLy'
                        ),
                    });
                }
                break;
            case this.actionCode.TRAKETQUA:
                dialogRef = this._dialog.open(PopupTraKetQuaComponent, {
                    width: '50vw',
                    data: {
                        title: role.value,
                        action: role.action_key,
                        obj: _obj,
                    },
                    disableClose: true,
                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        this.isLoading = false;
                        if (result.status) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });

                if (!this.popupOpened && this.slPhieuTrinh > 0) {
                    this.popupOpened = true;
                    this._fuseConfirmService.open({
                        title: this._translocoService.translate('xacNhan'),
                        message: this._translocoService.translate(
                            'banCoPhieuTrinhCanXuLy'
                        ),
                    });
                }
                break;
            case this.actionCode.DIEUCHINHGIAYPHEP:
                this._quanLyHoSoService
                    .getNextStepByDocument(
                        this.document.id,
                        this.loaiQuyTrinh.DIEUCHINH
                    )
                    .subscribe((result) => {
                        if (result) {
                            this.nextStepDoc = result?.data;
                            dialogRef = this._dialog.open(
                                PopupCapGiayPhepComponent,
                                {
                                    width: '80vw',
                                    data: {
                                        action: role.action_key,
                                        document: this.document,
                                        drug: this.dataSource,
                                        borderGates: this.borderGates,
                                        formalities: this.customFormalitys,
                                        vehicles: this.vehicles,
                                        nextUserId:
                                            this.nextStepDoc?.defaultUser?.id,
                                        idUserGroup:
                                            this.nextStepDoc?.userGroup?.id,
                                        isEdit: true,
                                    },
                                    panelClass: 'overflow-auto',
                                    disableClose: true,
                                }
                            );
                            dialogRef.afterClosed().subscribe({
                                next: (result) => {
                                    this.isLoading = false;
                                    if (result) {
                                        this.backPage();
                                    }
                                },
                                error: (err) => {
                                    console.log(err);
                                    this.isLoading = false;
                                },
                            });
                            this.changeDetectorRef.markForCheck();
                        }
                    });

                break;
            case this.actionCode.SOANGIAYPHEP:
                dialogRef = this._dialog.open(PopupCapGiayPhepComponent, {
                    width: '80vw',
                    data: {
                        action: role.action_key,
                        document: this.document,
                        drug: this.dataSource,
                        borderGates: this.borderGates,
                        formalities: this.customFormalitys,
                        vehicles: this.vehicles,
                        nextUserId: this.nextStepDoc?.defaultUser?.id,
                        idUserGroup: this.nextStepDoc?.userGroup?.id,
                    },
                    panelClass: 'overflow-auto',
                    disableClose: true,
                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        this.isLoading = false;
                        if (result) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });
                break;
            case this.actionCode.CAPGIAYPHEP:
            case this.actionCode.XEMGIAYPHEP:
                dialogRef = this._dialog.open(PopupCapGiayPhepComponent, {
                    width: '80vw',
                    data: {
                        action: role.action_key,
                        document: this.document,
                        drug: this.dataSource,
                        borderGates: this.borderGates,
                        formalities: this.customFormalitys,
                        vehicles: this.vehicles,
                        isView: true,
                        nextUserId: this.nextStepDoc?.defaultUser?.id,
                        isEditLicense: this.document.isProcessingEditLicense,
                    },
                    panelClass: 'overflow-auto',
                    disableClose: true,
                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        this.isLoading = false;
                        if (result) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });

                break;
            case this.actionCode.XUATCONGVAN:
            case this.actionCode.PHANCONG:
                dialogRef = this._dialog.open(PopupPhanCongComponent, {
                    width: '40vw',
                    data: {
                        title: role.value,
                        obj: _obj,
                        idUserGroup: this.nextStepDoc
                            ? this.nextStepDoc?.userGroup?.id
                            : null,
                    },
                    disableClose: true,
                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        this.isLoading = false;
                        if (result.status) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });
                if (!this.popupOpened && this.slPhieuTrinh > 0) {
                    this.popupOpened = true;
                    this._fuseConfirmService.open({
                        title: this._translocoService.translate('xacNhan'),
                        message: this._translocoService.translate(
                            'banCoPhieuTrinhCanXuLy'
                        ),
                    });
                }
                break;
            case this.actionCode.THAMDINHHOSO:
                dialogRef = this._dialog.open(PopupThamDinhHoSoComponent, {
                    width: '40vw',
                    data: {
                        title: role.value,
                        obj: _obj,
                        idUserGroup: this.nextStepDoc
                            ? this.nextStepDoc?.userGroup?.id
                            : null,
                        document: this.document
                    },
                    disableClose: true,
                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        this.isLoading = false;
                        if (result.status) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });
                if (!this.popupOpened && this.slPhieuTrinh > 0) {
                    this.popupOpened = true;
                    this._fuseConfirmService.open({
                        title: this._translocoService.translate('xacNhan'),
                        message: this._translocoService.translate(
                            'banCoPhieuTrinhCanXuLy'
                        ),
                    });
                }
                break;
            case this.actionCode.TAOVANBAN:
                dialogRef = this._dialog.open(PopupTaoVanBanComponent, {
                    width: '60vw',
                    data: {
                        title: role.value,
                        obj: _obj,
                        idUserGroup: this.nextStepDoc
                            ? this.nextStepDoc?.userGroup?.id
                            : null,
                        document: this.document
                    },
                    disableClose: true,

                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        this.isLoading = false;
                        if (result.status) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });
                if (!this.popupOpened && this.slPhieuTrinh > 0) {
                    this.popupOpened = true;
                    this._fuseConfirmService.open({
                        title: this._translocoService.translate('xacNhan'),
                        message: this._translocoService.translate(
                            'banCoPhieuTrinhCanXuLy'
                        ),
                    });
                }
                break;
            case this.actionCode.XACNHANTHANHTOAN:
                dialogRef = this._dialog.open(PopupXacNhanThanhToanComponent, {
                    width: '60vw',
                    data: {
                        title: role.value,
                        obj: _obj,
                        idUserGroup: this.nextStepDoc
                            ? this.nextStepDoc?.userGroup?.id
                            : null,
                        document: this.document
                    },
                    disableClose: true,
                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        console.log("resultresult", result)
                        this.isLoading = false;
                        if (result.status) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });
                break;
            case this.actionCode.KYSO:
                dialogRef = this._dialog.open(PopupKySoComponent, {
                    width: '40vw',
                    data: {
                        title: role.value,
                        obj: _obj,
                        idUserGroup: this.nextStepDoc
                            ? this.nextStepDoc?.userGroup?.id
                            : null,
                    },
                    disableClose: true,
                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        this.isLoading = false;
                        if (result.status) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });
                if (!this.popupOpened && this.slPhieuTrinh > 0) {
                    this.popupOpened = true;
                    this._fuseConfirmService.open({
                        title: this._translocoService.translate('xacNhan'),
                        message: this._translocoService.translate(
                            'banCoPhieuTrinhCanXuLy'
                        ),
                    });
                }
                break;
            case this.actionCode.CHIASE:
                dialogRef = this._dialog.open(PopupChiaSeHoSoComponent, {
                    width: '40vw',
                    data: {
                        title: role.value,
                        obj: _obj,
                        document: this.document,
                        idUserGroup: this.nextStepDoc
                            ? this.nextStepDoc?.userGroup?.id
                            : null,
                    },
                    disableClose: true,
                });
                dialogRef.afterClosed().subscribe({
                    next: (result) => {
                        this.isLoading = false;
                        if (result.status) {
                            this.backPage();
                        }
                    },
                    error: (err) => {
                        console.log(err);
                        this.isLoading = false;
                    },
                });
                if (!this.popupOpened && this.slPhieuTrinh > 0) {
                    this.popupOpened = true;
                    this._fuseConfirmService.open({
                        title: this._translocoService.translate('xacNhan'),
                        message: this._translocoService.translate(
                            'banCoPhieuTrinhCanXuLy'
                        ),
                    });
                }
                break;
            default:
                this.isLoading = false;
                break;
        }
    }

    showDanhSachPhieuTrinh(documentIds: any[]) {
        const dialogRef = this._dialog.open(PopupDanhSachPhieuTrinhComponent, {
            width: '60vw',
            data: documentIds,
        });

        this.popupOpened = true;
    }

    btnXuLyRecallOrGiveBack() {
        if (this.isLoading) return;
        this.isLoading = true;

        let _obj: any = {
            documentId: this.document.id,
            action: this.recallOrGiveBack,
        };
        let dialogRef: MatDialogRef<any>;

        let title;
        if (this.recallOrGiveBack == this.actionCode.GUIPHIEUTRINH) {
            title = this._translocoService.translate('guiPhieuTrinh');
            _obj.statusGiveBack = 'DaGui';
        } else {
            title = this._translocoService.translate('thuHoi');
        }

        dialogRef = this._dialog.open(PopupNhapLyDoXuLyComponent, {
            width: '40vw',
            data: {
                title: title,
                obj: _obj,
            },
            disableClose: true,
        });
        dialogRef.afterClosed().subscribe({
            next: (result) => {
                this.isLoading = false;
                if (result.status) {
                    this.backPage();
                }
            },
            error: (err) => {
                console.log(err);
                this.isLoading = false;
            },
        });
        this.changeDetectorRef.markForCheck();
    }

    btnXuLyDieuChinh() {
        const dialogRef = this._dialog.open(PopupXuLyDieuChinhHoSoComponent, {
            width: '100%',
            height: '100vh',
            data: {
                document: this.document,
                drug: this.dataSource,
                borderGates: this.borderGates,
                formalities: this.customFormalitys,
                vehicles: this.vehicles,
                idUserGroup: this.nextStepDoc?.userGroup?.id,
                nextUserId: this.nextStepDoc?.defaultUser?.id,
                isHandleNswRequestEdit:
                    this.currentStepRole?.isHandleNswRequestEdit,
                sttCurrentStep: this.currentStepRole.sttInProcess,
            },
            disableClose: true,
            panelClass: 'overflow-auto',
        });
        dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this.backPage();
            }
        });
    }
    btnXuLyRut() {
        const dialogRef = this._dialog.open(PopupXuLyYeuCauRutComponent, {
            width: '40vw',
            data: this.document,
            disableClose: true,
        });
        dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this.backPage();
            }
        });
    }

    btnShowAttachment() {
        this.showAttachment = true;
        this.showQuyTrinh = false;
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
        let _querryParam = {};
        if (this.urlFromQuery == this.pageDir.DACAPGIAYPHEP) {
            _querryParam = {
                pageIndex: this.pageIndex,
                isHoSoDeXuat: this.isHoSoDeXuat,
                // hinhThuc: this.isXuatNhapKhau,
            };
        } else {
            _querryParam = {
                pageIndex: this.pageIndex,
                // hinhThuc: this.isXuatNhapKhau,
            };
        }
        this._router.navigate([`ho-so/${_url}`], {
            queryParams: _querryParam,
        });
    }
    clickToShowQuyTrinh() {
        this.showQuyTrinh = true;
        this.showAttachment = false;
    }
    clickToPreviewFile(file: any) {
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

    // btnKetXuatCongVan() {
    //     const dialogRef = this._dialog.open(CongVanChoBcaComponent, {
    //         width: '80vw',
    //         panelClass: 'overflow-auto',
    //     });
    // }

    clickToDowload(attachmentModel: any) {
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
        this.isLoading = true;
        this._quanLyHoSoService
            .getDocumentDetail(this.document.documentTypeCode, this.document.id)
            .subscribe({
                next: (response) => {
                    this.dataDocumentDetail = response.data || null;
                    this.isLoading = false;
                    this.changeDetectorRef.markForCheck();
                },
                error: (error) => {
                    console.error('Error fetching document detail:', error);
                    this.dataDocumentDetail = null;
                    this.isLoading = false;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
}
