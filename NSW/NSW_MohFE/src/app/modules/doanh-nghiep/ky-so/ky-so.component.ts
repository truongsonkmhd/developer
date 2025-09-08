import { SelectionModel } from "@angular/cdk/collections";
import { CommonModule } from "@angular/common";
import { HttpClient } from "@angular/common/http";
import { ChangeDetectionStrategy, Component, Inject } from "@angular/core";
import { MatCheckboxModule } from "@angular/material/checkbox";
import { MatNativeDateModule } from "@angular/material/core";
import { MatDatepickerModule } from "@angular/material/datepicker";
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from "@angular/material/dialog";
import { MatTableModule } from "@angular/material/table";
import { ViewPdfComponent } from "app/common/view-pdf/view-pdf.component";
import { BaseComponent } from "app/core/base/Base.component";
import { ShareModule } from "app/core/share.module";
import { isEmpty } from "lodash";
import { concat, forkJoin, map, Observable, of, reduce } from "rxjs";
import { ChuKyService } from "../chu-ky.service";
import { DoanhNghiepService } from "../doanh-nghiep.service";
import { ChonChuKyComponent } from "../thong-tin-doanh-nghiep/chon-chu-ky/chon-chu-ky.component";
import { ISignatureInfo } from "app/models/Signature.Model";

@Component({
    selector: 'app-ky-so',
    standalone: true,
    imports: [
        ShareModule,
        CommonModule,
        MatTableModule,
        MatDatepickerModule,
        MatDialogModule,
        MatNativeDateModule,
        MatCheckboxModule
    ],
    templateUrl: './ky-so.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class KySoComponent extends BaseComponent {
    datas: any[] = []
    displayColumns: string[] = ["select", "stt", "name", "state", "thaotac"];
    imageExtensions = ['jpg', 'jpeg', 'png', 'pdf'];
    selection = new SelectionModel<any>(true, []);
    base64Signature: string = '';
    signatureInfo: ISignatureInfo = {};
    signatureImg: string | null = null;
    constructor(
        private _dialogRef: MatDialogRef<KySoComponent>,
        private _dialog: MatDialog,
        private _http: HttpClient,
        private _doanhNghiepService: DoanhNghiepService,
        private _chuKyService: ChuKyService,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.datas = data;
    }

    ngOnInit(): void {
        console.log("datas", this.datas);
    }

    btnClose(result: any = false) {
        this._dialogRef.close(result)
    }

    isAllSelected() {
        return this.selection.selected.length === this.datas.length;
    }

    masterToggle() {
        this.isAllSelected()
            ? this.selection.clear()
            : this.datas.forEach(row => this.selection.select(row));
    }

    dialogChonChuKy(){
        const dialog = this._dialog.open(ChonChuKyComponent, {
            width: '40vw'
        })
        dialog.afterClosed().subscribe((res) => {
            if(res){
                this.base64Signature = res.base64;
                this.signatureInfo = res.signatureInfo;
                this.signatureImg = `data:image/${res.extension};base64,${res.base64}`;
                this.changeDetectorRef.detectChanges();
            }
        })
    }

    btnSave() {
        if(this.base64Signature === ''){
            return this._toast.error(this._translocoService.translate("mustSelectSignature"))
        }
        if (isEmpty(this.selection.selected)) {
            return this._toast.error(this._translocoService.translate("mustSelectFile"));
        } else {
            forkJoin(
                ...this.selection.selected.map(ele => this.getBase64FileService(ele)),
                (...res) => {
                    return res;
                }
            ).subscribe({
                next: (resBase64) => {
                    console.log(resBase64);
                    this.getInfoSignature().subscribe({
                        next: (data) => {
                            let signatureInformation = JSON.parse(data);
                            if (!signatureInformation?.CertInfo?.SerialNumber) {
                                return this._toast.error(this._translocoService.translate("loiThongTinChuKySo"))
                            }
                            concat(
                                ...resBase64.map((ele: any) => {
                                    return this.signOneFile(ele, signatureInformation?.CertInfo?.SerialNumber);
                                })
                            ).pipe(reduce((acc, ele) => {
                                acc.push(ele);
                                return acc;
                            }, [])).subscribe({
                                next: (res) => {
                                    // thông baos thành công, đóng popup và trả dữ liệu ra bên ngoài
                                    this._toast.success(this._translocoService.translate("success"))
                                    this._dialogRef.close(res);
                                }
                            })
                        },
                        error: (err) => {
                            console.error("getInfoSignature: err: ", err);
                        },
                        complete: () => {

                        }
                    });

                },
                error: () => {
                    // todo error
                },
                complete: () => {

                }
            });
        }

    }
    btnPreview(file) {
        if (this.imageExtensions.includes(file?.fileExtension)) {
            this._api.getEntity(this._api.base64FileService(file?.idFileServer), (res => {
                if (res) {
                    let _data: any = { imageUrl: res.data }
                    if (file?.extension == '.pdf') {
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
                window.URL.revokeObjectURL(url); // giải phóng bộ nhớ
            },
        })
    }
    isPdfFile(file) {
        return this.imageExtensions.includes(file?.fileExtension)
    }

    getInfoSignature(): Observable<any> {
        return this._doanhNghiepService.getVCGAInfo();
    }

    signOneFile(file: any, serialNumber: string): Observable<any> {
        var dataSign = {
            fileData: file.base64,
            certSerial: serialNumber,
            signDate: null,
            fieldName: '',
            typeSign: '4',
            page: `${1}`,
            px: 0,
            py: 0,
            pw: 0,
            ph: 0,
            imageData: this.base64Signature,
        }; // set vị trí thông tin file chữ ký

        return this._http
            .post(
                `http://localhost:6704/api/mobi/signpdf`,
                dataSign
            ).pipe(map(x => {
                return {
                    id: file.docId,
                    filename: file.name,
                    state: file.state,
                    idAttachment: file.idAttachment,
                    stt: file.stt,
                    idInFileServer: file.idInFileServer,
                    signedResponse: x
                }
            })); // ký (nhét chữ ký vào ảnh cần ký)   
    }

    getBase64FileService(signFile: any): Observable<any> {
        if (signFile.idInFileServer && !signFile.base64) {
            return this._doanhNghiepService.base64FileService(signFile.idInFileServer).pipe(map(res => ({
                ...signFile,
                base64: res.data
            })));
        } else {
            return of(signFile);
        }
    }
}