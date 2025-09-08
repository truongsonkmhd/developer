import { NgxExtendedPdfViewerModule } from 'ngx-extended-pdf-viewer';
import { CommonModule } from '@angular/common';
import { Component, Inject, Input, ViewChild } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';

@Component({
    selector: 'app-view-thanh-toan',
    templateUrl: './view-thanh-toan.component.html',
    styleUrls: ['./view-thanh-toan.component.scss'],
    standalone: true,
    imports: [CommonModule, ShareModule, NgxExtendedPdfViewerModule],
})
export class ViewThanhToanComponent extends BaseComponent {
    @Input() isShowClose: boolean = true;
    @Input() urlLicense: string = '';
    @Input() base64Data: string = '';
    @Input() fileName: string = '';
    fileType: 'pdf' | 'image' | null = null;

    constructor(
        private dialogRef: MatDialogRef<ViewThanhToanComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        if (data?.base64Data) {
            this.base64Data = data.base64Data;
            this.fileType = this.determineFileType(data.base64Data, data.fileName);
        } else if (data?.link) {
            this.urlLicense = data.link;
            this.fileType = this.determineFileType(data.link, data.fileName);
        }

        this.fileName = data?.title ? data.title : "document.pdf";
    }

    ngOnDestroy(): void {
        super.ngOnDestroy();
    }

    closePopup() {
        this.dialogRef.close();
    }

    private determineFileType(data: string, fileName?: string): 'pdf' | 'image' | null {
        if (fileName) {
            const extension = fileName.split('.').pop()?.toLowerCase();
            if (extension === 'pdf') {
                return 'pdf';
            } else if (['jpg', 'jpeg', 'png', 'gif', 'bmp'].includes(extension)) {
                return 'image';
            }
        }
        if (data.startsWith('data:image/') || data.match(/\.(jpg|jpeg|png|gif|bmp)$/i)) {
            return 'image';
        } else if (data.startsWith('data:application/pdf') || data.endsWith('.pdf')) {
            return 'pdf';
        }
        return null;
    }
}