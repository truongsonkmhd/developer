import { CommonModule } from '@angular/common';
import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { NgxExtendedPdfViewerModule } from 'ngx-extended-pdf-viewer';

@Component({
    selector: 'app-view-chu-ky-so',
    templateUrl: './view-chu-ky-so.component.html',
    styleUrls: ['./view-chu-ky-so.component.scss'],
    standalone: true,
    imports: [CommonModule, ShareModule, NgxExtendedPdfViewerModule],
})
export class ViewChuKySoComponent extends BaseComponent {
    today = new Date();
    urlPdf: string =
        'http://192.168.100.14:8101/api/files/get?id=bcb919ea-e9f2-438e-87cf-406a3a61fac4';
    constructor(
        private dialogRef: MatDialogRef<ViewChuKySoComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();

    }
    closePopup(result: any = false) {
        this.dialogRef.close(result);
    }
}
