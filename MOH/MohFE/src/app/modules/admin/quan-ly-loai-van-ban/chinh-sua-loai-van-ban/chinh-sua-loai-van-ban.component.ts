import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    ElementRef,
    Inject,
    ViewChild,
} from '@angular/core';
import {
    FormBuilder,
    FormControl,
    UntypedFormGroup,
    Validators,
} from '@angular/forms';
import { MatSelectModule } from '@angular/material/select';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDocumentTypeModel } from 'app/models/DocumentType.Model';
import { IProcessesModel, LoaiQuyTrinh } from 'app/models/Processes.Model';
import { QuanLyLoaiVanBanService } from '../quan-ly-loai-van-ban.service';
import { takeUntil } from 'rxjs';
import { result } from 'lodash';
import { DanhSachLoaiVanBanComponent } from '../danh-sach-loai-van-ban/danh-sach-loai-van-ban.component';
import { MatDrawerToggleResult } from '@angular/material/sidenav';
import { RouterLink } from '@angular/router';
import { ChonQuyTrinhComponent } from 'app/common/chon-quy-trinh/chon-quy-trinh.component';
import { MatDialog, MatDialogRef } from '@angular/material/dialog';
import {
    MatTab,
    MatTabChangeEvent,
    MatTabsModule,
} from '@angular/material/tabs';
import { MatTableModule } from '@angular/material/table';
import { HttpClient } from '@angular/common/http';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatRadioModule } from '@angular/material/radio';
import { PopupTaoThanhToanComponent } from '../popup-tao-thanh-toan/popup-tao-thanh-toan.component';
@Component({
    selector: 'app-chinh-sua-loai-van-ban',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatSelectModule,
        RouterLink,
        MatTabsModule,
        MatTableModule,
        MatPaginatorModule,
        MatRadioModule,
    ],
    templateUrl: './chinh-sua-loai-van-ban.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ChinhSuaLoaiVanBanComponent extends BaseComponent {
    @ViewChild('tab1', { static: true }) tab1: MatTab;
    documentType: IDocumentTypeModel | undefined;
    documentTypeForm: UntypedFormGroup;
    displayedColumns: string[] = ['stt', 'code', 'name', 'select'];
    displayedColumnsConfigPatment: string[] = ['stt', 'ten', 'soTien', 'select'];
    editMode: boolean = false;
    isCreating: boolean = false; //xác định chế độ tạo mới
    editLicenseProcess: IProcessesModel[] = [];
    filterQuyTrinhs: IProcessesModel[] = [];
    loaiQuyTrinh = LoaiQuyTrinh;
    length: number = 0;
    quyTrinhCtrl = new FormControl('');
    quyTrinhs: IProcessesModel[] = [];
    selectedQuyTrinh: IProcessesModel;
    selectedQuyTrinhThuHoi: IProcessesModel;
    selectedQuyTrinhDieuChinh: IProcessesModel;
    searchQuyTrinhObj: IProcessesModel = {};
    retrieveLicenseProcess: IProcessesModel[] = [];
    invalidFileType = false;
    amountRePayables: any[] = [];
    selectedPayment: any = null;
    constructor(
        private _quanLyLoaiVanBanService: QuanLyLoaiVanBanService,
        private _formBuilder: FormBuilder,
        private _danhSachLoaiVanBanComponent: DanhSachLoaiVanBanComponent,
        private _dialog: MatDialog,
        private el: ElementRef,
        private _http: HttpClient
    ) {
        super();
        this.editMode =
            this._route.snapshot.queryParamMap.get('editMode') == 'true'
                ? true
                : false;
        this.isCreating = !this.editMode && this._danhSachLoaiVanBanComponent.isCreating;
        this.documentType = {
            name: '',
            code: '',
            bankInfo: null,
            documentProcessingTime: null,
            isDeleted: false,
            isActivated: true,
        };
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this._danhSachLoaiVanBanComponent._detailDrawer.open();
        this.documentTypeForm = this._formBuilder.group({
            name: ['', [Validators.required]],
            code: ['', [Validators.required]],
            documentProcessingTime: [
                null,
                [Validators.pattern(/^(([0-9]*)|([0-9]*[\\.][0-9]{1,2}))$/)],
            ],
            amountRePayables: [],
            bankAccountName: '',
            bankAccountNumber: '',
            bankName: '',
            currencyCode: '',
            currencyName: '',
            fileBase64Content: '',
            fileName: '',
            idInFileServer: '',
            paymentCode: '',
            paymentName: '',
            isDeleted: [false],
            isActivated: [true],
        });

        if (!this.isCreating) {
            this._quanLyLoaiVanBanService.documentType
                .pipe(takeUntil(this._unsubscribeAll))
                .subscribe((response: any) => {
                    if (response?.status && response.data) {
                        this.documentType = response.data;
                        this.documentTypeForm.patchValue({
                            name: this.documentType.name,
                            code: this.documentType.code,
                            isActivated: this.documentType.isActivated,
                            documentProcessingTime: this.documentType.documentProcessingTime,
                        });
                        if (this.documentType.bankInfo != null) {
                            this.documentTypeForm.patchValue({
                                ...this.documentTypeForm,
                                bankAccountName: this.documentType.bankInfo.bankAccountName,
                                bankAccountNumber: this.documentType.bankInfo.bankAccountNumber,
                                bankName: this.documentType.bankInfo.bankName,
                                currencyCode: this.documentType.bankInfo.currencyCode,
                                currencyName: this.documentType.bankInfo.currencyName,
                                fileBase64Content: this.documentType.bankInfo.fileBase64Content,
                                fileName: this.documentType.bankInfo.fileName,
                                idInFileServer: this.documentType.bankInfo.idInFileServer,
                                paymentCode: this.documentType.bankInfo.paymentCode,
                                paymentName: this.documentType.bankInfo.paymentName,
                                amountRePayables: this.documentType.bankInfo.amountRePayables,
                            });
                        }
                    }
                    this.btnSearchQuyTrinh({ index: 0, tab: this.tab1 });
                    this.amountRePayables = this.documentTypeForm.get('amountRePayables').value || [];
                    this.changeDetectorRef.markForCheck();

                    this.documentTypeForm.get('amountRePayables').valueChanges.subscribe(value => {
                        this.amountRePayables = value || [];
                        this.changeDetectorRef.markForCheck();
                    });
                    this.changeDetectorRef.markForCheck();
                });
        } else {
            this.documentTypeForm.reset({
                name: '',
                code: '',
                documentProcessingTime: null,
                isDeleted: false,
                isActivated: true,
            });
            this.btnSearchQuyTrinh({ index: 0, tab: this.tab1 });
            this.changeDetectorRef.markForCheck();
        }

        this._quanLyLoaiVanBanService.editMode
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((editMode) => {
                this.editMode = editMode;
                this.changeDetectorRef.markForCheck();
            });
    }
    btnSearchQuyTrinh(tabEvent: MatTabChangeEvent) {
        this.quyTrinhCtrl.reset();
        this.searchQuyTrinhObj.code = '';
        this.searchQuyTrinhObj.name = '';
        if (tabEvent.index == 3) {
            this.searchQuyTrinhObj.loaiQuyTrinh = this.loaiQuyTrinh.THUHOI;
            this.selectedQuyTrinhThuHoi =
                this.documentType?.retrieveLicenseProcess;
        } else if (tabEvent.index == 2) {
            this.searchQuyTrinhObj.loaiQuyTrinh = this.loaiQuyTrinh.DIEUCHINH;
            this.selectedQuyTrinhDieuChinh =
                this.documentType?.editLicenseProcess;
        }
        else if (tabEvent.index == 1) {
            this.searchQuyTrinhObj.loaiQuyTrinh = this.loaiQuyTrinh.XULY;
            this.selectedQuyTrinh = this.documentType?.process;
        }

        if (tabEvent.index != 0) {
            this.searchQuyTrinh({ pageIndex: 0, pageSize: 10, length: 10 });
        }
    }
    btnSearch() {
        this.searchQuyTrinhObj.code = this.quyTrinhCtrl.value?.trim();
        this.searchQuyTrinhObj.name = this.quyTrinhCtrl.value?.trim();
        this.searchQuyTrinh({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    searchQuyTrinh(event: PageEvent) {
        this._http
            .post(
                this._api.admin_SearchAllProcesses(event),
                this.searchQuyTrinhObj
            )
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.length = response.totalRecord;
                    let i = 1;
                    this.quyTrinhs = response.data.filter((ele) => {
                        ele.stt = i;
                        i++;
                        return ele;
                    });
                    this.filterQuyTrinhs = Object.assign([], this.quyTrinhs);
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    selectQuyTrinhXuLy(element: IProcessesModel) {
        this.documentType.process = element;
        this.selectedQuyTrinh = element;
    }
    selectQuyTrinhDieuChinh(element: IProcessesModel) {
        this.documentType.editLicenseProcess = element;
        this.selectedQuyTrinhDieuChinh = element;
    }
    selectQuyTrinhThuHoi(element: IProcessesModel) {
        this.documentType.retrieveLicenseProcess = element;
        this.selectedQuyTrinhThuHoi = element;
    }

    btnSave() {
        if (this.documentTypeForm.invalid) {
            for (const key of Object.keys(this.documentTypeForm.controls)) {
                if (this.documentTypeForm.controls[key].invalid) {
                    const invalidEle = this.el.nativeElement.querySelector(
                        `[formControlName='${key}']`
                    );
                    invalidEle.focus();
                    return;
                }
            }
        }
        this.documentType.name = this.documentTypeForm
            .get('name')
            ?.value.trim();
        if (this.documentType.name == '') {
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }
        this.documentType.code = this.documentTypeForm
            .get('code')
            ?.value.trim();
        if (this.documentType.code == '') {
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }
        this.documentType.documentProcessingTime = this.documentTypeForm.get(
            'documentProcessingTime'
        ).value;
        this.documentType.isDeleted = false;
        this.documentType.bankInfo = {
            ...this.documentType.bankInfo,
            bankAccountName: this.documentTypeForm.get('bankAccountName')?.value,
            bankAccountNumber: this.documentTypeForm.get('bankAccountNumber')?.value,
            bankName: this.documentTypeForm.get('bankName')?.value,
            fileBase64Content: this.documentTypeForm.get('fileBase64Content')?.value,
            fileName: this.documentTypeForm.get('fileName')?.value,
            currencyCode: this.documentTypeForm.get('currencyCode')?.value,
            currencyName: this.documentTypeForm.get('currencyName')?.value,
            paymentCode: this.documentTypeForm.get('paymentCode')?.value,
            paymentName: this.documentTypeForm.get('paymentName')?.value,
            amountRePayables: this.documentTypeForm.get('amountRePayables')?.value
        };

        const saveObservable = this.isCreating
            ? this._quanLyLoaiVanBanService.createDocumentType(this.documentType)
            : this._quanLyLoaiVanBanService.updateDocumentType(this.documentType);

        saveObservable.subscribe({
            next: (result: any) => {
                if (result) {
                    this._toast.success(this._translocoService.translate(result.message));
                    this._quanLyLoaiVanBanService.getAllDocumentType().subscribe({
                        next: () => {
                            this._quanLyLoaiVanBanService.editMode.next(false);
                            this._quanLyLoaiVanBanService.documentType.next(null);
                            this.closeDrawer();
                            this._router.navigate(['../'], { relativeTo: this._route });
                            this.changeDetectorRef.markForCheck();
                        },
                        error: (err) => {
                            this._toast.error(this._translocoService.translate('error'));
                            this.changeDetectorRef.markForCheck();
                        }
                    });
                } else {
                    this._toast.error(this._translocoService.translate('error'));
                    this.changeDetectorRef.markForCheck();
                }
            },
            error: (err) => {
                this._toast.error(this._translocoService.translate('error'));
                this.changeDetectorRef.markForCheck();
            }
        });

        // this._quanLyLoaiVanBanService
        //     .updateDocumentType(this.documentType)
        //     .subscribe((result: any) => {
        //         if (result) {
        //             this._toast.success(
        //                 this._translocoService.translate(result.message)
        //             );
        //             this._quanLyLoaiVanBanService
        //                 .getAllDocumentType()
        //                 .subscribe();
        //         }
        //     });
    }

    toggleEditMode(): void {
        this.editMode = !this.editMode;
        this._router.navigate(['./'], {
            queryParams: {
                editMode: this.editMode,
            },
            relativeTo: this._route,
        });
        // Mark for check
        this.changeDetectorRef.markForCheck();
    }
    // closeDrawer(): Promise<MatDrawerToggleResult> {
    //     this._danhSachLoaiVanBanComponent.isCreating = false;
    //     return this._danhSachLoaiVanBanComponent._detailDrawer.close();
    // }

    closeDrawer(): Promise<MatDrawerToggleResult> {
        this._danhSachLoaiVanBanComponent.isCreating = false;
        this._quanLyLoaiVanBanService.editMode.next(false);
        this._quanLyLoaiVanBanService.documentType.next(null);
        this._router.navigate(['../'], { relativeTo: this._route });
        this.changeDetectorRef.markForCheck();
        return this._danhSachLoaiVanBanComponent._detailDrawer.close();
    }

    onFileSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        if (!input.files || input.files.length === 0) {
            this.invalidFileType = false;
            this.documentTypeForm.patchValue({
                fileBase64Content: '',
                fileName: ''
            });
            this.changeDetectorRef.markForCheck();
            return;
        }

        const file = input.files[0];
        const allowedTypes = ['image/png', 'image/jpeg', 'image/jpg', 'image/gif'];

        if (!allowedTypes.includes(file.type)) {
            this.invalidFileType = true;
            this._toast.error("Chỉ cho phép định dạng ảnh (jpg, png, jpeg, gif)");
            this.documentTypeForm.patchValue({
                fileBase64Content: '',
                fileName: ''
            });
            this.changeDetectorRef.markForCheck();
            return;
        }

        this.invalidFileType = false;

        const reader = new FileReader();
        reader.onload = () => {
            const base64String = reader.result as string;
            const base64Content = base64String.split(',')[1];
            this.documentTypeForm.patchValue({
                fileBase64Content: base64Content,
                fileName: file.name
            });
            this.changeDetectorRef.markForCheck();
        };
        reader.readAsDataURL(file);
    }
    btnTaoThanhToan() {
        const dialogRef = this._dialog.open(PopupTaoThanhToanComponent, {
            width: '40vw',
            panelClass: 'overflow-auto',
            disableClose: true,
            data: { title: 'Tạo thanh toán mới' }
        });
        dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                const newPayment = {
                    ...result,
                    stt: this.amountRePayables.length + 1
                };
                this.amountRePayables = [...this.amountRePayables, newPayment];
                this.documentTypeForm.patchValue({
                    amountRePayables: this.amountRePayables
                });
                this.changeDetectorRef.markForCheck();
            }
        });
    }
    editPayment(payment: any): void {
        this.selectedPayment = payment;
        const dialogRef = this._dialog.open(PopupTaoThanhToanComponent, {
            width: '40vw',
            panelClass: 'overflow-auto',
            disableClose: true,
            data: {
                title: 'Chỉnh sửa thanh toán',
                paymentData: payment
            }
        });

        dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                const index = this.amountRePayables.findIndex(item => item.stt === payment.stt);
                if (index !== -1) {
                    this.amountRePayables[index] = {
                        ...result,
                        stt: payment.stt
                    };

                    this.documentTypeForm.patchValue({
                        amountRePayables: [...this.amountRePayables]
                    });
                    this.changeDetectorRef.markForCheck();
                }
            }
            this.selectedPayment = null;
        });
    }

    deletePayment(payment: any): void {
        const index = this.amountRePayables.findIndex(item => item.stt === payment.stt);
        if (index !== -1) {
            this.amountRePayables.splice(index, 1);
            this.amountRePayables.forEach((item, i) => {
                item.stt = i + 1;
            });
            this.documentTypeForm.patchValue({
                amountRePayables: [...this.amountRePayables]
            });
            this.changeDetectorRef.markForCheck();
            this._toast.success('Xóa thanh toán thành công');
        }
    }


}
