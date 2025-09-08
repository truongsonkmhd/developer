import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, Input, SimpleChanges } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { MatTableModule } from '@angular/material/table';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { DoanhNghiepService } from '../doanh-nghiep.service';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';

@Component({
	selector: 'app-view-cong-bo-san-pham',
	standalone: true,
	imports: [ShareModule, CommonModule, MatTableModule],
	templateUrl: './view-cong-bo-san-pham.component.html',
	styleUrls: ['./view-cong-bo-san-pham.component.scss'],
	changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ViewCongBoSanPhamComponent extends BaseComponent {
	@Input() editItem: any = {}
	@Input() documents: any = {}
	displayColumn: string[] = [
		'stt',
		'name',
		'unit',
		'declaredValue',
	];
	displayedColumns: string[] = ['title', 'fileName'];
	@Input() selectedFiles: any[] = [];
	imageExtensions = ['jpg', 'jpeg', 'png', 'pdf'];
	day: number | null = null;
	month: number | null = null;
	year: number | null = null;

	signatureImg: SafeUrl | null = null;
	base64Signature: string | null = null;
	signatureWidth: number = 0;
	signatureHeight: number = 0;
	constructor(private _dialog: MatDialog, private _http: HttpClient, private _doanhNghiepService: DoanhNghiepService, private sanitizer: DomSanitizer) {
		super();
	}
	ngOnInit(): void {
		var now = new Date();
		this.day = now.getDate();
		this.month = now.getMonth() + 1;
		this.year = now.getFullYear();

		// //Datpt: hiển thị ảnh chữ ký
		// if (this.editItem.document?.signatureFileBase64Content) {
		// 	this.base64Signature = this.editItem.document.signatureFileBase64Content;
		// 	this.signatureImg = `data:image/png;base64,${this.editItem.document.signatureFileBase64Content}`;
		// 	this.signatureHeight = 170;
		// 	const img = new Image();
		// 	img.onload = () => {
		// 		this.signatureWidth = (img.width / img.height) * 170;
		// 	}
		// }


	}
	ngOnChanges(changes: SimpleChanges): void {
		if (this.editItem?.document?.signatureIdInFileServer) {
            this._doanhNghiepService
                .base64FileService(
                    this.editItem.document.signatureIdInFileServer
                )
                .subscribe((res: any) => {
                    this.base64Signature = res?.data;
                    const unsafeImageUrl = `data:image/png;base64,${res.data}`;
                    this.signatureImg =
                        this.sanitizer.bypassSecurityTrustUrl(unsafeImageUrl);
                    this.editItem.document.signatureFileBase64Content =
                        unsafeImageUrl;
                    this.signatureHeight = 170;
                    const img = new Image();
                    img.onload = () => {
                        this.signatureWidth = (img.width / img.height) * 170;
                    };
                    img.src = unsafeImageUrl;
                    this.changeDetectorRef.markForCheck();
                });
        }

		if (changes.editItem) {
			this.editItem = changes.editItem.currentValue
			this.changeDetectorRef.markForCheck()
		}

	}
	ngOnDestroy(): void {
		super.ngOnDestroy();
	}
	clickToPreview(file: any) {
		if (this.imageExtensions.includes(file?.extension)) {
			this._api.getEntity(this._api.base64FileService(file?.idInFileServer), (res => {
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
		} else {
			//code download
			this._http.get(this._api.downloadFile(file.idInFileServer, file.fileName), {
				responseType: 'blob'
			}).subscribe({
				next: (blob: Blob) => {
					const url = window.URL.createObjectURL(blob);
					const a = document.createElement('a');
					a.href = url;
					a.download = file.fileName;
					a.click();
					window.URL.revokeObjectURL(url); // giải phóng bộ nhớ
				},
			})
		}
	}
}
