import { CommonModule } from '@angular/common';
import { Component, Inject } from '@angular/core';
import { FormControl } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';

@Component({
    selector: 'app-popup-nhap-mo-ta',
    standalone: true,
    imports: [CommonModule, ShareModule],
    templateUrl: './popup-nhap-mo-ta.component.html',
    styleUrls: ['./popup-nhap-mo-ta.component.scss'],
})
export class PopupNhapMoTaComponent extends BaseComponent {
    describe = new FormControl('');
    constructor(
        private dialogRef: MatDialogRef<PopupNhapMoTaComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.describe.setValue(this.data ?? '');
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    btnSave() {
        this.closePopup(this.describe.value);
    }
    closePopup(result: any = false) {
        this.dialogRef.close(result);
    }
}
