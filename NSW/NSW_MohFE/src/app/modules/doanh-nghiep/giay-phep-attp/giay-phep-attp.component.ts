import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    ChangeDetectorRef,
    Component,
    ViewChild,
} from '@angular/core';
import {
    FormBuilder,
    FormControl,
    FormGroup,
    ReactiveFormsModule,
    Validators,
} from '@angular/forms';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatDialog } from '@angular/material/dialog';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { LoaiThuTuc } from 'app/models/Document.Model';
import { SelectDataState } from 'app/models/Select.model';
import { PopupChonTuKhoComponent } from 'app/modules/admin/quan-ly-kho-luu-tru/popup-chon-tu-kho/popup-chon-tu-kho.component';
import { QuanLyKhoLuuTruService } from 'app/modules/admin/quan-ly-kho-luu-tru/quan-ly-kho-luu-tru.service';
import { takeUntil } from 'rxjs';
import { DoanhNghiepService } from '../doanh-nghiep.service';
import { KetQuaComponent } from '../ket-qua/ket-qua.component';
import { ViewGiayPhepAttpComponent } from '../view-giay-phep-attp/view-giay-phep-attp.component';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { BYTService } from 'app/services/byt.service';
import { FilesKySo } from 'app/models/Storage.Model';
import { KySoComponent } from '../ky-so/ky-so.component';
import { YeuCauBoSungComponent } from '../yeu-cau-bo-sung/yeu-cau-bo-sung.component';
import { ChonChuKyComponent } from '../thong-tin-doanh-nghiep/chon-chu-ky/chon-chu-ky.component';
import { YeuCauKhacPhucComponent } from '../yeu-cau-khac-phuc/yeu-cau-khac-phuc.component';
import { capitalize } from 'lodash';
import { isThisSecond } from 'date-fns';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';

@Component({
    selector: 'app-giay-phep-attp',
    templateUrl: './giay-phep-attp.component.html',
    styleUrls: ['./giay-phep-attp.component.scss'],
    standalone: true,
    changeDetection: ChangeDetectionStrategy.OnPush,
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
        ViewGiayPhepAttpComponent,
        KetQuaComponent,
        MatProgressSpinnerModule,
        YeuCauBoSungComponent,
        YeuCauKhacPhucComponent,
    ],
})
export class GiayPhepAttpComponent extends BaseComponent {
    @ViewChild('childRef') childComponent!: KetQuaComponent;
    @ViewChild('childRef2') childComponent2!: YeuCauBoSungComponent;
    @ViewChild('childRef3') childComponent3!: YeuCauKhacPhucComponent;

    form: FormGroup;

    currentView: 'info' | 'result' | 'supplement' | 'remedy' = 'info';
    selectedFiles: { [key: string]: File[] | null } = {};
    base64Files: { [key: string]: string[] | null } = {};
    selectedUploadedFileInfos: {
        [key: string]: any[];
    } = {};

    idDoc04: number | null;
    idDoc: string | null;
    filesToReplace: any[] = [];
    nswCode: string | null;
    status: any = {};
    day: number | null = null;
    month: number | null = null;
    year: number | null = null;
    editItem: any = {};
    displayedColumns: string[] = ['title', 'upload', 'select'];
    isViewButtonResult: boolean = false;
    isViewResult: boolean = false;
    isViewSupplementReq: boolean = false;
    isDataLoaded = false;
    loaiThuTuc = LoaiThuTuc;

    isCurrentSave: boolean = false;
    isEdit: boolean = true;
    isCreate: boolean = true;
    replaceLoading: { [key: string]: boolean } = {};
    fileKySo: FilesKySo[] = [];
    statusDocumentForView: string = '';
    documents = [
        {
            id: '04_1',
            title: 'Đơn đề nghị cấp Giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm đạt yêu cầu Thực hành sản xuất tốt (GMP) thực phẩm bảo vệ sức khỏe.',
            required: true,
        },
        {
            id: '04_2',
            title: 'Sơ đồ các khu vực sản xuất và dây chuyền sản xuất (có xác nhận của tổ chức, cá nhân).',
            required: true,
        },
        {
            id: '04_3',
            title: 'Danh mục các thiết bị chính được sử dụng tại cơ sở (có xác nhận của tổ chức, cá nhân).',
            required: true,
        },
        {
            id: '04_4',
            title: 'Các giấy tờ khác (nếu có)',
            required: false,
        },
        {
            id: '04_5',
            title: 'Hồ sơ khắc phục (Nếu có)',
            required: false,
        },
    ];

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

    productionProvinceState: SelectDataState = {
        allList: [],
        filteredList: [],
        searchTerm: new FormControl(''),
        loading: false,
    };

    productionWardState: SelectDataState = {
        allList: [],
        filteredList: [],
        searchTerm: new FormControl(''),
        loading: false,
    };

    signatureImg: SafeUrl | null = null;
    base64Signature: string | null = null;
    signatureWidth: number = 0;
    signatureHeight: number = 0;
    constructor(
        private _fb: FormBuilder,
        private _doanhNghiepService: DoanhNghiepService,
        private _service: QuanLyKhoLuuTruService,
        private _dialog: MatDialog,
        private _fuseConfirmService: FuseConfirmationService,
        private bytService: BYTService,
        private cdRef: ChangeDetectorRef,
        private sanitizer: DomSanitizer
    ) {
        super();
        this.form = this._fb.group({
            organizationName: [null, Validators.required],
            address: [null, Validators.required],
            businessCode: [null, Validators.required],
            manufacturerInfo: [null, Validators.required],
            sign_place: ['',Validators.required],
            signerPosition: [''],
            signer: [''],

            province: ['', Validators.required],
            ward: ['', Validators.required],
            productionProvince: ['', Validators.required],
            productionWard: ['', Validators.required],
        });
    }

    ngOnInit(): void {
        this.getProvinceApi(this.provinceState, 'province');
        this.loadWard('province', this.wardState, 'ward');
        this.getProvinceApi(this.productionProvinceState, 'productionProvince');
        this.loadWard(
            'productionProvince',
            this.productionWardState,
            'productionWard'
        );
        this._route.paramMap.subscribe((params) => {
            const id = params.get('id');

            if (!id) {
                this.form.reset();
                const date = new Date();
                this.day = date.getDate();
                this.month = date.getMonth() + 1;
                this.year = date.getFullYear();
                this.isCreate = true;
                return;
            }
            this.isCreate = false;
            this.isEdit = false;
            this._doanhNghiepService
                .getDocumentById(id, this.loaiThuTuc.THUTUC4)
                .pipe(takeUntil(this._unsubscribeAll))
                .subscribe((data) => {
                    console.log('data', data);
                    if (data.status) {
                        this.editItem = data.data;
                        this.form.patchValue({
                            organizationName:
                                this.editItem.document?.companyName ?? null,
                            address: this.editItem.document?.address ?? null,
                            businessCode:
                                this.editItem.document?.companyCode ?? null,
                            manufacturerInfo:
                                this.editItem.document?.productionAddress ??
                                null,
                            signer: this.editItem.document?.signer,
                            sign_place: this.editItem.document?.signPlace,
                            signerPosition:
                                this.editItem.document?.signerPosition,
                            province: this.editItem?.document?.province ?? null,
                            productionProvince:
                                this.editItem?.document?.productionProvince ??
                                null,
                        });

                        const date = new Date(this.editItem.document?.signDate);
                        this.day = date.getDate();
                        this.month = date.getMonth() + 1;
                        this.year = date.getFullYear();
                        this.status = data.data.document?.status || {};
                        if (this.editItem?.document?.docAttachmentLists) {
                            this.editItem.document.docAttachmentLists =
                                this.editItem.document.docAttachmentLists.sort(
                                    (a, b) => {
                                        return a.stt - b.stt;
                                    }
                                );
                        }

                        if (this.editItem.document?.docAttachmentLists) {
                            this.editItem.document?.docAttachmentLists.forEach(
                                (attachment: any) => {
                                    const typeCode =
                                        attachment.docAttachmentTypeCode;

                                    const fileKySo: FilesKySo = {
                                        docId: typeCode,
                                        name: attachment.fileName,
                                        state: true,
                                        type: attachment.extension,
                                        idInFileServer:
                                            attachment.idInFileServer,
                                        base64: null,
                                        idAttachment: attachment.id,
                                        stt: attachment.stt,
                                    };

                                    //chỉ nhận file pdf để ký
                                    const isPdf =
                                        fileKySo.name
                                            .toLowerCase()
                                            .endsWith('.pdf') &&
                                        fileKySo.type === 'pdf';

                                    if (isPdf) {
                                        this.fileKySo.push(fileKySo);
                                    }

                                    if (
                                        !this.selectedUploadedFileInfos[
                                        typeCode
                                        ]
                                    ) {
                                        this.selectedUploadedFileInfos[
                                            typeCode
                                        ] = [];
                                    }

                                    this.selectedUploadedFileInfos[
                                        typeCode
                                    ].push(attachment);
                                }
                            );
                        }

                        //Datpt: hiển thị ảnh chữ ký
                        if (this.editItem.document?.signatureIdInFileServer) {
                            console.log(this.editItem.document
                                        .signatureIdInFileServer)
                            this._doanhNghiepService
                                .base64FileService(
                                    this.editItem.document
                                        .signatureIdInFileServer
                                )
                                .subscribe((res: any) => {
                                    this.base64Signature = res?.data;
                                    const unsafeImageUrl = `data:image/png;base64,${res.data}`;
                                    this.signatureImg = this.sanitizer.bypassSecurityTrustUrl(unsafeImageUrl);
                                    this.editItem.document.signatureFileBase64Content = unsafeImageUrl;
                                    this.signatureHeight = 170;
                                    const img = new Image();
                                    img.onload = () => {
                                        this.signatureWidth =
                                            (img.width / img.height) * 170;
                                    };
                                    img.src = unsafeImageUrl; 
                                    this.cdRef.markForCheck();
                                });
                        }

                        this.isDataLoaded = true;
                        this.idDoc = this.editItem.document?.id;
                        this.idDoc04 = this.editItem.detailData?.id;
                        this.nswCode = this.editItem.document?.nswCode;
                        this.changeDetectorRef.markForCheck();
                    }
                });

            const status = localStorage.getItem('statusDocumentForView'); // Lấy ra chuỗi từ localStorage

            switch (status) {
                case 'isInfo':
                    this.currentView = 'info';
                    setTimeout(() => this.childComponent?.reloadData());
                    break;

                case 'isRemedy':
                    this.currentView = 'remedy';
                    setTimeout(() =>
                        this.childComponent3?.reloadData1(id)
                    );
                    break;

                case 'isSupplement':
                    this.currentView = 'supplement';
                    setTimeout(() =>
                        this.childComponent2?.reloadData1(id)
                    );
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

    private buildDto(): any {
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
                id: this.idDoc04,
            },
            document: {
                id: this.idDoc,
                companyName: this.form.get('organizationName').value,
                companyCode: this.form.get('businessCode').value,
                companyFax: null,
                signer: this.form.get('signer')?.value,
                signPlace: this.form.get('sign_place')?.value,
                signerPosition: this.form.get('signerPosition')?.value,
                sign_date: null,
                nswCode: this.nswCode,
                address: this.form.get('address').value,
                province: this.form.get('province')?.value,
                ward: this.form.get('ward')?.value,
                status: null,
                tenThuTuc: null,
                loaiThuTuc: null,
                processDeadlineTime: null,
                receiveTime: null,
                lastModifiedTime: null,
                histories: null,
                docAttachmentLists: this.isCurrentSave
                    ? []
                    : docAttachmentLists,
                productionAddress: this.form.get('manufacturerInfo').value,
                productionProvince: this.form.get('productionProvince')?.value,
                productionWard: this.form.get('productionWard')?.value,

                signatureIdInFileServer:
                    this.editItem?.document?.signatureIdInFileServer,
                signatureFileBase64Content: this.base64Signature,
            },
        };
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

    clickEdit(editItem: any) {
        console.log(editItem, 'heheh');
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

    submit() {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            this._toast.warning('Vui lòng điền đầy đủ thông tin', {
                duration: 4000,
                position: 'top-center',
                className: 'toast-large',
            });
            return;
        }
        if (!this.validateRequiredFiles()) return;
        let formSubmit = this.buildDto();
        if (this.filesToReplace.length > 0) {
            this.filesToReplace.forEach((file) => {
                formSubmit.document.docAttachmentLists.push(file);
            });
        }
        this._api.postEntity(
            this._api.saveDocumment(this.loaiThuTuc.THUTUC4),
            formSubmit,
            (data) => {
                console.log('data', data);
                this.isCurrentSave = false;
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
            // (data) => {
            //     this.editItem = data.data;
            //     this.form.patchValue({
            //         organizationName:
            //             this.editItem.document?.companyName ?? null,
            //         address: this.editItem.document?.address ?? null,
            //         province: this.editItem?.document?.province ?? null,
            //         ward: this.editItem?.document?.ward ?? null,
            //         businessCode: this.editItem.document?.companyCode ?? null,
            //         manufacturerInfo:
            //             this.editItem.document?.productionAddress ?? null,
            //         productionProvince: this.editItem?.document?.productionProvince ?? null,
            //         productionWard: this.editItem?.document?.productionWard ?? null,
            //     });

            //     if (this.editItem.document?.docAttachmentLists) {
            //         this.editItem.document.docAttachmentLists.forEach(
            //             (attachment: any) => {
            //                 const typeCode = attachment.docAttachmentTypeCode;

            //                 if (!this.selectedUploadedFileInfos[typeCode]) {
            //                     this.selectedUploadedFileInfos[typeCode] = [];
            //                 }

            //                 if (!this.idDocAttachment[typeCode]) {
            //                     this.idDocAttachment[typeCode] = [];
            //                     this.idInFileServerByStt[typeCode] = [];
            //                 }

            //                 this.selectedUploadedFileInfos[typeCode].push({
            //                     fileName: attachment.fileName,
            //                     link: attachment.link,
            //                 });

            //                 if (attachment.stt != null) {
            //                     this.idDocAttachment[typeCode][attachment.stt] = attachment.id;
            //                     this.idInFileServerByStt[typeCode][attachment.stt] =
            //                         attachment.idInFileServer || null;
            //                 }
            //             }
            //         );
            //     }

            //     const date = new Date(this.editItem.document?.lastModifiedTime);
            //     this.day = date.getDate();
            //     this.month = date.getMonth() + 1;
            //     this.year = date.getFullYear();

            //     this.status = this.editItem.document?.status;

            //     this.isDataLoaded = true;
            //     this.idDoc = this.editItem.document?.id;
            //     this.idDoc04 = this.editItem.detailData?.id;
            //     this.nswCode = this.editItem.document?.nswCode;
            //     this.changeDetectorRef.detectChanges();
            // }
        );
    }

    submitForm04() {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            this._toast.warning('Vui lòng đi đầy đủ thông tin', {
                duration: 4000,
                position: 'top-center',
                className: 'toast-large',
            });
            return;
        }
        if (!this.validateRequiredFiles()) return;
        let formSubmit = this.buildDto();
        if (this.filesToReplace.length > 0) {
            this.filesToReplace.forEach((file) => {
                formSubmit.document.docAttachmentLists.push(file);
            });
        }
        this._api.postEntity(
            this._api.sendDocument(this.loaiThuTuc.THUTUC4),
            formSubmit,
            (data) => {
                console.log('data', data);
                this.isCurrentSave = false;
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

    validateRequiredFiles(): boolean {
        const missingFiles = this.documents.filter(
            (doc) =>
                doc.required &&
                !this.selectedFiles[doc.id] &&
                !this.selectedUploadedFileInfos[doc.id]
        );

        if (missingFiles.length > 0) {
            this._toast.warning('Vui lòng tải lên đầy đủ các file bắt buộc.', {
                duration: 4000,
                position: 'top-center',
                className: 'toast-large',
            });
            return false;
        }

        return true;
    }

    isButtonEnabled(): boolean {
        console.log('status', this.status);
        if (!this.status || Object.keys(this.status).length === 0) return true;
        return [
            'WAITING_FOR_APPROVE',
            'REQUEST_MODIFICATION',
            'REQUEST_EDIT_NSW_DOC',
        ].includes(this.status.code);
    }
    btnClickFromStorage(docId: string) {
        this._service.searchStorage({ pageIndex: 0, pageSize: 10, length: 10 }, '');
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
                const blob = new Blob([byteArray], { type: res.file.mimeType || 'application/octet-stream' });

                const file = new File([blob], res.file.originalFileName || res.file.fileName, { type: blob.type });

                if (!this.selectedFiles[docId]) {
                    this.selectedFiles[docId] = [];
                    this.base64Files[docId] = [];
                }

                this.selectedFiles[docId].push(file);
                this.base64Files[docId].push(res.base64);

                // Nếu là PDF thì thêm vào danh sách ký số
                const isPdf = file.name.toLowerCase().endsWith('.pdf') && file.type === 'application/pdf';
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

    clickToLoadResult() {
        this.childComponent?.reloadData();
    }
    clickToLoadSupplementReq() {
        this.childComponent2?.reloadData();
    }
    clickToLoadRemedyReq() {
        this.childComponent3?.reloadData();
    }

    compareById(o1: any, o2: any) {
        return o1 && o2 && o1.id === o2.id;
    }

    getProvinceApi(state: SelectDataState, controlName: string) {
        state.loading = true;
        this._doanhNghiepService.getCatProvince().subscribe({
            next: (res: any) => {
                state.allList = res.data || [];
                state.filteredList = [...state.allList];

                const savedProvince = this.editItem?.document?.[controlName];
                if (savedProvince) {
                    const selected = state.allList.find(
                        (p) => p.id === savedProvince.id
                    );
                    if (selected) {
                        this.form.get(controlName)?.setValue(selected);

                        // gọi luôn load phường khi có sẵn tỉnh
                        if (controlName === 'province') {
                            this.getWardApi('province', this.wardState, 'ward');
                        }
                        if (controlName === 'productionProvince') {
                            this.getWardApi(
                                'productionProvince',
                                this.productionWardState,
                                'productionWard'
                            );
                        }
                    }
                }
                console.log('');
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

                const savedWard = this.editItem?.document?.[controlName];
                if (savedWard) {
                    const selected = state.allList.find(
                        (w) => w.id === savedWard.id
                    );
                    if (selected) {
                        this.form.get(controlName)?.setValue(selected);
                    }
                }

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

    setTabState(viewResult: boolean, viewSupplementReq: boolean): void {
        console.log('--- HÀM setTabState ĐƯỢC GỌI ---');
        console.log('Trạng thái TRƯỚC khi thay đổi:', {
            isViewResult: this.isViewResult,
            isViewSupplementReq: this.isViewSupplementReq,
        });

        this.isViewResult = viewResult;
        this.isViewSupplementReq = viewSupplementReq;

        console.log('Trạng thái SAU khi thay đổi:', {
            isViewResult: this.isViewResult,
            isViewSupplementReq: this.isViewSupplementReq,
        });

        // Kích hoạt Change Detection
        this.changeDetectorRef.markForCheck();
        console.log('===> Đã gọi markForCheck()');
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
