import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, Inject } from '@angular/core';
import {
    FormBuilder,
    FormsModule,
    UntypedFormGroup,
    Validators,
} from '@angular/forms';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { DangKyQuangCaoComponent } from '../dang-ky-quang-cao.component';

@Component({
    selector: 'app-san-pham-quang-cao',
    standalone: true,
    imports: [ShareModule, CommonModule, MatDatepickerModule],
    templateUrl: './san-pham-quang-cao.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SanPhamQuangCaoComponent extends BaseComponent {
    editItem: any = {};
    productForm: UntypedFormGroup;
    stt: number = 0;
    constructor(
        private dialogRef: MatDialogRef<SanPhamQuangCaoComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private _fb: FormBuilder
    ) {
        super();
        this.productForm = this._fb.group({
            productName: ['', Validators.required],
            cerCodeOfProdDeclaration: ['', Validators.required],
            cerDateOfProdDeclaration: [null, Validators.required],
        });
        this.stt = this.data.stt;
        if (this.data.item) {
            this.editItem = this.data.item;
        }
        console.log('datA: ', data);
    }
    ngOnInit(): void {
        this.productForm.patchValue({
            productName: this.editItem.productName,
            cerDateOfProdDeclaration: this.editItem.cerDateOfProdDeclaration,
            cerCodeOfProdDeclaration: this.editItem.cerCodeOfProdDeclaration,
        });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    btnSave() {
        if (this.productForm.invalid) {
            // Đánh dấu tất cả các field để hiển thị lỗi
            this.productForm.markAllAsTouched();
            return;
        }
        let obj: any = this._api.getValue(this.productForm, [
            {
                name: 'productName',
                type: 'string',
            },
            {
                name: 'cerCodeOfProdDeclaration',
                type: 'string',
            },
            {
                name: 'cerDateOfProdDeclaration',
                type: 'date',
            },
        ]);
        if (
            obj.productName.trim() == '' ||
            obj.cerCodeOfProdDeclaration.trim() == '' ||
            obj.cerDateOfProdDeclaration == null
        ) {
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }
        obj.stt = this.stt;

        this.btnClose(obj);
    }
    btnClose(result: any = false) {
        this.dialogRef.close(result);
    }
}
