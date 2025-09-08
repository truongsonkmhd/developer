import { takeUntil } from 'rxjs';
import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { FormControl, FormsModule } from '@angular/forms';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatTableModule } from '@angular/material/table';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { QuanLyKhoLuuTruService } from '../quan-ly-kho-luu-tru.service';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';
import { HttpClient } from '@angular/common/http';
import { CreateKhoLuuTruComponent } from '../create-kho-luu-tru/create-kho-luu-tru.component';
import { FuseConfirmationDialogComponent } from '@fuse/services/confirmation/dialog/dialog.component';
import { FuseConfirmationService } from '@fuse/services/confirmation';

@Component({
	selector: 'app-list-kho-luu-tru',
	standalone: true,
	imports: [ShareModule, CommonModule, FormsModule, MatTableModule, MatDialogModule, MatPaginatorModule],
	templateUrl: './list-kho-luu-tru.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ListKhoLuuTruComponent extends BaseComponent {
	datas: any[] = []
	displayColumns: string[] = ["stt", "name", "fileName", "fileSize", "thaotac"];
	isCreate: boolean = false;
	length: number = 0
	formData = new FormData();
	searchValue = new FormControl("");
	imageExtensions = ['jpg', 'jpeg', 'png', 'pdf'];

	currentPageIndex: number = 0;
	currentPageSize: number = 10;

	totalFileSize: number = 0;

	constructor(private _service: QuanLyKhoLuuTruService, private _dialog: MatDialog, private _http: HttpClient,
		private _fuseConfirmService: FuseConfirmationService
	) {
		super()
	}
	ngOnInit(): void {
		this._service.storages.pipe(takeUntil(this._unsubscribeAll)).subscribe({
			next: (res: any) => {
				if (res?.data) {
					this.datas = res.data.map((ele, index) => ({
						...ele,
						stt: index + 1 + this.currentPageIndex * this.currentPageSize,
					}));
					this.length = res.totalRecord;
				} else {
					this.datas = [];
				}
				this.changeDetectorRef.markForCheck();
			}
		});

		this.loadTotalSize();
	}
	ngOnDestroy(): void {
		super.ngOnDestroy()
	}
	btnSearch() {
		this.getPage({ pageIndex: 0, pageSize: 10, length: 10 })
	}
	getPage(event: PageEvent) {
		this.currentPageIndex = event.pageIndex;
		this.currentPageSize = event.pageSize;
		this._service.searchStorage(event, this.searchValue.value);
	}
	btnAddOrEdit(file?) {
		const dialogRef = this._dialog.open(CreateKhoLuuTruComponent, {
			width: "40vw",
			data: file
		});
		dialogRef.afterClosed().subscribe(res => {
			if (res) {
				this.btnSearch();
			}
			this.loadTotalSize(); // ⟵ cập nhật sau tạo/sửa
		});
	}

	btnPreview(file) {
		if (this.imageExtensions.includes(file?.fileExtension)) {
			this._api.getEntity(this._api.base64FileService(file?.idFileServer), (res => {
				if (res) {
					let _data: any = { imageUrl: res.data }
					if (file?.extension == 'pdf') {
						_data = {
							base64Pdf: res.data
						}
					}
					this._dialog.open(ViewPdfComponent, {
						width: "60vw",
						data: _data
					})
				}
			}))
		}
	}
	btnDownload(file) {
		this._http.get(this._api.downloadFile(file.idFileServer, file.originalFileName), {
			responseType: 'blob'
		}).subscribe({
			next: (blob: Blob) => {
				const url = window.URL.createObjectURL(blob);
				const a = document.createElement('a');
				a.href = url;
				a.download = file.originalFileName;
				a.click();
				window.URL.revokeObjectURL(url);
			},
		})
	}
	btnDelete(file) {
		if (!file) return;
		const confirmDialog = this._fuseConfirmService.open({
			title: this._translocoService.translate('banCoChacChan'),
			message: file.name,
		});
		confirmDialog.afterClosed().subscribe(res => {
			if (res) {
				this._http.delete(this._api.deleteFileStorage(file.id))
					.pipe(takeUntil(this._unsubscribeAll))
					.subscribe(() => {
						this._toast.success(this._translocoService.translate("success"));
						this.btnSearch();
						this.loadTotalSize();
					});
			}
		});
	}

	loadTotalSize(): void {
		this._service.getSumFileSize()
			.pipe(takeUntil(this._unsubscribeAll))
			.subscribe({
				next: (res: any) => {
					this.totalFileSize = res?.data ? res.data / (1024 * 1024) : 0; // MB
					this.changeDetectorRef.markForCheck();
				},
				error: () => {
					this.totalFileSize = 0;
					this.changeDetectorRef.markForCheck();
				}
			});
	}
}
