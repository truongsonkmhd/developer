import { CommonModule } from "@angular/common";
import { ChangeDetectionStrategy, Component, Inject } from "@angular/core";
import { FormBuilder, UntypedFormGroup, Validators } from "@angular/forms";
import { MAT_DIALOG_DATA, MatDialogRef } from "@angular/material/dialog";
import { BaseComponent } from "app/core/base/Base.component";
import { ShareModule } from "app/core/share.module";

@Component({
    selector: 'app-chi-tieu-chat-luong',
    templateUrl: './chi-tieu-chat-luong.component.html',
    standalone: true,
    imports: [
        ShareModule,
        CommonModule,
    ],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ChiTieuChatLuongComponent extends BaseComponent {
    editItem: any = {};
    qualityIndicatorsForm: UntypedFormGroup;
    stt: number = 0;
    constructor(
        private dialogRef: MatDialogRef<ChiTieuChatLuongComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private _fb: FormBuilder
    ) {
        super();
        this.qualityIndicatorsForm = this._fb.group({
            name: ['', Validators.required],
            unit: ['', Validators.required],
            declaredValue: [null, Validators.required],
        });
        this.stt = this.data.stt;
        if (this.data.item) {
            this.editItem = this.data.item;
        }
        console.log('datA: ', data);
    }
    ngOnInit(): void {
        this.qualityIndicatorsForm.patchValue({
            name: this.editItem.name,
            unit: this.editItem.unit,
            declaredValue: this.editItem.declaredValue,
        })
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    btnSave() {
        let obj: any = this._api.getValue(this.qualityIndicatorsForm, [
            {
                name: 'name',
                type: 'string',
            },
            {
                name: 'unit',
                type: 'string',
            },
            {
                name: 'declaredValue',
                type: 'string',
            },
        ]);
        if (obj.name.trim() == '' || obj.unit.trim() == '' || obj.declaredValue == null) {
            return this._toast.error(this._translocoService.translate("invalid"));
        }
        obj.stt = this.stt;

        this.btnClose(obj);
    }
    btnClose(result: any = false) {
        this.dialogRef.close(result);
    }
}