import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import {
    ChangeDetectionStrategy,
    Component,
    Input,
    SimpleChanges,
} from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatDialog } from '@angular/material/dialog';
import { MatTableModule } from '@angular/material/table';
import { ViewPdfComponent } from 'app/common/view-pdf/view-pdf.component';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { DoanhNghiepService } from '../doanh-nghiep.service';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';

@Component({
    selector: 'app-view-dang-ky-quang-cao',
    standalone: true,
    imports: [ShareModule, MatTableModule, CommonModule, ReactiveFormsModule],
    templateUrl: './view-dang-ky-quang-cao.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ViewDangKyQuangCaoComponent extends BaseComponent {
    @Input() dataSource: any[] = [];
    displayColumn: string[] = [
        'stt',
        'productName',
        'cerCodeOfProdDeclaration',
        'cerDateOfProdDeclaration',
    ];
    displayedColumns: string[] = ['title', 'upload'];

    sign_place = new FormControl<string>('', { nonNullable: true, validators: [Validators.required] });

    day: string | null = null;
    month: string | null = null;
    year: string | null = null;


    documents = [
        {
            id: '03_1',
            title: 'Đơn đăng ký xác nhận nội dung quảng cáo theo Mẫu số 10 Phụ lục I ban hành kèm theo Nghị định số 15/2018/NĐ-CP ngày 2/2/2018 của Chính phủ quy định chi tiết thi hành một số điều của Luật an toàn thực phẩm;',
            required: true,
        },
        {
            id: '03_2',
            title: 'Giấy tiếp nhận đăng ký bản công bố sản phẩm và Bản công bố sản phẩm đã được cơ quan có thẩm quyền xác nhận hoặc Giấy tiếp nhận bản công bố hợp quy/Giấy xác nhận công bố phù hợp quy định an toàn thực phẩm còn hiệu lực (bản sao có xác nhận của tổ chức, cá nhân);',
            required: true,
        },
        {
            id: '03_3',
            title: 'Mẫu nhãn sản phẩm (bản có xác nhận của tổ chức, cá nhân) ',
            required: true,
        },
        {
            id: '03_4',
            title: 'Đối với quảng cáo trên báo nói, báo hình thì phải có kịch bản dự kiến quảng cáo và nội dung dự kiến quảng cáo ghi trong đĩa hình, đĩa âm thanh; đối với quảng cáo trên các phương tiện khác thì phải có ma két (mẫu nội dung) dự kiến quảng cáo (bản có xác nhận của tổ chức, cá nhân)',
            required: true,
        },
        {
            id: '03_5',
            title: 'Đối với nội dung quảng cáo ngoài công dụng, tính năng của sản phẩm ghi trong bản công bố sản phẩm thì phải có tài liệu khoa học chứng minh (bản sao có xác nhận của tổ chức, cá nhân); Các tài liệu trong hồ sơ đăng ký xác nhận nội dung quảng cáo phải được thể hiện bằng tiếng Việt; trường hợp có tài liệu bằng tiếng nước ngoài thì phải được dịch sang tiếng Việt và được công chứng. Đối với nội dung quảng cáo ngoài công dụng, tính năng của sản phẩm ghi trong bản công bố sản phẩm thì phải có tài liệu khoa học chứng minh (bản sao có xác nhận của tổ chức, cá nhân); Các tài liệu trong hồ sơ đăng ký xác nhận nội dung quảng cáo phải được thể hiện bằng tiếng Việt; trường hợp có tài liệu bằng tiếng nước ngoài thì phải được dịch sang tiếng Việt và được công chứng',
            required: false,
        },
        {
            id: '03_6',
            title: 'Các giấy tờ khác (nếu có)',
            required: false,
        },
    ];
    @Input() editItem: any = {};
    imageExtensions = ['jpg', 'jpeg', 'png', 'pdf'];

    signatureImg: SafeUrl | null = null;
    base64Signature: string | null = null;
    signatureWidth: number = 0;
    signatureHeight: number = 0;
    constructor(private _dialog: MatDialog, private _http: HttpClient, private _doanhNghiepService: DoanhNghiepService, private sanitizer: DomSanitizer,) {
        super();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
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
            this.editItem = changes.editItem.currentValue;

            // set giá trị nơi ký
            const place = this.editItem?.document?.signPlace ?? '';
            this.sign_place.setValue(place);

            console.log('sign_place', this.sign_place.value)


            // nếu có ngày ký trong dữ liệu thì tách ra luôn (ưu tiên signDate nếu có)
            const raw = this.editItem?.document?.signDate || this.editItem?.document?.sign_date;
            if (raw) {
                const d = new Date(raw);
                if (!isNaN(d.getTime())) {
                    this.day = String(d.getDate()).padStart(2, '0');
                    this.month = String(d.getMonth() + 1).padStart(2, '0');
                    this.year = String(d.getFullYear());
                }
            }

            this.changeDetectorRef.markForCheck();
        }
    }

    ngOnInit(): void {
        // if (this.editItem.document?.signatureFileBase64Content) {
        //     this.base64Signature = this.editItem.document.signatureFileBase64Content;
        //     this.signatureImg = `data:image/png;base64,${this.editItem.document.signatureFileBase64Content}`;
        //     this.signatureHeight = 170;
        //     const img = new Image();
        //     img.onload = () => {
        //         this.signatureWidth = (img.width / img.height) * 170;
        //         this.changeDetectorRef.markForCheck();
        //     };
        // }

        // --- set mặc định ngày hiện tại (nếu bạn muốn để trống thì bỏ đoạn này) ---
        const d = new Date();
        this.day = String(d.getDate()).padStart(2, '0');
        this.month = String(d.getMonth() + 1).padStart(2, '0');
        this.year = String(d.getFullYear());
        this.changeDetectorRef.markForCheck();
    }
    clickToPreview(file: any) {
        if (this.imageExtensions.includes(file?.extension)) {
            this._api.getEntity(
                this._api.base64FileService(file?.idInFileServer),
                (res) => {
                    if (res) {
                        let _data: any = { imageUrl: res.data };
                        if (file?.extension == 'pdf') {
                            _data = {
                                base64Pdf: res.data,
                            };
                        }
                        this._dialog.open(ViewPdfComponent, {
                            width: '60vw',
                            data: _data,
                        });
                    }
                }
            );
        } else {
            //code download
            this._http
                .get(
                    this._api.downloadFile(file.idInFileServer, file.fileName),
                    {
                        responseType: 'blob',
                    }
                )
                .subscribe({
                    next: (blob: Blob) => {
                        const url = window.URL.createObjectURL(blob);
                        const a = document.createElement('a');
                        a.href = url;
                        a.download = file.fileName;
                        a.click();
                        window.URL.revokeObjectURL(url); // giải phóng bộ nhớ
                    },
                });
        }
    }
}
