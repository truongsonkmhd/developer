import { CommonModule, DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ChangeDetectorRef, Component, HostListener, Inject } from '@angular/core';
import { UntypedFormGroup, FormBuilder, FormControl, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { UserService } from 'app/core/user/user.service';
import { User } from 'app/core/user/user.types';
import { IDocumentModel } from 'app/models/Document.Model';
import { IDrugPrecursorModel } from 'app/models/DrugPrecursor.Model';
import { ILicenseModel } from 'app/models/Licenses.Model';
import { IUserModel } from 'app/models/User.Model';
import { IUserGroupModel } from 'app/models/UserGroup.Model';
import { QuanLyHoSoService } from 'app/modules/quan-ly-ho-so/quan-ly-ho-so.service';
import { forkJoin, of, takeUntil, tap, throwError } from 'rxjs';

@Component({
    selector: 'app-popup-xu-ly-phieu-trinh',
    templateUrl: './popup-xu-ly-phieu-trinh.component.html',
    styleUrls: ['./popup-xu-ly-phieu-trinh.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatAutocompleteModule,
        MatProgressSpinnerModule,
        MatTooltipModule,
    ],
    providers: [DatePipe],
})
export class PopupXuLyPhieuTrinhComponent extends BaseComponent {
    isLoading: boolean = false;
    isConverting: boolean = false;
    fileBase64: any;
    fileName: string = '';
    pageIndex: number = 0;
    xuLyForm: UntypedFormGroup;
    phieuTrinhId: string;
    documentId: string;

    user: User;
    danhSachLyDoGoiY: string[] = [];
    listDanhSachLyDoGoiY: string[] = [];
    isShowDanhSachGoiy: boolean = false;

    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private dialogRef: MatDialogRef<PopupXuLyPhieuTrinhComponent>,
        private _formBuilder: FormBuilder,
        private _userService: UserService,
        private _changeDetectorRef: ChangeDetectorRef,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.phieuTrinhId = data.phieuTrinhId;
        this.documentId = data.documentId;
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.xuLyForm = this._formBuilder.group({
            reason: ['', [Validators.required, this.noWhitespaceValidator]],
        });

        // if (this.data?.action !== 'REQUEST_EDIT_NSW_DOC') {
        //     this.xuLyForm.get('reason').setValidators(Validators.required);
        //     this.xuLyForm.get('reason').updateValueAndValidity();
        // }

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
    
    mergeArray(arrFrom, arrTo) {
        arrTo.forEach((element) => {
            if (!arrFrom.some((ele) => ele.id == element.id)) {
                arrFrom.push(element);
            }
        });
        return arrFrom;
    }
    btnDongY() {
        if (this.isLoading || this.isConverting) return;

        if (this.xuLyForm.invalid) {
            this._toast.error(this._translocoService.translate('vuiLongNhapLyDo'));
            return;
        }

        this.saveReasonToLocalStorage(this.xuLyForm.get('reason').value);

        this.isLoading = true;

        let _obj: any = {};
        _obj.reason = this.xuLyForm.get('reason').value;
        _obj.documentId = this.documentId;
        _obj.giveBackRequestId = this.phieuTrinhId;
        _obj.statusGiveBack = "DongY";
        _obj.action = "GIVE_BACK_REQUEST";
        if (this.fileBase64) {
            _obj.documentAttachmentHistoryDTO = {
                fileName: this.fileName,
                fileBase64Content: this.fileBase64.split(',')[1],
            };
        }
        
        this._quanLyHoSoService.processDocument(_obj).subscribe({
            next: (result) => {
                this.isLoading = false;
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
    btnTuChoi() {
        if (this.isLoading || this.isConverting) return;

        if (this.xuLyForm.invalid) {
            this._toast.error(this._translocoService.translate('vuiLongNhapLyDo'));
            return;
        }

        this.saveReasonToLocalStorage(this.xuLyForm.get('reason').value);

        this.isLoading = true;

        let _obj: any = {};
        _obj.reason = this.xuLyForm.get('reason').value;
        _obj.documentId = this.documentId;
        _obj.giveBackRequestId = this.phieuTrinhId;
        _obj.statusGiveBack = "TuChoi";
        _obj.action = "GIVE_BACK_REQUEST";
        if (this.fileBase64) {
            _obj.documentAttachmentHistoryDTO = {
                fileName: this.fileName,
                fileBase64Content: this.fileBase64.split(',')[1],
            };
        }
        
        this._quanLyHoSoService.processDocument(_obj).subscribe({
            next: (result) => {
                this.isLoading = false;
                this.closePopup(false);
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
    closePopup(result: any = false) {
        if (this.isLoading) return;
        this.dialogRef.close(result);
    }
}
