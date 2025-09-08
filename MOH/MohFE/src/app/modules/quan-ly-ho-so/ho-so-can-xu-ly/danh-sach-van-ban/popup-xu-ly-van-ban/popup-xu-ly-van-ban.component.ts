import { CommonModule, DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, HostListener, Inject, Type } from '@angular/core';
import { AbstractControl, FormBuilder, UntypedFormGroup, ValidationErrors, Validators } from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { UserService } from 'app/core/user/user.service';
import { User } from 'app/core/user/user.types';
import { QuanLyHoSoService } from 'app/modules/quan-ly-ho-so/quan-ly-ho-so.service';
import { takeUntil } from 'rxjs';

interface DocumentConfig {
    id?: string;
    code?: string;
    name?: string;
    fileName?: string
    component: Type<any>;
}

@Component({
    selector: 'app-popup-xu-ly-van-ban',
    templateUrl: './popup-xu-ly-van-ban.component.html',
    styleUrls: ['./popup-xu-ly-van-ban.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatAutocompleteModule,
        MatProgressSpinnerModule,
        MatTooltipModule,
    ],
    providers: [DatePipe],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopupXuLyVanBanComponent extends BaseComponent {
    isLoading: boolean = false;
    isConverting: boolean = false;
    fileBase64: any;
    fileName: string = '';
    pageIndex: number = 0;
    xuLyForm: UntypedFormGroup;
    phieuTrinhId: string;
    documentId: string;
    isEditMode: boolean = false;
    supportDocumentId: string;

    user: User;
    danhSachLyDoGoiY: string[] = [];
    listDanhSachLyDoGoiY: string[] = [];
    isShowDanhSachGoiy: boolean = false;

    supDocCustoms: DocumentConfig[] = [];
    selectedDocument: DocumentConfig;
    filteredSupDocCustoms: DocumentConfig[] = [];
    fileSizeError: boolean = false;
    maxSizeInMB = 4;
    documentTypeCode = null;
    templateSupportDocumentId = '';
    templateCode: '';
    templateName = '';

    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private dialogRef: MatDialogRef<PopupXuLyVanBanComponent>,
        private _formBuilder: FormBuilder,
        private _userService: UserService,
        private _changeDetectorRef: ChangeDetectorRef,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.phieuTrinhId = data.phieuTrinhId;
        this.documentId = data.documentId;
        this.isEditMode = !!data.supportDocumentId;
        this.supportDocumentId = data.supportDocumentId;
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.xuLyForm = this._formBuilder.group({
            selectedDocument: ['', Validators.required],
        });
        this.documentTypeCode = localStorage.getItem('coded');
        if (this.documentTypeCode) {
            this._quanLyHoSoService.getAllTemplateSupportDocByDocTypeCode(this.documentTypeCode, true).pipe(takeUntil(this._unsubscribeAll))
                .subscribe((result: any) => {
                    this.supDocCustoms = result?.data
                });
        }
        if (this.isEditMode) {
            this.loadSupportDocumentData();
        }
    }

    getUserInfo() {
        this._userService.user$
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((user: User) => {
                this.user = user;

                this.user.status = 'online';
                // Mark for check
                this._changeDetectorRef.markForCheck();
            });
    }


    onInputChange() {
        const input = this.xuLyForm.get('reason')?.value;
        this.isShowDanhSachGoiy = true;
        if (input) {
            this.danhSachLyDoGoiY = this.listDanhSachLyDoGoiY;
            this.danhSachLyDoGoiY = this.danhSachLyDoGoiY.filter((lyDoGoiY) =>
                lyDoGoiY.toLowerCase().includes(input.toLowerCase())
            );
        } else {
            this.danhSachLyDoGoiY = this.listDanhSachLyDoGoiY;
        }
    }

    onSelectLyDoGoiY(lyDoGoiy: string) {
        this.xuLyForm.get('reason')?.setValue(lyDoGoiy);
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

    noWhitespaceValidator(control: AbstractControl): ValidationErrors | null {
        const isWhitespace = (control.value || '').trim().length === 0;
        const isValid = !isWhitespace;
        return isValid ? null : { whitespace: true };
    }

    saveReasonToLocalStorage(reason: string) {
        const userId = this.user?.id;
        if (!userId) {
            return;
        }

        let reasons = JSON.parse(localStorage.getItem(`reasons-${userId}`)) || [];

        if (reasons.includes(reason)) {
            return;
        }

        if (reasons.length >= 10) {
            reasons.pop();
        }

        reasons.unshift(reason);

        localStorage.setItem(`reasons-${userId}`, JSON.stringify(reasons));
    }
    selectSDocument(sDocument: DocumentConfig) {
        this.selectedDocument = sDocument;
        this.xuLyForm.get('selectedDocument')?.setValue(sDocument.fileName);
        this.templateSupportDocumentId = sDocument.id
        this._changeDetectorRef.markForCheck();
    }
    mergeArray(arrFrom, arrTo) {
        arrTo.forEach((element) => {
            if (!arrFrom.some((ele) => ele.id == element.id)) {
                arrFrom.push(element);
            }
        });
        return arrFrom;
    }

    loadSupportDocumentData() {
        if (this.supportDocumentId) {
            this.isLoading = true;
            this._quanLyHoSoService.getSupportDocumentCustom(this.supportDocumentId)
                .pipe(takeUntil(this._unsubscribeAll))
                .subscribe({
                    next: (result: any) => {
                        const doc = result?.data;
                        if (doc) {
                            this.templateSupportDocumentId = doc.templateSupportDocumentId;
                            this.fileName = doc.fileName || '';
                            this.fileBase64 = doc.fileBase64Content || '';
                            this.xuLyForm.get('selectedDocument')?.setValue(doc.templateName || '');
                            this.templateCode = doc.templateCode;
                            this.templateName = doc.templateName;
                        }
                        this.isLoading = false;
                        this._changeDetectorRef.markForCheck();
                    },
                    error: (err) => {
                        this.isLoading = false;
                        this._toast.error('Không thể tải dữ liệu văn bản.');
                        this._changeDetectorRef.markForCheck();
                    }
                });
        }
    }
    btnTao() {
        if (this.isLoading || this.isConverting) return;

        if (!this.xuLyForm.get('selectedDocument')?.value || !this.selectedDocument) {
            this._toast.error(this._translocoService.translate('vuiLongChonLoaiVanBan'));
            return;
        }
        this.isLoading = true;
        let _obj: any = {};
        _obj.documentId = this.documentId;
        _obj.fileName = this.fileName
        _obj.templateSupportDocumentId = this.templateSupportDocumentId;
        if (this.fileBase64) {
            _obj.fileBase64Content = this.fileBase64.split(',')[1];
        }

        this._quanLyHoSoService.createSupportDocumentCustom(_obj).subscribe({
            next: (result) => {
                this.isLoading = false;
                 this._toast.success("Thêm mới thành công");
                this.closePopup(true);
            },
            error: (err) => {
                this.isLoading = false;
                this.closePopup(false);
                console.error('Error occurred:', err);

                if (err.error && err.error.detail) {
                    const errorDetail = err.error.detail;
                    this._toast.error(errorDetail);
                } else {
                    console.error('No detail available for this error.');
                }
            },
        });
    }
    btnCapNhat() {
        if (this.isLoading || this.isConverting) return;

        const validFormats = ['.doc', '.docx'];
        const fileExtension = this.fileName.toLowerCase().slice(-4);
        if (!validFormats.includes(fileExtension)) {
            this._toast.error('Tệp phải có định dạng Word (.doc hoặc .docx).');
            return;
        }

        this.isLoading = true;

        let _obj: any = {
            id: this.supportDocumentId,
            documentId: this.documentId,
            fileName: this.fileName,
            templateSupportDocumentId: this.templateSupportDocumentId,
            templateCode: this.templateCode,
            templateName: this.templateName
        };

        if (this.fileBase64) {
            _obj.fileBase64Content = this.fileBase64.split(',')[1];
        }

        this._quanLyHoSoService.updateSupportDocumentCustom(this.supportDocumentId, _obj).subscribe({
            next: (result) => {
                this.isLoading = false;
                this.closePopup(true);
                this._toast.success('Cập nhật văn bản thành công.');
            },
            error: (err) => {
                this.isLoading = false;
                this.closePopup(false);
                this._toast.error(err.error?.detail || 'Có lỗi xảy ra khi cập nhật văn bản.');
            },
        });
    }
    eventUpload(event) {
        this.isConverting = true;
        const file: File = event.target.files[0];
        if (file) {
            const fileSizeInMB = file.size / 1024 / 1024; // Kích thước tệp tính bằng MB
            if (fileSizeInMB > this.maxSizeInMB) {
                // Nếu kích thước tệp lớn hơn mức cho phép, hiển thị lỗi
                this.fileSizeError = true;
            } else {
                // Xử lý tệp nếu hợp lệ
                this.fileSizeError = false;
                this.fileName = file.name ?? '';
                const reader = new FileReader();
                reader.readAsDataURL(event.target.files[0]);
                reader.onload = () => {
                    this.fileBase64 = reader.result;
                    this.isConverting = false;
                    this.changeDetectorRef.markForCheck();
                };
            }
        }
    }
    closePopup(result: any = false) {
        if (this.isLoading) return;
        this.dialogRef.close(result);
    }

}
