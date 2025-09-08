import { HttpClient, HttpResponse } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { Component, Inject } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import {
	MAT_DIALOG_DATA,
	MatDialog,
	MatDialogRef,
} from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDocumentModel, IInvoice } from 'app/models/Document.Model';
import { takeUntil } from 'rxjs';
import { DoanhNghiepService } from '../doanh-nghiep.service';
import { UploadThanhToanComponent } from './upload-thanh-toan/upload-thanh-toan.component';
import { MatTooltipModule } from '@angular/material/tooltip';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';
import { BienLaiComponent } from 'app/common/van-ban/bien-lai/bien-lai.component';

@Component({
	selector: 'app-thanh-toan',
	templateUrl: './thanh-toan.component.html',
	styleUrls: ['./thanh-toan.component.scss'],
	standalone: true,
	imports: [
		MatSelectModule,
		MatTableModule,
		ReactiveFormsModule,
		ShareModule,
		MatDatepickerModule,
		MatNativeDateModule,
		CommonModule,
		MatSnackBarModule,
		MatPaginatorModule,
		MatTooltipModule,
		ViewPdfComponent
	],
})
export class ThanhToanComponent extends BaseComponent {
	bankName: string = '';
	bankAccountName: string = '';
	bankAccountNumber: string = '';

	displayedPaymentHistoryColumns: string[] = [
		'STT',
		'nguoiXuLy',
		'lyDo',
		'tenAnh',
		'ngayThanhToan',
		'thaoTac',
	];
	imageExtensions = ['jpg', 'jpeg', 'png'];
	lengthPaymentHistory: number = 0;
	pageIndexPaymentHistory: number = 0;
	paymentHistory: IInvoice[];
	document: IDocumentModel;
	idSelected: string = '';
	isNotPreview: boolean = true;
	isShowImage: boolean = false;
	base64Pdf: string = '';
	amountRePayable: any[] = [];
	constructor(
		private _doanhNghiepService: DoanhNghiepService,
		private dialogRef: MatDialogRef<ThanhToanComponent>,
		private _http: HttpClient,
		@Inject(MAT_DIALOG_DATA) public data: any,
		private _dialog: MatDialog
	) {
		super();
		this.document = data;
		this.getPaymentHistory(this.pageIndexPaymentHistory, 10);
		this.getPaymentInfo();
	}

	ngOnInit(): void {
	}

	onPageChangePaymentHistory(event: PageEvent) {
		const page = event.pageIndex;
		const size = event.pageSize;
		this.getPaymentHistory(page, size, null);
	}

	getPaymentHistory(
		page: number,
		size: number,
		sort: string[] = ['paymentDate,desc']
	) {
		if (this.document) {
			this._doanhNghiepService
				.getPaymentHistory(this.document.id, { page, size, sort })
				.pipe(takeUntil(this._unsubscribeAll))
				.subscribe((response) => {
					if (response.status) {
						this.paymentHistory = response.data.content;
						this.lengthPaymentHistory = response.data.totalElements;
						this.changeDetectorRef.markForCheck()
					}
				});
		}
	}

	getPaymentInfo() {
		if (this.document) {
			this._doanhNghiepService.previewThanhToan(this.document.id)
				.pipe(
					takeUntil(this._unsubscribeAll)
				)
				.subscribe(invoice => {
					if (invoice.status) {
						this.bankName = invoice.data.bankName;
						this.bankAccountName = invoice.data.bankAccountName;
						this.bankAccountNumber = invoice.data.bankAccountNumber;
						this.amountRePayable = invoice.data.amountRePayables;
						this.changeDetectorRef.detectChanges();
					}
				})
		}
	}

	openUploadDialog() {
		const dialogRef = this._dialog.open(UploadThanhToanComponent, {
			width: '60vw',
			data: {
				document: this.document,
				amountRePayable: this.amountRePayable
			},
			disableClose: true,
			panelClass: 'overflow-auto',
		});
		dialogRef.afterClosed().subscribe((res) => {
			if (res) {
				this.closePopup()
			}
		});
	}
	clickToPreview(file) {
		var fileId = file.id;
		const extension = file.fileName ? file.fileName.split('.').pop().toLowerCase() : '';
		this.isNotPreview = !this.isNotPreview;
		if (this.imageExtensions.includes(extension)) {
			this.isShowImage = true;
		} else {
			this.isShowImage = false;
		}
		if (fileId == null || fileId == this.idSelected) {
			return;
		}
		this.idSelected = fileId;
		this._http
			.get(this._api.previewPayment(fileId))
			.pipe(takeUntil(this._unsubscribeAll))
			.subscribe({
				next: (res: any) => {
					if (res) {
						this.base64Pdf = res.data.fileBase64Content;

						this.changeDetectorRef.markForCheck();
					}
				},
			});
	}
	clickToDownload(fileId: string, fileName: string) {
		this._http.get(this._api.downloadPayment(fileId), {
			responseType: 'blob'
		}).subscribe({
			next: (blob: Blob) => {
				const url = window.URL.createObjectURL(blob);
				const a = document.createElement('a');
				a.href = url;
				a.download = fileName;
				a.click();
				window.URL.revokeObjectURL(url); // giải phóng bộ nhớ
			},
		})

	}
	closePopup() {
		this.dialogRef.close();
	}
	isAblePaymented() {
		if (this.amountRePayable.length)
			return true;
		return true;
	}

	btnXemBienLai(): void {
        const dialogRef = this._dialog.open(BienLaiComponent, {
           	width: '100%',          // cho phép chiếm full chiều ngang
			maxWidth: '900px',      // nhưng không vượt quá 900px
			height: 'auto',
			maxHeight: '95vh',      // không vượt quá chiều cao màn hình
			autoFocus: false,       // tránh auto focus làm nhảy scroll
			panelClass: 'bien-lai-dialog',
			data: {
				nswCode: this.document.nswCode
			},
        });

        dialogRef.afterClosed().subscribe(result => {
            console.log('Biên lai dialog was closed');
        });
    }
}
