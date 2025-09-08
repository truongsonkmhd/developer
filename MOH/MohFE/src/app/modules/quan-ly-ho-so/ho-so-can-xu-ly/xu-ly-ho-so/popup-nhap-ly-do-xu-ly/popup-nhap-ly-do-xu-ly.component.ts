import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import {
    ChangeDetectionStrategy,
    ChangeDetectorRef,
    Component,
    HostListener,
    Inject,
} from '@angular/core';
import {
    AbstractControl,
    FormBuilder,
    UntypedFormGroup,
    ValidationErrors,
    Validators,
} from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { UserService } from 'app/core/user/user.service';
import { User } from 'app/core/user/user.types';
import { IUserModel } from 'app/models/User.Model';
import { QuanLyHoSoService } from 'app/modules/quan-ly-ho-so/quan-ly-ho-so.service';
import { takeUntil } from 'rxjs';

@Component({
    selector: 'app-popup-nhap-ly-do-xu-ly',
    styleUrls: ['./popup-nhap-ly-do-xu-ly.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatProgressSpinnerModule,
        MatTooltipModule,
    ],
    templateUrl: './popup-nhap-ly-do-xu-ly.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopupNhapLyDoXuLyComponent extends BaseComponent {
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

    constructor(
        private _quanLyHosoService: QuanLyHoSoService,
        private dialogRef: MatDialogRef<PopupNhapLyDoXuLyComponent>,
        private _formBuilder: FormBuilder,
        private _userService: UserService,
        private _changeDetectorRef: ChangeDetectorRef,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.title = this.data?.title;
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
        if (this.xuLyForm.invalid) {
            this._toast.error(
                this._translocoService.translate('vuiLongNhapLyDo')
            );
            return;
        }
        this.isLoading = true;
        let _obj = this.data.obj;
        console.log(this.data);
        console.log('obj 2',_obj);
        _obj.reason = this.xuLyForm.get('reason').value;
        this.saveReasonToLocalStorage(this.xuLyForm.get('reason').value);
        this.isLoading = false;
        if (this.fileBase64) {
            console.log('hehehe,  ', this.fileBase64);
            _obj.documentAttachmentHistoryDTO = {
                fileName: this.fileName,
                fileBase64Content: this.fileBase64
                    ? this.fileBase64.split(',')[1]
                    : null,
            };
        }
        this._quanLyHosoService.processDocument(_obj).subscribe({
            next: (result) => {
                console.log("result resultresultresult",result);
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
}
