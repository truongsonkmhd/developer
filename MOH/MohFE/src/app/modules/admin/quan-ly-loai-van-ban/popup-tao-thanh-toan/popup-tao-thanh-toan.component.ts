import { CommonModule } from '@angular/common';
import { HttpClient, HttpResponse } from '@angular/common/http';
import {
    ChangeDetectorRef,
    Component,
    ElementRef,
    Inject,
    Type
} from '@angular/core';
import {
    FormBuilder,
    UntypedFormGroup,
    Validators
} from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialog, MatDialogRef } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { UserService } from 'app/core/user/user.service';
import { User } from 'app/core/user/user.types';
import { IDocumentModel } from 'app/models/Document.Model';
import { ILicenseModel } from 'app/models/Licenses.Model';
import { IUserModel } from 'app/models/User.Model';
import { OnlyofficeEditorComponent } from 'app/modules/quan-ly-ho-so/only-office-editor';
import { QuanLyHoSoService } from 'app/modules/quan-ly-ho-so/quan-ly-ho-so.service';
import { takeUntil } from 'rxjs';

@Component({
    selector: 'app-popup-tao-thanh-toan',
    templateUrl: './popup-tao-thanh-toan.component.html',
    styleUrls: ['./popup-tao-thanh-toan.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatAutocompleteModule,
        MatProgressSpinnerModule,
        MatTooltipModule,
        MatCheckboxModule,
        MatTableModule
    ],
})
export class PopupTaoThanhToanComponent extends BaseComponent {
    isLoading: boolean = false;
    idUserGroup: string = '';
    title: string = '';
    paymentForm: any;
    formattedAmount = '';
    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private dialogRef: MatDialogRef<PopupTaoThanhToanComponent>,
        private _formBuilder: FormBuilder,
        private _httpClient: HttpClient,
        private _dialog: MatDialog,
        private _userService: UserService,
        private _changeDetectorRef: ChangeDetectorRef,
        private _matDialog: MatDialog,
        private el: ElementRef,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.title = this.data?.title;
        this.idUserGroup = this.data?.idUserGroup;

        this.paymentForm = this._formBuilder.group({
            name: ['', [Validators.required, Validators.maxLength(255)]],
            code: ['', [Validators.required, Validators.maxLength(50)]],
            amount: ['', [Validators.required, Validators.pattern(/^\d+(\.\d{1,2})?$/)]],
            description: '',
        });
    }

    ngOnInit(): void {
        if (this.data?.paymentData) {
            this.paymentForm.patchValue({
                name: this.data.paymentData.name,
                code: this.data.paymentData.code,
                amount: this.data.paymentData.amount.toString(),
                description: this.data.paymentData.description
            });
        }
    }

    savePayment(): void {
        if (this.isLoading || this.paymentForm.invalid) {
            for (const key of Object.keys(this.paymentForm.controls)) {
                if (this.paymentForm.controls[key].invalid) {
                    const invalidEle = this.el.nativeElement.querySelector(
                        `[formControlName='${key}']`
                    );
                    if (invalidEle) {
                        invalidEle.focus();
                    }
                    return;
                }
            }
            return;
        }

        this.isLoading = true;
        const paymentData = {
            name: this.paymentForm.get('name')?.value.trim(),
            code: this.paymentForm.get('code')?.value.trim(),
            description: this.paymentForm.get('description')?.value.trim(),
            amount: parseFloat(this.paymentForm.get('amount')?.value)
        };

        this.dialogRef.close(paymentData);
        this.isLoading = false;
    }

    onAmountInput(value: string) {
        const numeric = value.replace(/[^\d]/g, '');
        const number = parseInt(numeric || '0', 10);

        this.paymentForm.get('amount')?.setValue(number);
        this.formattedAmount = number.toLocaleString('vi-VN');
    }

    preventInvalidKeys(event: KeyboardEvent) {
        const allowedKeys = [
            'Backspace', 'Delete', 'ArrowLeft', 'ArrowRight', 'Tab'
        ];
        const isNumberKey = /^\d$/.test(event.key);
        if (!isNumberKey && !allowedKeys.includes(event.key)) {
            event.preventDefault();
        }
    }

    closePopup(): void {
        if (this.isLoading) return;
        this.dialogRef.close();
    }

    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
}