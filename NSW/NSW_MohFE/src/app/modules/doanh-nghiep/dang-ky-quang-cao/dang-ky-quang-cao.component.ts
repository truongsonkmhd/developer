import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    SimpleChanges,
    ViewChild,
} from '@angular/core';
import {
    FormBuilder,
    FormControl,
    FormsModule,
    UntypedFormGroup,
    Validators,
} from '@angular/forms';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { LoaiThuTuc } from 'app/models/Document.Model';
import { SelectDataState } from 'app/models/Select.model';
import { FilesKySo } from 'app/models/Storage.Model';
import { PopupChonTuKhoComponent } from 'app/modules/admin/quan-ly-kho-luu-tru/popup-chon-tu-kho/popup-chon-tu-kho.component';
import { QuanLyKhoLuuTruService } from 'app/modules/admin/quan-ly-kho-luu-tru/quan-ly-kho-luu-tru.service';
import { BYTService } from 'app/services/byt.service';
import { takeUntil } from 'rxjs';
import { DoanhNghiepService } from '../doanh-nghiep.service';
import { KetQuaComponent } from '../ket-qua/ket-qua.component';
import { KySoComponent } from '../ky-so/ky-so.component';
import { ViewDangKyQuangCaoComponent } from '../view-dang-ky-quang-cao/view-dang-ky-quang-cao.component';
import { SanPhamQuangCaoComponent } from './san-pham-quang-cao/san-pham-quang-cao.component';
import { ChonChuKyComponent } from '../thong-tin-doanh-nghiep/chon-chu-ky/chon-chu-ky.component';
import { YeuCauBoSungComponent } from '../yeu-cau-bo-sung/yeu-cau-bo-sung.component';
import { YeuCauKhacPhucComponent } from '../yeu-cau-khac-phuc/yeu-cau-khac-phuc.component';
import { capitalize } from 'lodash';

@Component({
    selector: 'app-dang-ky-quang-cao',
    standalone: true,
    imports: [
        ShareModule,
        CommonModule,
        MatTableModule,
        MatDatepickerModule,
        MatDialogModule,
        MatNativeDateModule,
        ViewDangKyQuangCaoComponent,
        KetQuaComponent,
        MatSelectModule,
        FormsModule,
        MatProgressSpinnerModule,
        YeuCauBoSungComponent,
        YeuCauKhacPhucComponent,
    ],
    templateUrl: './dang-ky-quang-cao.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DangKyQuangCaoComponent extends BaseComponent {
    @ViewChild('childRef') childComponent!: KetQuaComponent;
    @ViewChild('childRef2') childComponent2!: YeuCauBoSungComponent;
    @ViewChild('childRef3') childComponent3!: YeuCauKhacPhucComponent;

    currentView: 'info' | 'result' | 'supplement' | 'remedy' = 'info';
    form: UntypedFormGroup;
    displayColumn: string[] = [
        'stt',
        'productName',
        'cerCodeOfProdDeclaration',
        'cerDateOfProdDeclaration',
        'thaotac',
    ];
    dataSource: any[] = [];
    displayedColumns: string[] = ['title', 'upload', 'select'];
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
    editItem: any = {};
    isEdit: boolean = false;
    isCreate: boolean = true;
    isViewButtonResult: boolean = false;
    sign_place = new FormControl('', Validators.required);

    selectedFiles: { [key: string]: File[] | null } = {};
    selectedUploadedFileInfos: {
        [key: string]: any[];
    } = {};
    base64Files: { [key: string]: string[] | null } = {};
    filesToReplace: any[] = [];
    replaceLoading: { [key: string]: boolean } = {};

    day: number = new Date().getDate();
    month: number = new Date().getMonth() + 1;
    year: number = new Date().getFullYear();
    loaiThuTuc = LoaiThuTuc;
    soKyHieu = new FormControl('', Validators.required);
    isViewResult: boolean = false;

    fileKySo: FilesKySo[] = [];

    provinceState: SelectDataState = {
        allList: [],
        filteredList: [],
        searchTerm: new FormControl(''),
        loading: false,
    };

    wardState: SelectDataState = {
        allList: [],
        filteredList: [],
        searchTerm: new FormControl(''),
        loading: false,
    };

    signatureImg: string | null = null;
    base64Signature: string | null = null;
    signatureWidth: number = 0;
    signatureHeight: number = 0;
    constructor(
        private _fb: FormBuilder,
        private _service: QuanLyKhoLuuTruService,
        private _dialog: MatDialog,
        private _doanhNghiepService: DoanhNghiepService,
        private _fuseConfirmService: FuseConfirmationService,
        private bytService: BYTService
    ) {
        super();
        this.form = this._fb.group({
            organizationName: ['', Validators.required],
            address: ['', Validators.required],
            phone: ['', Validators.required],
            businessCode: ['', Validators.required],
            fax: [''],
            documentOther: [''],
            isCommitted: [true, Validators.required],
            signer: [''],
            signerPosition: [''],
            sign_date: [null],
            signPlace: [''],
            province: ['', Validators.required],
            ward: ['', Validators.required],
        });
    }
    ngOnChanges(changes: SimpleChanges): void {
        //Called before any other lifecycle hook. Use it to inject dependencies, but avoid any serious work here.
        //Add '${implements OnChanges}' to the class.
        console.log('editItem: ', changes);
        if (changes.editItem) {
            this.setValueFromForm();
        }
    }
    ngOnInit(): void {
        this.getProvinceApi(this.provinceState, 'province');
        this.loadWard('province', this.wardState, 'ward');
        this._route.paramMap.subscribe((params) => {
            const id = params.get('id');
            if (!id) {
                this.isEdit = true;
                this.isCreate = true;
                return;
            }
            this.isEdit = false;
            this.isCreate = false;
            this._doanhNghiepService
                .getDocumentById(id, LoaiThuTuc.QUANGCAO)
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
                    this.setValueFromForm();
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

        const tokenPayload = this.bytService.decodeAccessToken();
        const username = tokenPayload?.username;

        // Gọi API lấy thông tin doanh nghiệp
        if (username && Object.keys(this.editItem).length === 0) {
            this._doanhNghiepService
                .getInforByUsername(username)
                .pipe(takeUntil(this._unsubscribeAll))
                .subscribe({
                    next: (res: any) => {
                        const data = res?.data;
                        // Patch dữ liệu vào form
                        this.form.patchValue({
                            organizationName: data?.fullName || '',
                            mail: data?.email || '',
                            phone: data?.phoneNumber || '',
                        });
                    },
                    error: (err) => {
                        console.error(
                            'Lấy thông tin doanh nghiệp thất bại',
                            err
                        );
                    },
                });
        }
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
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
    setValueFromForm() {
        this.form.patchValue({
            organizationName: this.editItem?.document?.companyName,
            address: this.editItem?.document?.address,
            province: this.editItem?.document?.province ?? null,
            ward: this.editItem?.document?.ward ?? null,
            phone: this.editItem?.document?.companyPhoneNumber,
            fax: this.editItem?.document?.companyFax,
            signerPosition: this.editItem?.document?.signerPosition,
            sign_date: this.editItem?.document?.sign_date,
            signer: this.editItem?.document?.signer,
            businessCode: this.editItem?.document?.companyCode,
            mediaMkt: this.editItem?.detailData?.advertisingMedia,
            documentOther: this.editItem?.detailData?.nameDocuments,
            isCommitted: true,
        });
        this.sign_place.setValue(this.editItem?.document?.signPlace);
        this.soKyHieu.setValue(this.editItem?.document?.companyNameSymbol);
        this.dataSource = this.editItem?.detailData?.advertisingProducts;
        if (this.editItem?.document?.docAttachmentLists) {
            this.editItem.document.docAttachmentLists =
                this.editItem.document.docAttachmentLists.sort((a, b) => {
                    return a.stt - b.stt;
                });
        }
        if (this.editItem.document?.docAttachmentLists) {
            this.editItem.document?.docAttachmentLists.forEach(
                (attachment: any) => {
                    const typeCode = attachment.docAttachmentTypeCode;

                    const fileKySo: FilesKySo = {
                        docId: typeCode,
                        name: attachment.fileName,
                        state: true,
                        type: attachment.extension,
                        idInFileServer: attachment.idInFileServer,
                        base64: null,
                        idAttachment: attachment.id,
                        stt: attachment.stt,
                    };

                    //chỉ nhận file pdf để ký
                    const isPdf =
                        fileKySo.name.toLowerCase().endsWith('.pdf') &&
                        fileKySo.type === 'pdf';

                    if (isPdf) {
                        this.fileKySo.push(fileKySo);
                    }

                    if (!this.selectedUploadedFileInfos[typeCode]) {
                        this.selectedUploadedFileInfos[typeCode] = [];
                    }

                    this.selectedUploadedFileInfos[typeCode].push(attachment);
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
                    this.base64Signature = res?.data;
                    this.signatureImg = `data:image/png;base64,${res?.data}`;
                    this.signatureHeight = 170;
                    const img = new Image();
                    img.onload = () => {
                        this.signatureWidth = (img.width / img.height) * 170;
                    };
                });
        }
        this.changeDetectorRef.detectChanges();
    }

    triggerReplaceFile(fileInfo: any) {
        const fileInput = document.getElementById(
            `replaceFileInput-${fileInfo.id}-${fileInfo.stt}`
        ) as HTMLInputElement;
        fileInput?.click();
    }

    onReplaceFileChange(event: Event, fileInfo: any) {
        const input = event.target as HTMLInputElement;
        if (input.files && input.files.length > 0) {
            const newFile = input.files[0];
            const fileName = newFile.name;
            const extension = fileName.split('.').pop() || '';
            const reader = new FileReader();
            let base64Content;
            const loadingKey = `${fileInfo.docAttachmentTypeCode}-${fileInfo.id}-${fileInfo.stt}`;
            this.replaceLoading[loadingKey] = true;
            const existingIndex = this.fileKySo.findIndex(
                (f) =>
                    f.name === fileInfo.fileName &&
                    f.docId === fileInfo.docAttachmentTypeCode
            );
            reader.onload = () => {
                const result = reader.result as string;
                base64Content = result.split(',')[1];

                const replacedFile = {
                    id: fileInfo.id,
                    fileName,
                    extension,
                    stt: fileInfo.stt,
                    fileBase64Content: base64Content,
                    idInFileServer: fileInfo.idInFileServer,
                    link: null,
                    docAttachmentTypeName: fileInfo.docAttachmentTypeName,
                    docAttachmentTypeCode: fileInfo.docAttachmentTypeCode,
                    document: null,
                };

                this.filesToReplace.push(replacedFile);

                //đổi file ký số
                const fileKySo: FilesKySo = {
                    docId: fileInfo.docAttachmentTypeCode,
                    name: fileName,
                    state: false,
                    type: newFile.type,
                    idInFileServer: fileInfo.idInFileServer,
                    base64: base64Content,
                    idAttachment: fileInfo.id,
                    stt: fileInfo.stt,
                };

                const list =
                    this.selectedUploadedFileInfos[
                        fileInfo.docAttachmentTypeCode
                    ];
                if (list) {
                    const index = list.findIndex(
                        (f) => f.id === fileInfo.id && f.stt === fileInfo.stt
                    );

                    //thay thế file ký số theo index
                    const isPdf =
                        fileKySo.name.toLowerCase().endsWith('.pdf') &&
                        (fileKySo.type === 'application/pdf' ||
                            fileKySo.type === '');

                    if (index !== -1) {
                        list[index] = replacedFile;
                    }

                    if (isPdf) {
                        if (existingIndex !== -1) {
                            this.fileKySo[existingIndex] = fileKySo;
                        } else {
                            this.fileKySo.push(fileKySo);
                        }
                    }
                }
                this.replaceLoading[loadingKey] = false;
                this.changeDetectorRef.detectChanges();
            };
            reader.onerror = () => {
                console.error('Error reading file');
                this.replaceLoading[loadingKey] = false;
                this.changeDetectorRef.detectChanges();
            };
            reader.readAsDataURL(newFile);
        }
    }
    triggerFileInput(docId: number): void {
        const fileInput = document.getElementById(
            `fileInput-${docId}`
        ) as HTMLInputElement;
        if (fileInput) {
            fileInput.click();
        }
    }
    onFileSelected(event: Event, docId: string): void {
        const input = event.target as HTMLInputElement;
        if (input.files && input.files.length > 0) {
            if (!this.selectedFiles[docId]) {
                this.selectedFiles[docId] = [];
                this.base64Files[docId] = [];
            }
            Array.from(input.files).forEach((file) => {
                const isDuplicate = this.selectedFiles[docId]?.some(
                    (f) => f.name === file.name && f.size === file.size
                );
                if (!isDuplicate) {
                    this.selectedFiles[docId].push(file);
                    const existingIndex = this.fileKySo.findIndex(
                        (f) => f.name === file.name && f.docId === docId
                    );
                    const reader = new FileReader();
                    reader.onload = () => {
                        const result = reader.result as string;
                        const base64Content = result.split(',')[1];
                        this.base64Files[docId].push(base64Content);

                        const fileKySo: FilesKySo = {
                            docId,
                            name: file.name,
                            state: false,
                            type: file.type,
                            idInFileServer: null,
                            base64: base64Content,
                            idAttachment: null,
                            stt: null,
                        };

                        const isPdf =
                            fileKySo.name.toLowerCase().endsWith('.pdf') &&
                            (fileKySo.type === 'application/pdf' ||
                                fileKySo.type === '');

                        if (isPdf) {
                            if (existingIndex !== -1) {
                                this.fileKySo[existingIndex] = fileKySo;
                            } else {
                                this.fileKySo.push(fileKySo);
                            }
                        }
                    };
                    reader.readAsDataURL(file);
                }
            });
        }
        const fileInput = document.getElementById(
            `fileInput-${docId}`
        ) as HTMLInputElement;
        fileInput.value = '';
    }

    removeFile(docId: string, index: number): void {
        if (this.selectedFiles[docId]) {
            const removedFile = this.selectedFiles[docId][index];
            const confirmDialog = this._fuseConfirmService.open({
                title: this._translocoService.translate('banCoChacChan'),
                message:
                    this._translocoService.translate('delete') +
                    ' ' +
                    removedFile.name,
            });
            confirmDialog.afterClosed().subscribe((res) => {
                if (res) {
                    this.selectedFiles[docId]?.splice(index, 1);

                    // Nếu có base64 lưu song song thì cũng xoá
                    this.base64Files[docId]?.splice(index, 1);
                    this.fileKySo = this.fileKySo.filter(
                        (f) =>
                            !(f.docId === docId && f.name === removedFile.name)
                    );

                    // Nếu sau khi xoá không còn file nào thì set về null
                    if (this.selectedFiles[docId]?.length === 0) {
                        this.selectedFiles[docId] = null;
                        this.base64Files[docId] = null;
                    }
                    this.changeDetectorRef.markForCheck();
                }
            });
        }
    }
    btnThemSanPham(stt: any = null, item: any = null) {
        if (stt == null) {
            console.log('data source: ', this.dataSource);
            stt = this.dataSource.length + 1;
        }
        const dialogRef = this._dialog.open(SanPhamQuangCaoComponent, {
            width: '40vw',
            data: {
                stt: stt,
                item: item,
            },
        });
        dialogRef.afterClosed().subscribe((res) => {
            if (res) {
                if (item) {
                    this.dataSource[stt] = res;
                } else {
                    this.dataSource = [...this.dataSource, res];
                }
                this.dataSource = [...this.dataSource];
                this.changeDetectorRef.markForCheck();
            }
        });
    }
    btnDeleteSanPham(index: number) {
        this.dataSource.splice(index, 1);
        this.dataSource = [...this.dataSource];
        this.changeDetectorRef.markForCheck();
    }
    btnClickFromStorage(docId: string) {
        this._service.searchStorage(
            { pageIndex: 0, pageSize: 10, length: 10 },
            ''
        );
        const _dialogRef = this._dialog.open(PopupChonTuKhoComponent, {
            width: '40vw',
        });
        _dialogRef.afterClosed().subscribe((res) => {
            if (res) {
                // Convert base64 -> Blob -> File
                const byteCharacters = atob(res.base64);
                const byteNumbers = new Array(byteCharacters.length);
                for (let i = 0; i < byteCharacters.length; i++) {
                    byteNumbers[i] = byteCharacters.charCodeAt(i);
                }
                const byteArray = new Uint8Array(byteNumbers);
                const blob = new Blob([byteArray], {
                    type: res.file.mimeType || 'application/octet-stream',
                });

                const file = new File(
                    [blob],
                    res.file.originalFileName || res.file.fileName,
                    { type: blob.type }
                );

                // Giống onFileSelected
                if (!this.selectedFiles[docId]) {
                    this.selectedFiles[docId] = [];
                    this.base64Files[docId] = [];
                }

                this.selectedFiles[docId].push(file);
                this.base64Files[docId].push(res.base64);

                // Nếu là PDF thì thêm vào danh sách ký số
                const isPdf =
                    file.name.toLowerCase().endsWith('.pdf') &&
                    file.type === 'application/pdf';
                if (isPdf) {
                    this.fileKySo.push({
                        docId,
                        name: file.name,
                        state: false,
                        type: file.type,
                        idInFileServer: res.file.idFileServer,
                        base64: res.base64,
                        idAttachment: null,
                        stt: null,
                    });
                }

                this.changeDetectorRef.markForCheck();
            }
        });
    }
    private buildProductAnnouncementDto(): any {
        const docAttachmentLists = Object.keys(this.selectedFiles).flatMap(
            (docId) => {
                const files = this.selectedFiles[docId];
                return files.map((file, index) => {
                    const fileName = file.name;
                    const extension = fileName.split('.').pop() || '';
                    return {
                        id: null,
                        fileName,
                        extension,
                        stt: null,
                        fileBase64Content:
                            this.base64Files?.[docId]?.[index] ?? null,
                        idInFileServer: null,
                        link: null,
                        docAttachmentTypeName: this.documents[docId]?.title,
                        docAttachmentTypeCode: docId,
                        document: null,
                    };
                });
            }
        );

        return {
            detailData: {
                id: this.editItem.detailData?.id,
                advertisingMedia: this.form.get('mediaMkt')?.value,
                nameDocuments: this.form.get('documentOther')?.value,
                advertisingProducts: this.dataSource,
            },
            document: {
                id: this.editItem?.document?.id,
                companyPhoneNumber: this.form.get('phone')?.value,
                companyName: this.form.get('organizationName')?.value,
                companyCode: this.form.get('businessCode')?.value,
                companyFax: this.form.get('fax')?.value,
                address: this.form.get('address')?.value,
                province: this.form.get('province')?.value,
                ward: this.form.get('ward')?.value,
                signer: this.form.get('signer')?.value,
                signPlace: this.sign_place.value,
                signerPosition: this.form.get('signerPosition')?.value,
                sign_date: null,
                companyNameSymbol: this.soKyHieu.value,
                nswCode: this.editItem?.document?.nswCode,
                status: null,
                tenThuTuc: null,
                loaiThuTuc: null,
                processDeadlineTime: null,
                lastModifiedTime: null,
                receiveTime: null,
                histories: null,
                docAttachmentLists: docAttachmentLists,

                signatureIdInFileServer:
                    this.editItem?.document?.signatureIdInFileServer,
                signatureFileBase64Content: this.base64Signature,
            },
        };
    }
    submitted = false;
    btnSave() {
        this.submitted = true;
        // đánh dấu tất cả các field để hiện lỗi validation
        this.sign_place.markAsTouched();
        this.soKyHieu.markAsTouched();
        this.form.markAllAsTouched();

        // 1. Kiểm tra form có hợp lệ không
        if (this.form.invalid) {
            this._toast.warning('Vui lòng điền đầy đủ thông tin', {
                duration: 4000,
                position: 'top-center',
                className: 'toast-large',
            });
            return;
        }

        if (this.form.invalid || this.dataSource.length === 0) {
            this._toast.warning('Vui lòng điền đầy đủ thông tin', {
                duration: 4000,
            });
            return;
        }

        // 2. Kiểm tra tài liệu bắt buộc
        const missingDocs = this.documents.filter(
            (d) =>
                d.required &&
                (!this.selectedFiles[d.id] ||
                    this.selectedFiles[d.id].length === 0)
        );
        if (missingDocs.length > 0) {
            this._toast.warning('Vui lòng tải lên đầy đủ các file bắt buộc.', {
                duration: 4000,
                position: 'top-center',
                className: 'toast-large',
            });
            return;
        }

        // 3. Build DTO
        const dto = this.buildProductAnnouncementDto();
        if (this.filesToReplace.length > 0) {
            this.filesToReplace.forEach((file) => {
                dto.document.docAttachmentLists.push(file);
            });
        }

        // 4. Gọi API lưu
        this._api.postEntity(
            this._api.saveDocumment(this.loaiThuTuc.QUANGCAO),
            dto,
            (res) => {
                this._toast.success(
                    capitalize(this._translocoService.translate('save')) +
                        ' ' +
                        this._translocoService.translate('success')
                );
                this.goBack();
            },
            () => {
                this._toast.error(
                    capitalize(this._translocoService.translate('save')) +
                        ' ' +
                        this._translocoService.translate('fail')
                );
                this.goBack();
            }
        );
    }

    btnSend() {
        this.sign_place.markAsTouched();
        this.soKyHieu.markAsTouched();
        // đánh dấu tất cả các field để hiện lỗi validation
        this.form.markAllAsTouched();

        // 1. Kiểm tra form có hợp lệ không
        if (this.form.invalid) {
            this._toast.warning('Vui lòng điền đầy đủ thông tin', {
                duration: 4000,
                position: 'top-center',
                className: 'toast-large',
            });
            return;
        }

        // 2. Kiểm tra tài liệu bắt buộc
        const missingDocs = this.documents.filter(
            (d) =>
                d.required &&
                (!this.selectedFiles[d.id] ||
                    this.selectedFiles[d.id].length === 0)
        );
        if (missingDocs.length > 0) {
            this._toast.warning('Vui lòng tải lên đầy đủ các file bắt buộc.', {
                duration: 4000,
                position: 'top-center',
                className: 'toast-large',
            });
            return;
        }

        const dto = this.buildProductAnnouncementDto();
        if (this.filesToReplace.length > 0) {
            this.filesToReplace.forEach((file) => {
                dto.document.docAttachmentLists.push(file);
            });
        }
        this._api.postEntity(
            this._api.sendDocument(this.loaiThuTuc.QUANGCAO),
            dto,
            (res) => {
                this._toast.success(
                    capitalize(this._translocoService.translate('send')) +
                        ' ' +
                        this._translocoService.translate('success')
                );
                this.goBack();
            },
            () => {
                this._toast.error(
                    capitalize(this._translocoService.translate('send')) +
                        ' ' +
                        this._translocoService.translate('fail')
                );
                this.goBack();
            }
        );
    }
    goBack() {
        this._router.navigate([`/doanh-nghiep/danh-sach-thu-tuc`]);
    }

    compareById(o1: any, o2: any) {
        return o1 && o2 && o1.id === o2.id;
    }

    getProvinceApi(state: SelectDataState, controlName: string) {
        state.loading = true;
        this._doanhNghiepService.getCatProvince().subscribe({
            next: (res: any) => {
                state.allList = res.data || [];
                state.filteredList = [...state.allList]; // ban đầu hiển thị full
                //patch value sau khi load xong danh sách
                this.form
                    .get(controlName)
                    ?.setValue(this.editItem?.document?.[controlName]);
                state.loading = false;
            },
            error: () => {
                state.allList = [];
                state.filteredList = [];
                state.loading = false;
            },
        });
    }

    getWardApi(
        provinceControlName: string,
        state: SelectDataState,
        controlName: string
    ) {
        const selectedProvinceId =
            this.form.get(provinceControlName)?.value?.id;
        if (!selectedProvinceId) {
            state.allList = [];
            state.filteredList = [];
            return;
        }

        state.loading = true;
        this._doanhNghiepService.getCatWard(selectedProvinceId).subscribe({
            next: (res: any) => {
                state.allList = res.data || [];
                state.filteredList = [...state.allList];
                //patch value sau khi load xong danh sách
                this.form
                    .get(controlName)
                    ?.setValue(this.editItem?.document?.[controlName]);
                state.loading = false;
            },
            error: () => {
                state.allList = [];
                state.filteredList = [];
                state.loading = false;
            },
        });
    }

    loadWard(
        provinceControlName: string,
        state: SelectDataState,
        wardControlName: string
    ) {
        this.form
            .get(provinceControlName)
            ?.valueChanges.subscribe((provinceId) => {
                if (provinceId) {
                    this.getWardApi(
                        provinceControlName,
                        state,
                        wardControlName
                    );
                } else {
                    state.allList = [];
                    state.filteredList = [];
                }
                // Reset ward khi đổi province
                this.form.get(wardControlName)?.reset();
            });
    }

    filterSelectList(state: SelectDataState) {
        const term = state.searchTerm.value?.trim().toLowerCase() || '';
        if (!term) {
            state.filteredList = [...state.allList];
        } else {
            state.filteredList = state.allList.filter(
                (item) => item.name?.toLowerCase().includes(term) || false
            );
        }
    }

    clearSelect(controlName: string, state?: SelectDataState) {
        this.form.get(controlName)?.setValue(null);
        if (state) {
            state.filteredList = [];
        }
    }

    btnDelete(file) {
        if (!file) return;
        const confirmDialog = this._fuseConfirmService.open({
            title: this._translocoService.translate('banCoChacChan'),
            message:
                this._translocoService.translate('delete') +
                ' ' +
                file.fileName,
        });
        confirmDialog.afterClosed().subscribe((res) => {
            if (res) {
                this._doanhNghiepService
                    .deleteFile(file.idInFileServer)
                    .pipe(takeUntil(this._unsubscribeAll))
                    .subscribe((res) => {
                        if (res) {
                            this._toast.success(
                                this._translocoService.translate('success')
                            );

                            const docId = file.docAttachmentTypeCode;

                            //loại bỏ file đã xoá khỏi danh sách ký số
                            this.fileKySo = this.fileKySo.filter(
                                (f) =>
                                    !(f.docId === docId && f.name === file.name)
                            );

                            this.selectedUploadedFileInfos[docId] =
                                this.selectedUploadedFileInfos[docId].filter(
                                    (f) => f.id !== file.id
                                );
                        }
                    });
            }
        });
    }

    dialogKySo() {
        const _dialogRef = this._dialog.open(KySoComponent, {
            width: '40vw',
            data: this.fileKySo,
        });
        _dialogRef.afterClosed().subscribe((res) => {
            if (res) {
                console.log('res', res);
                res.forEach((signedData) => {
                    console.log('singed data', signedData.id);
                    if (signedData.state) {
                        const replacedFile = {
                            id: signedData.idAttachment,
                            fileName: signedData.filename,
                            extension:
                                signedData.filename.split('.').pop() || '',
                            stt: signedData.stt,
                            fileBase64Content:
                                signedData.signedResponse.FileDataSigned,
                            idInFileServer: signedData.idInFileServer,
                            link: null,
                            docAttachmentTypeName:
                                this.documents[signedData.id]?.title,
                            docAttachmentTypeCode: signedData.id,
                            document: null,
                        };
                        if (this.filesToReplace.length > 0) {
                            this.filesToReplace.forEach((ele, idx) => {
                                if (ele.name == signedData.filename) {
                                    this.filesToReplace[idx] = replacedFile;
                                } else {
                                    this.filesToReplace.push(replacedFile);
                                }
                            });
                        } else {
                            this.filesToReplace.push(replacedFile);
                        }
                        console.log('filesToReplace: ', this.filesToReplace);
                    } else {
                        this.selectedFiles[signedData.id].forEach(
                            (ele, idx) => {
                                if (ele.name == signedData.fileName) {
                                    this.base64Files[signedData.id][idx] =
                                        signedData.signedResponse.FileDataSigned;
                                }
                            }
                        );
                    }
                });
                this.changeDetectorRef.markForCheck();
            }
        });
    }

    dialogChonChuKy() {
        const dialog = this._dialog.open(ChonChuKyComponent, {
            width: '40vw',
        });
        dialog.afterClosed().subscribe((res) => {
            if (res) {
                this.form.patchValue({
                    signerPosition: res.signatureInfo?.signerPosition,
                    signer: res.signatureInfo?.signer,
                });
                this.base64Signature = res.base64;
                this.signatureWidth = res.signatureInfo.imageWidth;
                this.signatureHeight = res.signatureInfo.imageHeight;
                this.signatureImg = `data:image/${res.signatureInfo.extension};base64,${res.base64}`;
                this.changeDetectorRef.detectChanges();
            }
        });
    }
}
