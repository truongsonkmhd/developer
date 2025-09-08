import { CommonModule } from "@angular/common";
import { HttpClient } from "@angular/common/http";
import { ChangeDetectionStrategy, Component } from "@angular/core";
import { FormControl } from "@angular/forms";
import { MatDialog, MatDialogRef } from "@angular/material/dialog";
import { MatPaginatorModule, PageEvent } from "@angular/material/paginator";
import { MatRadioModule } from "@angular/material/radio";
import { MatTableModule } from "@angular/material/table";
import { ViewPdfComponent } from "app/common/view-pdf/view-pdf.component";
import { BaseComponent } from "app/core/base/Base.component";
import { ShareModule } from "app/core/share.module";
import { takeUntil } from "rxjs";
import { ChuKyService } from "../../chu-ky.service";

@Component({
    selector: 'app-chon-chu-ky',
    standalone: true,
    imports: [ShareModule, CommonModule, MatTableModule, MatPaginatorModule, MatRadioModule],
    templateUrl: './chon-chu-ky.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ChonChuKyComponent extends BaseComponent {
    displayColumns: string[] = [
        'select',
        'stt',
        'tenChuKy',
        'chucDanhKy',
        'nguoiKy',
        'anhChuKy',
        'thaoTac',
    ];
    searchValue = new FormControl("");
    datas: any[] = [];
    length: number = 0;
    selectedSignature: any;
    imageExtensions = ['jpg', 'jpeg', 'png', 'pdf'];

    constructor(
        private _dialogRef: MatDialogRef<ChonChuKyComponent>,
        private _service: ChuKyService,
        private _dialog: MatDialog,
        private _http: HttpClient
    ) {
        super();
    }

    ngOnInit(): void {
        this.btnSearch();
    }

    btnClose(result: any = false) {
        this._dialogRef.close(result)
    }

    btnSearch() {
        this.getPage({ pageIndex: 0, pageSize: 10, length: 10 })
    }
    getPage(event: PageEvent) {
        const sort = 'stt,desc';
        this._service.searchChuKyNormal(this.searchValue.value, event, sort)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe({
                next: (res: any) => {
                    if (res.data) {
                        this.datas = res.data
                        this.length = res.totalRecord;
                    } else {
                        this.datas = []
                        this.length = 0
                    }
                    this.changeDetectorRef.detectChanges()
                }
            })
    }

    clickToSelectFile(signature) {
        this.selectedSignature = signature
    }
    btnSave() {
        if (this.selectedSignature == null) {
            return this._toast.error(this._translocoService.translate('invalidAttachment'))
        }
        this._http.get(this._api.base64FileService(this.selectedSignature.idInFileServer)).subscribe((res: any) => {
            let newObj = {
                signatureInfo: this.selectedSignature,
                base64: res?.data
            }
            this.btnClose(newObj)
        })
    }
    btnPreview(signature) {
        if (this.imageExtensions.includes(signature?.fileExtension)) {
            this._api.getEntity(this._api.base64FileService(signature?.idInFileServer), (res => {
                if (res) {
                    let _data: any = { imageUrl: res.data }
                    if (signature?.extension == 'pdf') {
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
    btnDownload(signature) {
        this._http.get(this._api.downloadFile(signature.idInFileServer, signature.fileName), {
            responseType: 'blob'
        }).subscribe({
            next: (blob: Blob) => {
                const url = window.URL.createObjectURL(blob);
                const a = document.createElement('a');
                a.href = url;
                a.download = signature.fileName;
                a.click();
                window.URL.revokeObjectURL(url);
            },
        })
    }
    isPdfFile(signature) {
        return this.imageExtensions.includes(signature?.fileExtension)
    }
}