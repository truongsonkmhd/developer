import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import {
    ChangeDetectionStrategy,
    ChangeDetectorRef,
    Component,
    HostListener,
    Inject,
    Type,
} from '@angular/core';
import {
    AbstractControl,
    FormBuilder,
    UntypedFormGroup,
    ValidationErrors,
    Validators,
} from '@angular/forms';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { UserService } from 'app/core/user/user.service';
import { User } from 'app/core/user/user.types';
import { ISupportDocument } from 'app/models/SupportDocument';
import { IUserModel } from 'app/models/User.Model';
import { QuanLyHoSoService } from 'app/modules/quan-ly-ho-so/quan-ly-ho-so.service';
import { takeUntil } from 'rxjs';

interface DocumentConfig {
    code: string;
    name: string;
    component: Type<any>;
}

@Component({
    selector: 'app-popup-tra-ket-qua',
    styleUrls: ['./popup-tra-ket-qua.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatProgressSpinnerModule,
        MatTooltipModule,
        MatTableModule,
        MatCheckboxModule
    ],
    templateUrl: './popup-tra-ket-qua.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopupTraKetQuaComponent extends BaseComponent {
    isLoading: boolean = false;
    isConverting: boolean = false;
    fileBase64: any;
    fileName: string = '';
    title: string = '';
    xuLyForm: UntypedFormGroup;

    user: User;
    danhSachLyDoGoiY: string[] = [];
    listDanhSachLyDoGoiY: string[] = [];
    isShowDanhSachGoiy: boolean = false;
    displayedColumns: string[] = ['select', 'templateName', 'fileName', 'createdName'];
    supportDocumentData: any[] = [];
    suportDocumentSelected: ISupportDocument[] = [];
    suportDocumentList: ISupportDocument[] = [];
    documentId: string
    constructor(
        private _quanLyHosoService: QuanLyHoSoService,
        private dialogRef: MatDialogRef<PopupTraKetQuaComponent>,
        private _formBuilder: FormBuilder,
        private _userService: UserService,
        private _changeDetectorRef: ChangeDetectorRef,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.title = this.data?.title;
        this.documentId = this.data?.obj.documentId

    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.xuLyForm = this._formBuilder.group({
            reason: ['', [Validators.required, this.noWhitespaceValidator]],
        });

        if (this.data?.action === 'REFUSE_REQUEST_EDIT') {
            this.xuLyForm.get('reason')?.setValue('Đề nghị Doanh nghiệp khai lại bộ hồ sơ mới');
        }

        // if (this.data?.action !== 'REQUEST_EDIT_NSW_DOC') {
        // this.xuLyForm.get('reason').setValidators(Validators.required);
        // this.xuLyForm.get('reason').updateValueAndValidity();
        // }

        this.getUserInfo();
        this.loadDanhSachLyDoGoiy();
        this.getAllSupportDocuments(this.documentId)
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


    btnXuLy() {
        if (this.isLoading || this.isConverting) return;
        if (!this.suportDocumentSelected || this.suportDocumentSelected.length === 0) {
            this._toast.error(
                this._translocoService.translate('vuiLongChonTaiLieuDinhKem')
            );
            return;
        }
        if (this.xuLyForm.invalid) {
            this._toast.error(
                this._translocoService.translate('vuiLongNhapLyDo')
            );
            return;
        }
        this.isLoading = true;
        let _obj = this.data.obj;
        _obj.reason = this.xuLyForm.get('reason').value;
        _obj.supportDocumentIds = this.suportDocumentSelected.map(item => item.id)
        this.saveReasonToLocalStorage(this.xuLyForm.get('reason').value);
        this.isLoading = false;
        if (this.fileBase64) {
            _obj.documentAttachmentHistoryDTO = {
                fileName: this.fileName,
                fileBase64Content: this.fileBase64
                    ? this.fileBase64.split(',')[1]
                    : null,
            };
        }
        this._quanLyHosoService.processDocument(_obj).subscribe({
            next: (result) => {
                this.isLoading = false;
                if (result.data) {
                    this._toast.success(result.message);
                } else {
                    this._toast.error(result.messge);
                }
                this.closePopup(result);
            },
            error: (err) => {
                this.isLoading = false;
                this._toast.error(err.error.detail);
                this.changeDetectorRef.markForCheck();
            },
        });
    }

    eventUpload(event) {
        this.isConverting = true;
        this.fileName = event.target.files[0].name ?? '';
        const reader = new FileReader();
        reader.readAsDataURL(event.target.files[0]);
        reader.onload = () => {
            this.fileBase64 = reader.result;
            this.isConverting = false;
            this.changeDetectorRef.markForCheck();
        };
    }
    clearFile(): void {
        this.fileName = null;
        const inputFile = document.querySelector(
            'input[type="file"]'
        ) as HTMLInputElement;
        if (inputFile) {
            inputFile.value = '';
        }
    }
    closePopup(result: any = false) {
        if (this.isLoading) return;
        this.dialogRef.close(result);
    }

    isAllSelected(): boolean {
        if (!this.supportDocumentData.length) return false;
        return this.supportDocumentData.every((item) => item.selected);
    }
    isSomeSelected(): boolean {
        if (!this.supportDocumentData.length) return false;
        return (
            this.supportDocumentData.some((item) => item.selected) &&
            !this.isAllSelected()
        );
    }
    toggleAllRows(checked: boolean): void {
        this.supportDocumentData.forEach((item) => (item.selected = checked));
        this.updateSelectedDocuments();
        this._changeDetectorRef.markForCheck();
    }
    updateSelectedDocuments(): void {
        this.suportDocumentSelected = this.supportDocumentData.filter(
            (item) => item.selected
        );
    }
    onRowSelectionChange(element: ISupportDocument, checked: boolean): void {
        element.selected = checked;
        this.updateSelectedDocuments();
        this._changeDetectorRef.markForCheck();
    }
    getAllSupportDocuments(documentId: string) {
        this._quanLyHosoService.getAllSDocumentByDocumentId(documentId)
            .subscribe((res) => {
                if (res.status) {
                    this.supportDocumentData = res.data.map(ele => {
                        ele.selected = false;
                        return ele;
                    });
                    this.suportDocumentList = [...res.data];
                    this.updateSelectedDocuments();
                    this._changeDetectorRef.markForCheck();
                }
            })
    }

}
