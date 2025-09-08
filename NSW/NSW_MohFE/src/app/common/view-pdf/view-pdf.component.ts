import { NgxExtendedPdfViewerModule } from 'ngx-extended-pdf-viewer';
import { CommonModule } from '@angular/common';
import { Component, Inject, Input, ViewChild } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';

@Component({
	selector: 'app-view-pdf',
	templateUrl: './view-pdf.component.html',
	styleUrls: ['./view-pdf.component.scss'],
	standalone: true,
	imports: [CommonModule, ShareModule, NgxExtendedPdfViewerModule],
})
export class ViewPdfComponent extends BaseComponent {
	@Input() isShowClose: boolean = true;
	@Input() urlLicense: string = '';
	@Input() base64Pdf: string = '';
	@Input() fileName: string = '';
	@Input() imageUrl: string = '';
	constructor(
		private dialogRef: MatDialogRef<ViewPdfComponent>,
		@Inject(MAT_DIALOG_DATA) public data: any
	) {
		super();
		if (data?.base64Pdf) {
			this.base64Pdf = data.base64Pdf;
		} else if (data?.link) {
			this.urlLicense = data.link;
		} else if (data?.imageUrl) {
			this.imageUrl = data.imageUrl
		}
		
		this.fileName = data?.title ? data.title : "số giấy phép.pdf";
	}

	ngOnDestroy(): void {
		super.ngOnDestroy();
	}
	ngOnInit(): void {
	}
	closePopup() {
		this.dialogRef.close();
	}
}
