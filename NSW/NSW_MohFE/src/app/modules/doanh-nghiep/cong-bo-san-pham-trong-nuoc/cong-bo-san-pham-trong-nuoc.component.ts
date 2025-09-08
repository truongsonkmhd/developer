import { ChangeDetectionStrategy, Component, ViewChild } from '@angular/core';
import {
    FormGroup,
    FormBuilder,
    Validators,
    ReactiveFormsModule,
} from '@angular/forms';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { PopupChonTuKhoComponent } from 'app/modules/admin/quan-ly-kho-luu-tru/popup-chon-tu-kho/popup-chon-tu-kho.component';
import { QuanLyKhoLuuTruService } from 'app/modules/admin/quan-ly-kho-luu-tru/quan-ly-kho-luu-tru.service';
import { takeUntil } from 'rxjs';
import { DoanhNghiepService } from '../doanh-nghiep.service';
import { KetQuaComponent } from '../ket-qua/ket-qua.component';
import { CommonModule } from '@angular/common';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { ShareModule } from 'app/core/share.module';
import { ViewCongBoSanPhamComponent } from '../view-cong-bo-san-pham/view-cong-bo-san-pham.component';
import { LoaiThuTuc } from 'app/models/Document.Model';
import { CongBoSanPhamComponent } from '../cong-bo-san-pham/cong-bo-san-pham.component';
import { YeuCauBoSungComponent } from '../yeu-cau-bo-sung/yeu-cau-bo-sung.component';
import { YeuCauKhacPhucComponent } from '../yeu-cau-khac-phuc/yeu-cau-khac-phuc.component';
import { capitalize } from 'lodash';

@Component({
    selector: 'app-san-pham-trong-nuoc',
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
        MatTooltipModule,
        MatDialogModule,
        ViewCongBoSanPhamComponent,
        KetQuaComponent,
        CongBoSanPhamComponent,
        YeuCauBoSungComponent,
        YeuCauKhacPhucComponent,
    ],
    templateUrl: './cong-bo-san-pham-trong-nuoc.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CongBoSanPhamTrongNuocComponent extends BaseComponent {
    @ViewChild('childRef') childComponent!: KetQuaComponent;
    @ViewChild('childRef2') childComponent2!: YeuCauBoSungComponent;
    @ViewChild('childRef3') childComponent3!: YeuCauKhacPhucComponent;

    currentView: 'info' | 'result' | 'supplement' | 'remedy' = 'info';
    editItem: any = {};
    isDataLoaded = false;
    status: any = {};
    day: number | null = null;
    month: number | null = null;
    year: number | null = null;
    m_editItem: any = {};
    displayedColumns: string[] = ['title', 'upload', 'select'];

    isCurrentSave: boolean = false;

    documents = [
        {
            id: '01_1',
            title: 'Bản công bố sản phẩm được quy định tại Mẫu số 02 Phụ lục I ban hành kèm theo Nghị định số 15/2018/NĐ-CP',
            required: true,
        },
        {
            id: '01_2',
            title: 'Phiếu kết quả kiểm nghiệm an toàn thực phẩm của sản phẩm trong thời hạn 12 tháng tính đến ngày nộp hồ sơ được cấp bởi phòng kiểm nghiệm được chỉ định hoặc phòng kiểm nghiệm được công nhận phù hợp ISO 17025 (gồm các chỉ tiêu an toàn do Bộ Y tế ban hành theo nguyên tắc quản lý rủi ro hoặc quy định của quốc tế hoặc các chỉ tiêu an toàn theo các quy chuẩn, tiêu chuẩn tương ứng do tổ chức, cá nhân công bố trong trường hợp chưa có quy định của Bộ Y tế)',
            required: true,
        },
        {
            id: '01_3',
            title: 'Bằng chứng khoa học chứng minh công dụng của sản phẩm hoặc của thành phần tạo nên công dụng đã công bố (bản chính hoặc bản sao có xác nhận của tổ chức, cá nhân). Khi sử dụng bằng chứng khoa học về công dụng thành phần của sản phẩm để làm công dụng của sản phẩm thì liều sử dụng hàng ngày của sản phẩm tối thiểu phải lớn hơn hoặc bằng 15% lượng sử dụng thành phần đã có nêu trong tài liệu',
            required: true,
        },
        {
            id: '01_4',
            title: 'Giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm đạt yêu cầu Thực hành sản xuất tốt (GMP) hoặc chứng nhận tương đương trong trường hợp sản phẩm nhập khẩu là thực phẩm bảo vệ sức khỏe áp dụng từ ngày 01 tháng 7 năm 2019 (bản có xác nhận của tổ chức, cá nhân). Các tài liệu trong hồ sơ đăng ký bản công bố sản phẩm phải được thể hiện bằng tiếng Việt; trường hợp có tài liệu bằng tiếng nước ngoài thì phải được dịch sang tiếng Việt và được công chứng. Tài liệu phải còn hiệu lực tại thời điểm nộp hồ sơ và đăng ký bản công bố sản phẩm',
            required: true,
        },
        {
            id: '01_5',
            title: 'Các giấy tờ khác (nếu có)',
            required: false,
        },
    ];
    isViewButtonResult: boolean = false;
    isViewResult: boolean = false;
    isEdit: boolean = true;
    isCreate: boolean = true;
    constructor(
        private _fb: FormBuilder,
        private _doanhNghiepService: DoanhNghiepService,
        private _service: QuanLyKhoLuuTruService,
        private _dialog: MatDialog
    ) {
        super();
        this.day = new Date().getDate();
        this.month = new Date().getMonth() + 1;
        this.year = new Date().getFullYear();
    }
    ngOnInit(): void {
        this._route.paramMap.subscribe((params) => {
            const id = params.get('id');
            if (!id) {
                this.isCreate = true;

                return;
            }
            this.isCreate = false;
            this.isEdit = false;
            this._doanhNghiepService
                .getDocumentById(id, LoaiThuTuc.THUTUC1)
                .pipe(takeUntil(this._unsubscribeAll))
                .subscribe((data) => {
                    if (!data) return;
                    this.editItem = data.data;
                    if (this.editItem.document.isCompleted) {
                        this.isViewButtonResult = true;
                    }

                    const date = new Date(this.editItem?.document?.signDate);
                    this.day = date.getDate();
                    this.month = date.getMonth() + 1;
                    this.year = date.getFullYear();

                    this.status = this.editItem?.document?.status;
                    if (this.editItem?.document?.docAttachmentLists) {
                        this.editItem.document.docAttachmentLists =
                            this.editItem.document.docAttachmentLists.sort(
                                (a, b) => {
                                    return a.stt - b.stt;
                                }
                            );
                    }
                    if (
                        this.editItem?.detailData?.documentDetailAttachmentsDto
                    ) {
                        this.editItem.detailData.documentDetailAttachmentsDto =
                            this.editItem.detailData.documentDetailAttachmentsDto.sort(
                                (a, b) => {
                                    return a.stt - b.stt;
                                }
                            );
                    }
                    //Datpt: hiển thị ảnh chữ ký
                    if (this.editItem.document?.signatureIdInFileServer) {
                        this._doanhNghiepService
                            .base64FileService(
                                this.editItem.document.signatureIdInFileServer
                            )
                            .subscribe((res: any) => {
                                this.editItem.document.signatureFileBase64Content =
                                    res?.data;
                                this.changeDetectorRef.detectChanges();
                            });
                    }
                    this.changeDetectorRef.detectChanges();
                });

            const status = localStorage.getItem('statusDocumentForView'); // Lấy ra chuỗi từ localStorage

            switch (status) {
                case 'isInfo':
                    this.currentView = 'info';
                    setTimeout(() => this.childComponent?.reloadData());
                    break;

                case 'isRemedy':
                    this.currentView = 'remedy';
                    setTimeout(() => this.childComponent3?.reloadData1(id));
                    break;

                case 'isSupplement':
                    this.currentView = 'supplement';
                    setTimeout(() => this.childComponent2?.reloadData1(id));
                    break;

                default:
                    // Trường hợp không khớp
                    this.currentView = 'info';
                    setTimeout(() => this.childComponent?.reloadData());
                    break;
            }
        });
    }

    goBack() {
        this._router.navigate([`/doanh-nghiep/danh-sach-thu-tuc`]);
    }

    isButtonEnabled(): boolean {
        if (!this.status || Object.keys(this.status).length === 0) return true;
        return ['WAITING_FOR_APPROVE', 'REQUEST_MODIFICATION'].includes(
            this.status.code
        );
    }

    clickToLoadResult() {
        this.childComponent?.reloadData();
    }

    clickToLoadSupplementReq() {
        this.childComponent2?.reloadData();
    }
    clickToLoadRemedyReq() {
        this.childComponent3?.reloadData();
    }

    receiveDataSend(data: any) {
        this.m_editItem = data;
        this._doanhNghiepService
            .btnSend(this.m_editItem, LoaiThuTuc.THUTUC1)
            .pipe()
            .subscribe({
                next: () => {
                    this._toast.success(
                        capitalize(this._translocoService.translate('send')) +
                            ' ' +
                            this._translocoService.translate('success')
                    );
                    this.goBack();
                },
                error: () => {
                    this._toast.error(
                        capitalize(this._translocoService.translate('send')) +
                            ' ' +
                            this._translocoService.translate('fail')
                    );
                    this.goBack();
                },
            });
    }
    receiveDataSave(data: any) {
        this.m_editItem = data;

        this._doanhNghiepService
            .btnSave(this.m_editItem, LoaiThuTuc.THUTUC1)
            .pipe()
            .subscribe({
                next: () => {
                    this._toast.success(
                        capitalize(this._translocoService.translate('save')) +
                            ' ' +
                            this._translocoService.translate('success')
                    );
                    this.goBack();
                },
                error: () => {
                    this._toast.error(
                        capitalize(this._translocoService.translate('save')) +
                            ' ' +
                            this._translocoService.translate('fail')
                    );
                    this.goBack();
                },
            });
    }
}
