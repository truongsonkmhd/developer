import { CommonModule } from '@angular/common';
import { Component, Inject } from '@angular/core';
import {
    FormBuilder,
    FormControl,
    FormGroup,
    ReactiveFormsModule,
    Validators,
} from '@angular/forms';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatRadioModule } from '@angular/material/radio';
import { MatTableModule } from '@angular/material/table';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import {
    IAmountRePayable,
    IDocumentModel,
    IInvoice,
} from 'app/models/Document.Model';
import { takeUntil } from 'rxjs';
import { DoanhNghiepService } from '../../doanh-nghiep.service';

@Component({
    selector: 'app-upload-thanh-toan',
    templateUrl: './upload-thanh-toan.component.html',
    styleUrls: ['./upload-thanh-toan.component.scss'],
    standalone: true,
    imports: [
        MatTableModule,
        ReactiveFormsModule,
        ShareModule,
        CommonModule,
        MatRadioModule,
        MatDatepickerModule,
    ],
})
export class UploadThanhToanComponent extends BaseComponent {
    document: IDocumentModel;
    dataSource: IAmountRePayable[] = [];
    displayedColumns: string[] = ['select', 'stt', 'typeCost', 'cost', 'note'];
    invoiceForm: FormGroup;
    invoice: IInvoice;
    fileName: string = '';
    fileSize: number | null = null;
    selectedImage: string = '';
    selectedImageBase64: string = '';
    disableButton: boolean = false;
    reason = new FormControl('');
    selectedRow = new FormControl(null, Validators.required);
    constructor(
        private dialogRef: MatDialogRef<UploadThanhToanComponent>,
        @Inject(MAT_DIALOG_DATA)
        public data: { document: any; amountRePayable: any[] },
        private _doanhNghiepService: DoanhNghiepService,
        private _fb: FormBuilder
    ) {
        super();
        this.document = data.document;
        this.dataSource = data.amountRePayable;
    }
    ngOnInit(): void {
        this.invoiceForm = this._fb.group({
            phone: [
                '',
                Validators.required,
                Validators.pattern(/^[0-9]*$/), // chỉ số
                Validators.maxLength(10),
            ],
            paymentDate: [new Date(), Validators.required],
            handler: [''],
            invoiceNumber: [null, Validators.required],
        });
    }
    onFileSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        if (input.files && input.files.length > 0) {
            const file = input.files[0];
            this.fileName = file?.name || '';
            this.fileSize = file?.size || null;
            const reader = new FileReader();
            reader.onload = () => {
                const result = reader.result as string;
                this.selectedImage = result;
                this.selectedImageBase64 = result.split(',')[1];
                this.changeDetectorRef.markForCheck();
            };
            reader.readAsDataURL(file);
        }
    }

    submitThanhToan() {
        if (this.invoiceForm.invalid) {
            this.invoiceForm.markAllAsTouched();
            this._toast.error(this._translocoService.translate('invalid'));
            return;
        }
        if (this.selectedRow.invalid) {
            this.selectedRow.markAsTouched();
            this._toast.error(
                this._translocoService.translate('mustSelectInvoiceToPaid')
            );
            return;
        }
        if (!this.selectedImageBase64) {
            return this._toast.error(
                this._translocoService.translate('invalidFile')
            );
        }
        this.disableButton = true;
        this.invoice = {
            ...this.invoice,
            fileBase64Content: this.selectedImageBase64,
            fileName: this.fileName,
            phone: this.invoiceForm.get('phone')?.value,
            paymentDate: this.invoiceForm.get('paymentDate')?.value,
            handler: this.invoiceForm.get('handler')?.value,
            invoiceNumber: this.invoiceForm.get('invoiceNumber')?.value,
            message: this.reason.value ?? '',
            paymentInfor: {
                amountRePayables: this.selectedRow.value
                    ? [this.selectedRow.value]
                    : [],
            },
        };
        this._doanhNghiepService
            .thanhToan(this.invoice, this.document.id)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe({
                next: () => {
                    this._toast.success(
                        this._translocoService.translate('successPayment')
                    );
                    this.closePopup(true);
                },
                error: (err) => {
                    this._toast.error(
                        this._translocoService.translate('failPayment')
                    );
                    this.disableButton = false;
                },
            });
    }
    removeAttachFile() {
        this.selectedImageBase64 = null;
        this.fileName = '';
        const fileInput = document.getElementById(
            `fileInput`
        ) as HTMLInputElement;
        fileInput.value = '';
    }
    closePopup(result = false) {
        this.dialogRef.close(result);
    }
    clickToSelect(row) {
        this.selectedRow.patchValue(row);
    }
}
