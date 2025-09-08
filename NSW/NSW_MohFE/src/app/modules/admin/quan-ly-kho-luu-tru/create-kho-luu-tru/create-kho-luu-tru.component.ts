import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { QuanLyKhoLuuTruService } from '../quan-ly-kho-luu-tru.service';
import { FormControl } from '@angular/forms';
import { max } from 'lodash';

@Component({
	selector: 'app-create-kho-luu-tru',
	standalone: true,
	imports: [ShareModule, CommonModule],
	templateUrl: './create-kho-luu-tru.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CreateKhoLuuTruComponent extends BaseComponent {
	title: string = "Thêm tệp";
	formData = new FormData();
	isLoading: boolean = false;
	fileName = new FormControl('')
	fileNameAttach: string = ""
	fileError: string = ""
	constructor(private _dialogRef: MatDialogRef<CreateKhoLuuTruComponent>,
		@Inject(MAT_DIALOG_DATA) public data: any,
		private _service: QuanLyKhoLuuTruService
	) {
		super()

		if (data) {
			console.log('datA: ', data)
			this.title = this._translocoService.translate('edit')
			this.fileNameAttach = data.originalFileName

		}
	}
	onchangeUpload(event: Event) {
		this.formData = new FormData();
		this.fileError = "";
		const input = event.target as HTMLInputElement;

		if (input.files && input.files.length > 0) {
			const maxSize = 10 * 1024 * 1024;
			const file = input.files[0];
			if (file.size > maxSize) {
				this.fileError = "* File tải lên không quá 10MB";
				this.fileNameAttach = "";
				input.value = "";
				this.changeDetectorRef.markForCheck();
				return;
			}
			// hợp lệ
			this.formData.append("file", file);
			this.fileNameAttach = file.name;
		}
		this.changeDetectorRef.markForCheck()
	}

	btnSaveItem() {
		const fileInput = document.getElementById('fileInput') as HTMLInputElement;
		if (fileInput.value == "") {
			return this._toast.error(this._translocoService.translate("invalidFile"));
		}
		if (this.fileName.value?.trim() == "") {
			return this._toast.error(this._translocoService.translate('invalid'));
		}

		if (this.isLoading) return;
		this.isLoading = true;

		this._service.uploadFile(this.formData, this.fileName.value?.trim())
			.subscribe({
				next: res => {
					this.isLoading = false;
					this.btnClose(true);
				},
				error: err => {
					this.isLoading = false;
					const msg = err.error?.message || err.message || "Người dùng đã vượt quá dung lượng cho phép (100MB)";
					this._toast.error(msg);
				}
			});

		this.changeDetectorRef.markForCheck();
	}

	btnClose(result: any = false) {
		this._dialogRef.close(result)
	}
}
