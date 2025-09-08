import { CommonModule, DatePipe } from '@angular/common';
import {
    ChangeDetectorRef,
    Component,
    HostListener,
    Inject,
} from '@angular/core';
import {
    MAT_DIALOG_DATA,
    MatDialog,
    MatDialogClose,
    MatDialogRef,
} from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatTableModule } from '@angular/material/table';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { QuanLyHoSoService } from '../quan-ly-ho-so.service';
import { HinhThucValue, IDocumentModel } from 'app/models/Document.Model';
import { FormControl, FormsModule } from '@angular/forms';
import {
    auditTime,
    concat,
    concatMap,
    debounceTime,
    elementAt,
    forkJoin,
    map,
    Observable,
    of,
    ReplaySubject,
    takeUntil,
    toArray,
} from 'rxjs';
import { SelectionModel } from '@angular/cdk/collections';
import {
    MatCheckboxChange,
    MatCheckboxModule,
} from '@angular/material/checkbox';
import { MatSelectModule } from '@angular/material/select';
import { PopupKetQuaXuLyComponent } from './popup-ket-qua-xu-ly/popup-ket-qua-xu-ly.component';
import { HTTP_INTERCEPTORS, HttpClient } from '@angular/common/http';
import { ILicenseModel } from 'app/models/Licenses.Model';
import { IDrugPrecursorModel } from 'app/models/DrugPrecursor.Model';
import { authInterceptor } from 'app/core/auth/auth.interceptor';
import { differenceInCalendarDays } from 'date-fns';
import { PopupDanhSachPhieuTrinhComponent } from './popup-danh-sach-phieu-trinh/popup-danh-sach-phieu-trinh.component';
import { ActionCode } from 'app/models/RoleStepInProcess.Model';
import { css_cv } from 'app/models/Common.Model';
import { TempCongVanBcaComponent } from '../temp-cong-van-bca/temp-cong-van-bca.component';
import { User } from 'app/core/user/user.types';
import { UserService } from 'app/core/user/user.service';
import { update } from 'lodash';
import { brands } from 'app/mock-api/apps/ecommerce/inventory/data';
// import { merge } from 'lodash';

@Component({
    selector: 'app-popup-xu-ly-hang-loat',
    templateUrl: './popup-xu-ly-hang-loat.component.html',
    styleUrls: ['./popup-xu-ly-hang-loat.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTableModule,
        MatPaginatorModule,
        MatCheckboxModule,
        MatSelectModule,
        FormsModule,
        TempCongVanBcaComponent,
    ],
    providers: [
        DatePipe,

        // {
        //     provide: HTTP_INTERCEPTORS,
        //     useFactory: authInterceptor,
        //     multi: true,
        // },
    ],
})
export class PopupXuLyHangLoatComponent extends BaseComponent {
    action: string;
    actionCode = ActionCode;
    arrData: any[] = [];
    arrDocument: IDocumentModel[] = [];
    css_cv = css_cv;
    displayedColumns: string[] = [
        'select',
        'stt',
        'loaiHoSo',
        'code',
        // 'purpose',
        'companyName',
        'ngayTra',
        // 'nextUserProcecss',
        'reason',
        'stepStatusName',
    ];
    hoSos: IDocumentModel[] = [];
    allHoSos: IDocumentModel[] = [];
    isLoading: boolean = false;
    length: number = 0;
    soCongVanDocument: any;
    // kyHieuCtrl = new FormControl('{stt}GPXK');
    stt: number = 1;
    selectedHoso: any = {};
    searchCtrl = new FormControl('');
    searchObj: IDocumentModel = {};
    selection = new SelectionModel<IDocumentModel>(true, []);
    reasonAllCtrl = new FormControl('');
    pageIndex: number = 0;
    isView: boolean = false;
    license: ILicenseModel | undefined;
    editDrugPrecursors: IDrugPrecursorModel[] = [];
    drugPrecursors: any[] = [];
    borderGates: any[] = [];
    ngayHetHanCtrl = new FormControl(null);
    // soKyHieuCtrl = new FormControl();
    // soCongVanCtrl: number = 0;
    private popupOpened = false;
    licenseDefault: ILicenseModel | undefined;
    urlLicense: string = '';
    hinhThucHoSo = HinhThucValue;
    isXuatNhapKhau: string = '';
    type: string = '';
    checkAll: boolean = false;
    allSl: number = 0;

    user: User;
    danhSachLyDoGoiY: string[] = [];
    listDanhSachLyDoGoiY: string[] = [];
    isShowDanhSachGoiy: boolean = false;
    documentStatusMap: Map<string, boolean> = new Map();

    // biến hỗ trợ xử lý ký số hàng loạt
    Max_Concurent_Get_SupportDocument: number = 10;     // số lượng hồ sơ xử lý đồng thời khi ký số hàng loại;
    indexOfDocument: number = 0;                        // index document đang lấy bản ghi
    isContinueGetSupportDocument: boolean = false;      // cờ đánh dấu cho việc có tiếp tục lấy dữ liệu SupportDocument(PDF File) nữa hay không 
    _supportDocumentSignSubject: ReplaySubject<any> = new ReplaySubject<any>();     // Subject lưu thông tin stream xử lý ký số SupportDocument (thực hiện call USB để ký số)
    _documentSignSubject: ReplaySubject<any[]> = new ReplaySubject<any[]>();        // Subject lưu thông tin stream xử lý lấy file theo Document (call để lấy dữ liệu PDF File)
    _documentProcessSubject: ReplaySubject<any[]> = new ReplaySubject<any[]>();     // Subject lưu thông tin stream xử lý hồ sơ Document (xử lý hồ sơ)

    constructor(
        private dialogRef: MatDialogRef<PopupXuLyHangLoatComponent>,
        private _quanLyHoSoService: QuanLyHoSoService,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private _httpClient: HttpClient,
        private _datePipe: DatePipe,
        private _userService: UserService,
        private _dialog: MatDialog
    ) {
        super();
        this.action = data.action;
        this.type = data.type;
        if (this.type === this.hinhThucHoSo.NHAPKHAU) {
            this.isXuatNhapKhau = this.hinhThucHoSo.NHAPKHAU;
        } else {
            this.isXuatNhapKhau = this.hinhThucHoSo.XUATKHAU;
        }
        this.searchObj = {
            purpose: this.searchCtrl.value?.trim(),
            code: this.searchCtrl.value?.trim(),
            // hinhThuc: this.isXuatNhapKhau,
        };
        this.getHoSoPaging({ pageIndex: 0, pageSize: 10, length: 10 });
        if (
            this.action === this.actionCode.DONGY ||
            this.action === this.actionCode.TIEPNHANHOSO ||
            this.action === this.actionCode.CAPGIAYPHEP ||
            this.action === this.actionCode.KYSO ||
            this.action === this.actionCode.PHANCONG
        ) {
            const ngayTraIndex = this.displayedColumns.indexOf('ngayTra');
            const reasonIndex = this.displayedColumns.indexOf('reason');
            if (ngayTraIndex > -1 && reasonIndex > -1) {
                this.displayedColumns.splice(
                    ngayTraIndex + 1,
                    0,
                    'nextUserProcecss'
                );
            }
        }
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.reasonAllCtrl.valueChanges
            .pipe(debounceTime(500))
            .subscribe((newValue) => {
                this.hoSos.map((ele: any) => {
                    if (this.selectedHoso[ele.id]) {
                        ele.reason = newValue;
                    }
                });
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyHoSoService.hoSoXuLyHangLoat
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((hoSos: any) => {
                if (hoSos && hoSos.data) {
                    this.stt = this.pageIndex * 5;
                    this.hoSos = hoSos.data.map((ele) => {
                        this.stt++;
                        if (this.selectedHoso[ele.id]) {
                            this.selectedHoso[ele.id].reason =
                                this.reasonAllCtrl.value ?? '';
                            return this.selectedHoso[ele.id];
                        }
                        ele.stt = this.stt;

                        return ele;
                    });
                    this.length = hoSos.totalRecord;
                } else {
                    this.hoSos = [];
                    this.length = 0;
                }

                this.isLoading = false;
                this.changeDetectorRef.markForCheck();
            });
        // this.kyHieuCtrl.valueChanges.subscribe((newValue) => {
        //     console.log('newValue: ', newValue);
        //     if (!newValue.includes('{stt}')) {
        //         this._toast.warning('Mất key');
        //     }
        // });

        this.getUserInfo();
        this.loadDanhSachLyDoGoiy();
    }
    btnSearch() {
        this.searchObj = {
            companyName: this.searchCtrl.value?.trim(),
            nswCode: this.searchCtrl.value?.trim(),
            address: this.searchCtrl.value?.trim(),
            taxCode: this.searchCtrl.value?.trim(),
            // hinhThuc: this.isXuatNhapKhau,
        };
        this.getHoSoPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    getHoSoPaging(event: PageEvent) {
        if (this.isLoading) return;
        this.isLoading = true;
        this.pageIndex = event.pageIndex;
        this._quanLyHoSoService
            .searchAllDocumentByAction(
                this.searchObj,
                this.data.action,
                this.data.loaiQuyTrinh,
                event
            )
            .subscribe({
                error: () => {
                    this.hoSos = [];
                    this.length = 0;
                    this.changeDetectorRef.markForCheck();
                },
            });
    }
    btnSave() {
        if (!Object.keys(this.selectedHoso).length) {
            return this._toast.error(
                this._translocoService.translate('invalidSelectedHoSo')
            );
        }

        if (this.isLoading) return;
        this.isLoading = true;
        this.arrData = [];

        for (const key of Object.keys(this.selectedHoso)) {
            const element = this.selectedHoso[key];

            if (
                this.action == this.actionCode.TUCHOINSW ||
                this.action == this.actionCode.TRALAI
            ) {
                if (!element.reason || element.reason.trim() === '') {
                    this.isLoading = false;
                    return this._toast.error(
                        this._translocoService.translate('vuiLongNhapLyDo')
                    );
                }

                this.saveReasonToLocalStorage(element.reason);
            }

            let _obj = {
                documentId: key,
                action: this.data.action,
                nextUserId: element.defaultUser?.id,
                reason: element.reason,
                nswCode: element.nswCode
            };
            this.arrData.push(_obj);
        }

        if (this.action == this.actionCode.XUATCVHANGLOAT) {
            let _arrId = this.selection.selected.map((ele) => {
                return ele.id;
            });
            // this.getSoCongVan(_arrId);
            this._quanLyHoSoService.getDispatchNumbers(_arrId).subscribe({
                next: (response: any) => {
                    this.soCongVanDocument = response.data;
                    this._httpClient
                        .post(this._api.getDocumentFullData(), _arrId)
                        .subscribe({
                            next: (response: any) => {
                                if (response.status) {
                                    this.arrDocument = response.data.filter(
                                        (ele) => ele
                                    );
                                    this.changeDetectorRef.markForCheck();
                                    setTimeout(() => {
                                        let mywindow = window.open(
                                            '',
                                            '',
                                            'height=850,width=1100'
                                        );
                                        let title =
                                            '<html><head><title>Công văn</title>';
                                        let css = `<style>${css_cv}</style>`;
                                        let content =
                                            '</head><body>' +
                                            document.getElementById(
                                                'contentPrint'
                                            ).innerHTML +
                                            '</body></html>';
                                        let divContent = title + css + content;

                                        mywindow.document.write(divContent);
                                        this.isLoading = false;
                                        mywindow.document.close(); // necessary for IE >= 10

                                        mywindow.print();
                                    }, 500);
                                }
                            },
                            error: (err) => {},
                        });
                },
            });
            return;
        }
        const documentIds = this.arrData.map((item) => item.documentId);

        const key = documentIds.sort().join('-');
        const status = this.documentStatusMap.get(key);

        if (status) {
            if (this.action === 'LICENSING_NSW_DOC') {
                let documentIds = this.arrData.map((item) => item.documentId);
                const uuidArray = Array.from(new Set(documentIds));
                // this.btnCapPhepHangLoat(uuidArray, this.arrData);
                this.btnCapPhepHangLoatBanCoYeu(uuidArray, this.arrData);
            } else if (this.action == "SIGNATURE") {
                let documentIds = this.arrData.map((item) => item.documentId);
                const uuidArray = Array.from(new Set(documentIds));
                // this.btnCapPhepHangLoat(uuidArray, this.arrData);
                this.btnKySoHangLoat(uuidArray, this.arrData);
            } else {
                this.processExecute(this.arrData);
            }
        } else {
            this._quanLyHoSoService
                .checkGiveBackByDocuments(documentIds)
                .subscribe({
                    next: (response) => {
                        this.isLoading = false;
                        if (response.totalRecord > 0) {
                            const documentIdsFromResponse = response.data.map(
                                (item: any) => item.id
                            );
                            this.showDanhSachPhieuTrinh(
                                documentIdsFromResponse
                            );
                        } else {
                            if (this.action === 'LICENSING_NSW_DOC') {
                                let documentIds = this.arrData.map(
                                    (item) => item.documentId
                                );
                                const uuidArray = Array.from(
                                    new Set(documentIds)
                                );
                                this.btnCapPhepHangLoatBanCoYeu(
                                    uuidArray,
                                    this.arrData
                                );
                            } else if (this.action == "SIGNATURE") {
                                let documentIds = this.arrData.map(
                                    (item) => item.documentId
                                );
                                const uuidArray = Array.from(
                                    new Set(documentIds)
                                );
                                this.btnKySoHangLoat(uuidArray, this.arrData);
                            } else {
                                this.processExecute(this.arrData);
                            }
                        }
                    },
                    error: (err) => {
                        this.isLoading = false;
                        this._toast.error(err.message);
                    },
                });
        }
    }

    showDanhSachPhieuTrinh(documentIds: any[]) {
        const dialogRef = this._dialog.open(PopupDanhSachPhieuTrinhComponent, {
            width: '60vw',
            data: documentIds,
        });

        const key = documentIds.join('-');

        this.documentStatusMap.set(key, true);

        dialogRef.afterClosed().subscribe((result) => {
            if (result && result.key === 'close') {
                this.dialogRef.close(false);
            }
        });
    }
    btnCapPhepHangLoatBanCoYeu(documentIds: string[], _arrData: any) {
        // lấy thông tin ký trong USB
        forkJoin(
            [
                this._quanLyHoSoService.getFileBase64ByDocuments(documentIds),
                this._quanLyHoSoService.getVCGAInfo(),
                this._quanLyHoSoService.getSignatureInformationByUser(),
            ],
            (resBase64, resMst: any, resUserSignature: any) => {
                return {
                    resBase64: resBase64.data,
                    resMst: resMst,
                    resUserSignature: resUserSignature.data,
                };
            }
        ).subscribe((res) => {
            let mst: any = res.resMst;
            let base64Map = res.resBase64;
            let userSignature = res.resUserSignature;
            let dataSerial = JSON.parse(res.resMst);
            // nếu ko có thông tin mst => thông báo lỗi
            if (!mst) {
                // thông báo ko có thông tin chữ ký trong User
                return;
            }

            if (!userSignature) {
                // thông báo ko có cấu hình thông tin ký số của User
                this._toast.error(
                    this._translocoService.translate('loiThongTinKySoNguoiDung')
                );
                this.changeDetectorRef.markForCheck();
                return;
            }

            if (!dataSerial?.CertInfo?.SerialNumber) {
                return;
            }

            if (base64Map) {
                let arraySignObServable: any[] = Object.keys(base64Map).map(
                    (ele) => {
                        let base64FileData = base64Map[ele];
                        let dataSign = {
                            fileData: base64FileData.base64Content,
                            certSerial: dataSerial?.CertInfo?.SerialNumber
                                ? dataSerial?.CertInfo?.SerialNumber
                                : '',
                            signDate: null,
                            fieldName: '',
                            typeSign: '4',
                            page: '1',
                            px: 0,
                            py:
                                base64FileData.pageInfoDtoList[0].pageHeight -
                                userSignature.imageHeight,
                            pw: userSignature.imageWidth,
                            ph: base64FileData.pageInfoDtoList[0].pageHeight,
                            imageData: userSignature.imageSignBase64,
                        };
                        return this._httpClient
                            .post(
                                'http://localhost:6704/api/mobi/signpdf',
                                dataSign
                            )
                            .pipe(
                                map((res) => {
                                    return {
                                        resultSign: res,
                                        documentId: ele,
                                    };
                                })
                            );
                    }
                );

                concat(arraySignObServable)
                    .pipe(
                        concatMap((res) => res),
                        toArray()
                    )
                    .subscribe((res) => {
                        let result = {};
                        let successSignArray: any[] = res.filter((ele: any) => {
                            if (!ele.resultSign.FileDataSigned) {
                                result[ele.documentId] = false;
                                return false;
                            }
                            return true;
                        });

                        this._quanLyHoSoService
                            .processExecute(
                                successSignArray.map((ele) => {
                                    const matchingData = _arrData.find(
                                        (data) =>
                                            data.documentId === ele.documentId
                                    );
                                    return {
                                        documentId: ele.documentId,
                                        action: this.action,
                                        nextUserId: matchingData
                                            ? matchingData.nextUserId
                                            : null,
                                        licenseSignedBase64:
                                            ele.resultSign.FileDataSigned,
                                    };
                                })
                            )
                            .subscribe({
                                next: (res) => {
                                    this.isLoading = false;
                                    result = { ...res.data, ...result };
                                    this._dialog.open(
                                        PopupKetQuaXuLyComponent,
                                        {
                                            width: '40vw',
                                            data: result,
                                        }
                                    );
                                    this.btnSearch();
                                    this.checkAll = false;
                                    this.selectedHoso = {};
                                },
                                error: (err) => {
                                    this.isLoading = false;
                                    this._toast.error(err.message);
                                },
                            });
                    });
            }
        });
    }
    btnCapPhepHangLoat(documentIds: string[], _arrData: any) {
        // lấy thông tin ký trong USB
        forkJoin(
            [
                this._quanLyHoSoService.getFileBase64ByDocuments(documentIds),
                this._httpClient.get(
                    'http://localhost:6704/api/mobi/getcert?mst='
                ),
                this._quanLyHoSoService.getSignatureInformationByUser(),
            ],
            (resBase64, resMst, resUserSignature: any) => {
                return {
                    resBase64: resBase64.data,
                    resMst,
                    resUserSignature: resUserSignature.data,
                };
            }
        ).subscribe((res) => {
            let mst: any = res.resMst;
            let base64Map = res.resBase64;
            let userSignature = res.resUserSignature;

            // nếu ko có thông tin mst => thông báo lỗi
            if (!mst) {
                // thông báo ko có thông tin chữ ký trong User
            }

            if (!userSignature) {
                // thông báo ko có cấu hình thông tin ký số của User
            }

            if (base64Map) {
                let arraySignObServable: any[] = Object.keys(base64Map).map(
                    (ele) => {
                        let base64FileData = base64Map[ele];
                        let dataSign = {
                            fileData: base64FileData.base64Content,
                            certSerial: mst.Serial,
                            signDate: null,
                            fieldName: '',
                            typeSign: '4',
                            page: '1',
                            px: 0,
                            py:
                                base64FileData.pageInfoDtoList[0].pageHeight -
                                userSignature.imageHeight,
                            pw: userSignature.imageWidth,
                            ph: base64FileData.pageInfoDtoList[0].pageHeight,
                            imageData: userSignature.imageSignBase64,
                        };
                        return this._httpClient
                            .post(
                                'http://localhost:6704/api/mobi/signpdf',
                                dataSign
                            )
                            .pipe(
                                map((res) => {
                                    return {
                                        resultSign: res,
                                        documentId: ele,
                                    };
                                })
                            );
                    }
                );

                concat(arraySignObServable)
                    .pipe(
                        concatMap((res) => res),
                        toArray()
                    )
                    .subscribe((res) => {
                        let result = {};
                        let successSignArray: any[] = res.filter((ele: any) => {
                            if (!ele.resultSign.FileDataSigned) {
                                result[ele.documentId] = false;
                                return false;
                            }
                            return true;
                        });

                        this._quanLyHoSoService
                            .processExecute(
                                successSignArray.map((ele) => {
                                    const matchingData = _arrData.find(
                                        (data) =>
                                            data.documentId === ele.documentId
                                    );
                                    return {
                                        documentId: ele.documentId,
                                        action: this.action,
                                        nextUserId: matchingData
                                            ? matchingData.nextUserId
                                            : null,
                                        licenseSignedBase64:
                                            ele.resultSign.FileDataSigned,
                                    };
                                })
                            )
                            .subscribe({
                                next: (res) => {
                                    this.isLoading = false;
                                    result = { ...res.data, ...result };
                                    this._dialog.open(
                                        PopupKetQuaXuLyComponent,
                                        {
                                            width: '40vw',
                                            data: result,
                                        }
                                    );
                                    this.btnSearch();
                                    this.checkAll = false;
                                    this.selection.clear();
                                    this.selectedHoso = {};
                                },
                                error: (err) => {
                                    this.isLoading = false;
                                    this._toast.error(err.message);
                                },
                            });
                    });
            }
        });
    }

    // ký số hàng loạt
    btnKySoHangLoat(documentIds: string[], _arrData: any) {

        this.isLoading = true;

        // reset các giá trị
        this.indexOfDocument = 0;
        this.isContinueGetSupportDocument = true;

        forkJoin(
            [
                this.getSupportDocumentByDocumentIds(documentIds),
                this._quanLyHoSoService.getVCGAInfo(),
                this._quanLyHoSoService.getSignatureInformationByUser(),
            ],
            (resBase64, resMst: any, resUserSignature: any) => {
                return {
                    documentPdfBase64Data: resBase64.data,
                    resMst: resMst,
                    resUserSignature: resUserSignature.data,
                };
            }
        ).subscribe((res) => {

            // biến lưu thông tin kết quả ký số để chuẩn bị call API xử lý: dữ liệu sẽ có dạng như sau:
            // {
            //     // documentId
            //     '${documentId}': {
            //             result: true | false,
            //             data: [{
            //                 id: "id của supportDocument",
            //                 base64Content: "dữ liệu đã ký"
            //             }, data2, ...]
            //         }
            //     }
            // }
            let resultSign = {}; 
            let countSupportDocumentSigned = 0;
            let countSupportdocument = 0;
            let documentProcessing = {};        // danh sách hồ sơ đã xử lý


            let mst: any = res.resMst;
            // let base64Map = res.resBase64;
            let userSignature = res.resUserSignature;
            let dataSerial = JSON.parse(res.resMst);
            let documentPdfBase64Data = res.documentPdfBase64Data;

            // nếu ko có thông tin mst => thông báo lỗi
            if (!mst) {
                this.isLoading = false;
                // thông báo ko có thông tin chữ ký trong User
                return this._toast.error(this._translocoService.translate("loiThongTinChuKySo"));
            }

            if (!userSignature) {
                this.isLoading = false;
                // thông báo ko có cấu hình thông tin ký số của User
                this._toast.error(
                    this._translocoService.translate('loiThongTinKySoNguoiDung')
                );
                this.changeDetectorRef.markForCheck();
                return;
            }

            if (!dataSerial?.CertInfo?.SerialNumber) {
                this.isLoading = false;
                return this._toast.error(this._translocoService.translate("loiThongTinChuKySo"));
            }

            // emit các giá trị của lần lấy hồ sơ đầu tiên
            documentPdfBase64Data.forEach((element: any) => {
                this._documentSignSubject.next(element);
            });

            this._documentSignSubject.pipe(takeUntil(this._unsubscribeAll)).subscribe(
                {
                    next: (res: any) => {
                        let documentId = res?.documentId;
                        countSupportdocument += res.supportDocumentPdfList.length;
                        res.supportDocumentPdfList.forEach(ele => {
                            this._supportDocumentSignSubject.next({ 
                                documentId,
                                supportDocumentPdf: ele
                            });
                        });
                    },
                    error: (err) => {
                    },
                    complete: () => {
                    }
                }
            );

            // tiếp tục lấy thông tin của các hồ sơ còn lại
            while(this.isContinueGetSupportDocument){
                this.getSupportDocumentByDocumentIds(documentIds).pipe(takeUntil(this._unsubscribeAll)).subscribe({
                    next: (res) => {
                        res?.data?.forEach((element: any) => {
                            this._documentSignSubject.next(element);
                        });
                    },
                    error: (err) => {
                    },
                    complete: () => {
                    }
                });
            };

            this._supportDocumentSignSubject.pipe(concatMap(x => {
                documentProcessing[x.documentId] = true;
                return this.signOneSupportDocument(
                    x.supportDocumentPdf.id,
                    x.documentId,
                    dataSerial?.CertInfo?.SerialNumber,
                    userSignature,
                    x.supportDocumentPdf.base64Content
                )
            })).pipe(takeUntil(this._unsubscribeAll)).subscribe({
                next: (res) => {

                    let documentSignResult = resultSign[res.documentId] ?? {
                        result: true,
                        data: []
                    };
                    let item: any = {
                        id: res.id
                    }
                    if (res?.signedResponse?.FileDataSigned) {
                        documentSignResult.result = documentSignResult.result && true;
                        item.base64Content = res.signedResponse.FileDataSigned;
                    } else {
                        // nếu ký lỗi -> đánh dấu hồ sơ xử lý bị lỗi
                        documentSignResult.result = false;
                    }
                    documentSignResult.data.push(item);

                    resultSign[res.documentId] = documentSignResult;

                    countSupportDocumentSigned++;

                    if(!this.isContinueGetSupportDocument && countSupportDocumentSigned == countSupportdocument
                        && documentIds.length == Object.keys(documentProcessing).length
                    ){
                        this._supportDocumentSignSubject.complete();
                    }
                },
                error: (err) => {
                    countSupportDocumentSigned++;
                    if(!this.isContinueGetSupportDocument && countSupportDocumentSigned == countSupportdocument
                        && documentIds.length == Object.keys(documentProcessing).length
                    ){
                        this._supportDocumentSignSubject.complete();
                    }
                },
                complete: () => {
                    let finalResult = {};

                    let updateData = [];

                    const MAP_ID_Document = {};
                    _arrData.forEach(document => {
                        MAP_ID_Document[document.documentId] = document;
                    });

                    for(let documentId in resultSign){
                        const matchingData = MAP_ID_Document[documentId];
                        if(resultSign[documentId].result){
                            // TH ký thành công thì call lên API để thực hiện xử lý hồ sơ
                            updateData.push({
                                documentId,
                                action: this.action,
                                nextUserId: matchingData
                                            ? matchingData.nextUserId
                                            : null,
                                supportDocumentSignedDataList: resultSign[documentId].data
                            });
                        }else{
                            // TH ký lỗi thì thêm vào list hiển thị ở giao diện luôn
                            finalResult[matchingData.nswCode] = false;
                        }
                    }

                    let listObeserver = [];
                    let temp = [];
                    // tách array để xử lý song song
                    let i = 0;
                    let n = updateData.length - 1;
                    while(i <= n){
                        if(i + this.Max_Concurent_Get_SupportDocument <= n){
                            listObeserver.push(
                                this._quanLyHoSoService.processExecute(
                                    updateData.slice(i, i+this.Max_Concurent_Get_SupportDocument)
                                )
                            );
                            temp.push(updateData.slice(i, i+this.Max_Concurent_Get_SupportDocument));
                            i += this.Max_Concurent_Get_SupportDocument;
                        }else{
                            listObeserver.push(
                                this._quanLyHoSoService.processExecute(
                                    updateData.slice(i)
                                )
                            );
                            temp.push(updateData.slice(i));
                            break;
                        }
                    }

                    forkJoin(listObeserver, (...res) => {
                        return [...res]
                    }).pipe(takeUntil(this._unsubscribeAll))
                    .subscribe({
                        next: (res:any) => {
                            console.log("res: ", res);
                            this.isLoading = false;
                            res.forEach(element => {
                               if(element.status) {
                                    finalResult = { ...finalResult, ...element.data};
                               }
                            });
                            console.log("finalResult: ", finalResult);
                            this._dialog.open(
                                PopupKetQuaXuLyComponent,
                                {
                                    width: '40vw',
                                    data: finalResult,
                                }
                            );
                            this.btnSearch();
                            this.checkAll = false;
                            this.selectedHoso = {};
                        },
                        error: (err) => {
                            this.isLoading = false;
                        },
                        complete: () => {
                            this.isLoading = false;
                        }
                    });
                    
                }
            });
        },
        (error) => {
            this.isLoading = false;
            return this._toast.error(this._translocoService.translate("loiTrongQuaTrinhKySo"));
        },
        () => {
            this.isLoading = false;
        });
    }

    getSupportDocumentByDocumentIds(documentIds: string[]) : Observable<any> {
        let documentIdsGetPdf = [];
        let n = documentIds.length;
        for(let i=0; i<this.Max_Concurent_Get_SupportDocument; i++){
            if(this.indexOfDocument<n){
                this.isContinueGetSupportDocument = true;
                documentIdsGetPdf.push(documentIds[this.indexOfDocument]);
                this.indexOfDocument++;
            }else{
                this.isContinueGetSupportDocument = false;
                break;
            }
        }

        // nếu sau vòng for đúng vừa đủ query hết dữ liệu -> đánh dấu ko cần tiếp tục query nữa
        if(this.indexOfDocument == n) {
            this.isContinueGetSupportDocument = false;
        }
        if(documentIdsGetPdf?.length){
            return this._quanLyHoSoService.getSupportDocumentPdfByDocumentIds(documentIdsGetPdf);
        }
        else
            return of([]);
    }

    signOneSupportDocument(id: string, documentId: string, serialNumber: string, signatureInfo: any, base64Data: string) : Observable<any> {
        var dataSign = {
            fileData: base64Data,
            certSerial: serialNumber,
            signDate: null,
            fieldName: '',
            typeSign: '4',
            page: `${1}`,
            px: 0,
            py: 0,
            pw: signatureInfo.imageWidth,
            ph: signatureInfo.imageHeight,
            imageData: signatureInfo.imageSignBase64,
        }; // set vị trí thông tin file chữ ký

        return this._httpClient
            .post(
                `http://localhost:6704/api/mobi/signpdf`,
                dataSign
            ).pipe(map(x => {
                return {
                    id,
                    documentId,
                    signedResponse: x
                }
            }));
    }

    processExecute(_arrData: any) {
        this._quanLyHoSoService.processExecute(_arrData).subscribe({
            next: (response) => {
                this.isLoading = false;
                this._dialog.open(PopupKetQuaXuLyComponent, {
                    width: '40vw',
                    data: response.data,
                });
                this.btnSearch();
                this.loadDanhSachLyDoGoiy();
                this.checkAll = false;
                this.selection.clear();
                this.selectedHoso = {};
            },
            error: (err) => {
                this.isLoading = false;
                this._toast.error(err.message);
            },
        });
    }

    closePopup(result: any = false) {
        if (this.isLoading) return;
        this.isLoading = true;
        this.dialogRef.close(result);
    }

    // selectRow(event: MatCheckboxChange, element) {
    //     if (event.checked) {
    //         this.selection.select(element);
    //         if (this.reasonAllCtrl.value) {
    //             element.reason = this.reasonAllCtrl.value;
    //         }
    //     } else {
    //         this.selection.deselect(element);
    //         element.reason = '';
    //     }
    // }

    isNearDeadline(document: IDocumentModel): boolean {
        const currentTime = new Date();
        const difference = differenceInCalendarDays(
            new Date(document?.processDeadlineTime),
            currentTime
        );
        return difference <= 2 && difference >= 0;
    }

    isOverdue(document: IDocumentModel): boolean {
        const currentTime = new Date();
        if (!document?.processDeadlineTime) {
            return false;
        }

        return new Date(document.processDeadlineTime) < currentTime;
    }

    // getLicenseByDocument(documentId: string): Observable<ILicenseModel> {
    //     return this._quanLyHoSoService
    //         .getLicenseByDocument(documentId, true)
    //         .pipe(
    //             map((result) => {
    //                 if (result.data) {
    //                     this.licenseDefault = result.data;
    //                     this.license = this.licenseDefault;
    //                     this.urlLicense = this._api.getFilePdfByLicense(
    //                         this.license.id,
    //                         false
    //                     );
    //                     this.soKyHieuCtrl.setValue(this.license.licenseNumber);
    //                     this.ngayHetHanCtrl.setValue(this.license.expiryDate);
    //                     this.borderGates = this.license.borderGateLists
    //                         ? this.license.borderGateLists
    //                         : this.data.bordergates;
    //                     return this.license;
    //                 } else if (this.isView) {
    //                     this._toast.error(
    //                         this._translocoService.translate('licenseNotFound')
    //                     );
    //                     return null;
    //                 }
    //             })
    //         );
    // }

    isAllSelected(): boolean {
        if (Object.keys(this.selectedHoso).length === 0) {
            return false;
        }

        const numSelected = Object.keys(this.selectedHoso).length;
        let numRows;
        if(this.allSl > 0){
            numRows = this.allSl;
        }else{
            numRows = this.length;
        }

        return numSelected === numRows;
    }

    masterToggle() {

        if (this.isLoading) return;
        this.isLoading = true;

        this.searchObj = {
            purpose: this.searchCtrl.value?.trim(),
            code: this.searchCtrl.value?.trim(),
            // hinhThuc: this.isXuatNhapKhau,
        };

        this._quanLyHoSoService
            .searchAllListDocumentByAction(
                this.searchObj,
                this.data.action,
                this.data.loaiQuyTrinh
            )
            .subscribe({
                next: (response) => {
                    this.allHoSos = response.data;

                    this.allSl = this.allHoSos.length;

                    if (this.isAllSelected()) {
                        this.selection.clear();
                        this.selectedHoso = {};
                        this.checkAll = false;
                    } else {
                        this.allHoSos.forEach((row) => {
                            this.selection.select(row);
                            this.selectedHoso[row.id] = row;
                        });
                        this.checkAll = true;
                    }

                    this.allHoSos.forEach((row) => {
                        if (!this.selection.isSelected(row)) {
                            delete this.selectedHoso[row.id];
                        }
                    });
                    this.isLoading = false;
                },
                error: (err) => {
                    console.error('Đã có lỗi xảy ra:', err);
                    this.isLoading = false;
                },
            });
    }

    isElementSelected(element: any): boolean {
        return !!this.selectedHoso[element.id];
    }

    selectRow(event: any, element: any) {
        if (event.checked) {
            this.selection.select(element);
            this.selectedHoso[element.id] = element;

            if (this.reasonAllCtrl.value) {
                element.reason = this.reasonAllCtrl.value;
            }

            if (!this.allHoSos.some((hoSo) => hoSo.id === element.id)) {
                this.allHoSos.push(element);
            }
        } else {
            this.selection.deselect(element);
            delete this.selectedHoso[element.id];

            element.reason = '';

            this.allHoSos = this.allHoSos.filter(
                (hoSo) => hoSo.id !== element.id
            );
        }
        this.checkAll = this.isAllSelected();
        this.changeDetectorRef.markForCheck();
    }

    btnChangeDocumentType(isXuatKhau: boolean = true) {
        if (isXuatKhau) {
            this.isXuatNhapKhau = this.hinhThucHoSo.NHAPKHAU;
        } else {
            this.isXuatNhapKhau = this.hinhThucHoSo.XUATKHAU;
        }

        this.searchObj = {
            purpose: this.searchCtrl.value?.trim(),
            code: this.searchCtrl.value?.trim(),
            // hinhThuc: this.isXuatNhapKhau,
        };
        this._quanLyHoSoService
            .searchAllDocumentByAction(
                this.searchObj,
                this.data.action,
                this.data.loaiQuyTrinh,
                { pageIndex: 0, pageSize: 10, length: 10 }
            )
            .subscribe();
    }

    // selectRow(event, element) {
    //     this.selection.toggle(element.id);
    //     if (event.checked) {
    //         if (this.reasonAllCtrl.value) {
    //             element.reason = this.reasonAllCtrl.value;
    //         }
    //         this.selectedHoso[element.id] = element;
    //     } else {
    //         element.reason = '';
    //         delete this.selectedHoso[element.id];
    //     }
    // }

    getSoCongVan(_arrId) {}
    setSoCongVan(idDocument): string {
        return this.soCongVanDocument[idDocument];
    }

    getUserInfo() {
        this._userService.user$
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((user: User) => {
                this.user = user;

                this.user.status = 'online';
                // Mark for check
                this.changeDetectorRef.markForCheck();
            });
    }

    loadDanhSachLyDoGoiy() {
        const userId = this.user?.id;
        if (!userId) {
            return;
        }

        const storedReasons = localStorage.getItem(`reasons-${userId}`);
        if (storedReasons) {
            this.listDanhSachLyDoGoiY = JSON.parse(storedReasons);
        }
    }

    onInputChangeTable(element: any) {
        const input = element.reason?.trim().toLowerCase();

        if (
            this.action === this.actionCode.TUCHOINSW ||
            this.action === this.actionCode.TRALAI
        ) {
            element.isShowDanhSachGoiy = true;
            if (input) {
                element.danhSachLyDoGoiY = this.listDanhSachLyDoGoiY.filter(
                    (lyDoGoiY) => lyDoGoiY.toLowerCase().includes(input)
                );
            } else {
                element.isShowDanhSachGoiy = false;
                element.danhSachLyDoGoiY = this.listDanhSachLyDoGoiY;
            }
        } else {
            element.isShowDanhSachGoiy = false;
            element.danhSachLyDoGoiY = [];
        }
    }

    onSelectLyDoGoiYTable(element: any, lyDoGoiy: string) {
        element.reason = lyDoGoiy;
        element.danhSachLyDoGoiY = [];
        element.isShowDanhSachGoiy = false;
    }

    onInputChange() {
        const input = this.reasonAllCtrl?.value;

        if (
            this.action === this.actionCode.TUCHOINSW ||
            this.action === this.actionCode.TRALAI
        ) {
            this.isShowDanhSachGoiy = true;
            if (input) {
                this.danhSachLyDoGoiY = this.listDanhSachLyDoGoiY.filter(
                    (lyDoGoiY) =>
                        lyDoGoiY.toLowerCase().includes(input.toLowerCase())
                );
            } else {
                this.isShowDanhSachGoiy = false;
                this.danhSachLyDoGoiY = this.listDanhSachLyDoGoiY;
            }
        } else {
            this.isShowDanhSachGoiy = false;
            this.danhSachLyDoGoiY = [];
        }
    }

    onSelectLyDoGoiY(lyDoGoiy: string) {
        this.reasonAllCtrl.setValue(lyDoGoiy);
        this.danhSachLyDoGoiY = [];
        this.isShowDanhSachGoiy = false;
    }

    @HostListener('document:click', ['$event'])
    capNhatSuKienAnDanhSachGoiY(event: Event) {
        const target = event.target as HTMLElement;
        const isInsideComponent = target.closest('textarea');

        if (!isInsideComponent) {
            this.isShowDanhSachGoiy = false;
        }
    }

    saveReasonToLocalStorage(reason: string) {
        const userId = this.user?.id;
        if (!userId) {
            return;
        }

        let reasons =
            JSON.parse(localStorage.getItem(`reasons-${userId}`)) || [];

        if (reasons.includes(reason)) {
            return;
        }

        if (reasons.length >= 10) {
            reasons.pop();
        }

        reasons.unshift(reason);

        localStorage.setItem(`reasons-${userId}`, JSON.stringify(reasons));
    }
}
