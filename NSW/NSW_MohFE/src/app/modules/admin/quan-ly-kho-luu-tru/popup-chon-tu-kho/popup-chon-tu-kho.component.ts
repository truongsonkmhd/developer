import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { MatDialog, MatDialogRef } from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatTableModule } from '@angular/material/table';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { QuanLyKhoLuuTruService } from '../quan-ly-kho-luu-tru.service';
import { takeUntil } from 'rxjs';
import { FormControl } from '@angular/forms';
import { MatRadioModule } from '@angular/material/radio';
import { HttpClient } from '@angular/common/http';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';

@Component({
	selector: 'app-popup-chon-tu-kho',
	standalone: true,
	imports: [ShareModule, CommonModule, MatTableModule, MatPaginatorModule, MatRadioModule],
	templateUrl: './popup-chon-tu-kho.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopupChonTuKhoComponent extends BaseComponent {
	datas: any[] = [];
	displayColumns: string[] = ['select', 'stt', 'name', 'fileName', 'thaotac'];
	searchValue = new FormControl('');
	length: number = 0;
	imageExtensions = ['jpg', 'jpeg', 'png', 'pdf'];
	selectedFile: any;

	// lưu lại thông tin phân trang hiện tại
	currentPageIndex: number = 0;
	currentPageSize: number = 10;

	constructor(
		private _dialogRef: MatDialogRef<PopupChonTuKhoComponent>,
		private _service: QuanLyKhoLuuTruService,
		private _dialog: MatDialog,
		private _http: HttpClient
	) {
		super();
	}

	ngOnInit(): void {
		this._service.storages.pipe(takeUntil(this._unsubscribeAll)).subscribe({
			next: (res: any) => {
				if (res.data) {
					console.log('res: ', res);
					this.datas = res.data.map((ele, index) => ({
						...ele,
						stt: index + 1 + this.currentPageIndex * this.currentPageSize,
					}));
					this.length = res.totalRecord;
				} else {
					this.datas = [];
				}
				this.changeDetectorRef.markForCheck();
			},
		});
	}

	ngOnDestroy(): void {
		super.ngOnDestroy();
	}

	btnSearch() {
		this.getPage({ pageIndex: 0, pageSize: 10, length: 10 } as PageEvent);
	}

	// 	getPage(event: PageEvent) {
	// 		this.stt = event.pageIndex * event.pageSize
	// 		this._service.searchStorage(event, this.searchValue.value)
	// 	}

	// new code
	getPage(event: PageEvent) {
		this.currentPageIndex = event.pageIndex;
		this.currentPageSize = event.pageSize;
		this._service.searchStorage(event, this.searchValue.value);
	}

	clickToSelectFile(file) {
		this.selectedFile = file;
	}
	// 	btnSave() {
	// 		if (this.selectedFile == null) {
	// 			return this._toast.error(this._translocoService.translate('invalidAttachment'))
	// 		}
	// 		this._http.get(this._api.base64FileService(this.selectedFile.idFileServer)).subscribe((res: any) => {
	// 			console.log("res sauu khi luu: ", res)
	// 			let newObj = {
	// 				file: this.selectedFile,
	// 				base64: res?.data
	// 			}
	// 			this.btnClose(newObj)

	// 		})
	// 	}

	// new code
	btnSave() {
		if (this.selectedFile == null) {
			return this._toast.error(this._translocoService.translate('invalidAttachment'));
		}
		this._http.get(this._api.base64FileService(this.selectedFile.idFileServer)).subscribe((res: any) => {
			let newObj = {
				file: this.selectedFile,
				base64: res?.data,
			};
			this.btnClose(newObj);
		});
	}

	btnClose(result: any = false) {
		this._dialogRef.close(result);
	}

	btnPreview(file) {
		if (this.imageExtensions.includes(file?.fileExtension)) {
			this._api.getEntity(this._api.base64FileService(file?.idFileServer), (res => {
				if (res) {
					let _data: any = { imageUrl: res.data };
					if (file?.extension == 'pdf') {
						_data = { base64Pdf: res.data };
					}
					this._dialog.open(ViewPdfComponent, {
						width: '60vw',
						data: _data,
					});
				}
			}));
		}
	}

	btnDownload(file) {
		this._http.get(this._api.downloadFile(file.idFileServer, file.originalFileName), {
			responseType: 'blob',
		}).subscribe({
			next: (blob: Blob) => {
				const url = window.URL.createObjectURL(blob);
				const a = document.createElement('a');
				a.href = url;
				a.download = file.originalFileName;
				a.click();
				window.URL.revokeObjectURL(url);
			},
		});
	}

	isPdfFile(file) {
		return this.imageExtensions.includes(file?.fileExtension);
	}
}
