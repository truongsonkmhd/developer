import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    EventEmitter,
    Input,
    Output,
    SimpleChanges,
} from '@angular/core';
import {
    FormBuilder,
    FormControl,
    FormGroup,
    FormsModule,
    ValidatorFn,
    Validators,
} from '@angular/forms';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatDialog } from '@angular/material/dialog';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { SelectDataState } from 'app/models/Select.model';
import { FilesKySo } from 'app/models/Storage.Model';
import { PopupChonTuKhoComponent } from 'app/modules/admin/quan-ly-kho-luu-tru/popup-chon-tu-kho/popup-chon-tu-kho.component';
import { QuanLyKhoLuuTruService } from 'app/modules/admin/quan-ly-kho-luu-tru/quan-ly-kho-luu-tru.service';
import { takeUntil } from 'rxjs';
import { DoanhNghiepService } from '../doanh-nghiep.service';
import { KySoComponent } from '../ky-so/ky-so.component';
import { ChiTieuChatLuongComponent } from './chi-tieu-chat-luong/chi-tieu-chat-luong.component';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { BYTService } from 'app/services/byt.service';
import { ChonChuKyComponent } from '../thong-tin-doanh-nghiep/chon-chu-ky/chon-chu-ky.component';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
@Component({
    selector: 'app-cong-bo-san-pham',
    templateUrl: './cong-bo-san-pham.component.html',
    styleUrls: ['./cong-bo-san-pham.component.scss'],
    standalone: true,
    imports: [
        ShareModule,
        MatDatepickerModule,
        MatTableModule,
        CommonModule,
        MatSelectModule,
        FormsModule,
        MatProgressSpinnerModule,
    ],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CongBoSanPhamComponent extends BaseComponent {
    displayColumn: string[] = [
        'stt',
        'name',
        'unit',
        'declaredValue',
        'thaotac',
    ];
    qualityIndicatorsDataSource: any[] = [];
    form: FormGroup;
    displayedColumns: string[] = ['title', 'upload', 'select'];
    @Input() day: number;
    @Input() month: number;
    @Input() year: number;
    @Input() documents = [];
    @Input() editItem: any = {};

    selectedFiles: { [key: string]: File[] | null } = {};
    selectedUploadedFileInfos: {
        [key: string]: any[];
    } = {};
    selectedUploadedFileInfo: any[] = [];
    uploadedProductLabelFiles: any[] = [];
    base64ProductLabelFiles: any[] = [];
    base64Files: { [key: string]: string[] | null } = {};
    filesToReplace: any[] = [];
    filesReplaceToProductLabel: any[] = [];
    replaceLoading: { [key: string]: boolean } = {};

    fileKySo: FilesKySo[] = [];
    @Output() dataEventSend = new EventEmitter<any>();
    @Output() dataEventSave = new EventEmitter<any>();
    readonly selectableFields = [
        'nationalTechnicalRegulations',
        'circularsOfMinistriesAndBranches',
        'localTechnicalStandards',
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
        private _service: QuanLyKhoLuuTruService,
        private _dialog: MatDialog,
        private _doanhNghiepService: DoanhNghiepService,
        private _fuseConfirmService: FuseConfirmationService,
        private bytService: BYTService,
        private sanitizer: DomSanitizer
    ) {
        super();
        this.form = this._fb.group({
            productAnnouncementNumber: [null, Validators.required],
            organizationName: [null, Validators.required],
            address: [null, Validators.required],
            phone: [null, Validators.required],
            fax: [null],
            mail: [null, [Validators.email, Validators.required]],
            businessCode: [null, Validators.required],
            foodSafetyCertificate: [null],
            issueDate: [null],
            issuePlace: [null],
            productName: [null, Validators.required],
            ingredients: [null, Validators.required],
            shelfLife: [null, Validators.required],
            packaging: [null, Validators.required],
            manufacturerInfo: [null, Validators.required],
            nationalTechnicalRegulations: [null],
            circularsOfMinistriesAndBranches: [null],
            localTechnicalStandards: [null],
            nationalStandard: [null],
            internationalStandards: [null],
            manufacturerStandards: [null],
            sign_place: ['', Validators.required],
            signerPosition: [''],
            signer: [''],
            sign_date: [null],
            isCommitted: [false, Validators.requiredTrue],

            selectedField: [''],
            inputValue: [''],

            productionProvince: ['', Validators.required],
            productionWard: ['', Validators.required],
            province: ['', Validators.required],
            ward: ['', Validators.required],
        });
    }
    ngOnInit(): void {
        console.log(this.day, this.month, this.year, this.editItem);
        this.setInitialSelectedField();
        this.getProvinceApi(this.provinceState, 'province');
        this.getProvinceApi(this.productionProvinceState, 'productionProvince');
        this.loadWard(
            'productionProvince',
            this.productionWardState,
            'productionWard'
        );
        this.loadWard('province', this.wardState, 'ward');

        // Đồng bộ inputValue → selected field
        this.form.get('inputValue')?.valueChanges.subscribe((value) => {
            const selectedField = this.form.get('selectedField')?.value;
            if (
                selectedField &&
                value !== null &&
                value !== undefined &&
                value !== ''
            ) {
                this.form
                    .get(selectedField)
                    ?.setValue(value, { emitEvent: false });
                //xoá value của các trường còn lại
                this.selectableFields.forEach((f) => {
                    if (f !== selectedField) {
                        this.form.get(f)?.setValue(null, { emitEvent: false });
                    }
                });
            }
        });

        // Khi chọn field khác → gán lại input và reset các field còn lại
        this.form.get('selectedField')?.valueChanges.subscribe((field) => {
            if (!field) return;

            const fieldControl = this.form.get(field);
            const inputControl = this.form.get('inputValue');
            if (fieldControl && inputControl) {
                //cập nhật giá trị vào input
                inputControl?.setValue(fieldControl?.value || '', {
                    emitEvent: false,
                });

                //cập nhật validators
                const validators = this.fieldValidators[field] || [];
                inputControl?.setValidators(validators);
                inputControl?.updateValueAndValidity();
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

    fieldValidators: Record<string, ValidatorFn[] | null> = {
        nationalTechnicalRegulations: [],
        circularsOfMinistriesAndBranches: [],
        localTechnicalStandards: [],
    };

    setInitialSelectedField() {
        const firstNonEmpty = this.selectableFields.find(
            (f) => !!this.form.get(f)?.value?.toString().trim()
        );

        const selected = firstNonEmpty || 'nationalTechnicalRegulations'; // Nếu cả 3 đều rỗng, mặc định nationalTechnicalRegulations
        this.form.get('selectedField')?.setValue(selected);
        this.form
            .get('inputValue')
            ?.setValue(this.form.get(selected)?.value, { emitEvent: false });
    }

    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnChanges(changes: SimpleChanges): void {
        //Called before any other lifecycle hook. Use it to inject dependencies, but avoid any serious work here.
        //Add '${implements OnChanges}' to the class.

        if (changes.editItem) {
            this.setValueFromForm();
        }

        // if (changes.day || changes.month || changes.year) {
        //     this.changeDetectorRef.markForCheck();
        // }
    }
    setValueFromForm() {
        if (this.editItem && this.form) {
            this.form.patchValue({
                productAnnouncementNumber:
                    this.editItem?.detailData?.productAnnouncementNumber ??
                    null,
                organizationName: this.editItem?.document?.companyName ?? null,
                address: this.editItem?.document?.address ?? null,
                // province: this.editItem?.document?.province?.id ?? null,
                // ward: this.editItem?.document?.ward?.id ?? null,
                phone: this.editItem?.document?.companyPhoneNumber ?? null,
                fax: this.editItem?.document?.companyFax,
                mail: this.editItem?.document?.companyEmail ?? null,
                businessCode: this.editItem?.document?.companyCode ?? null,
                foodSafetyCertificate:
                    this.editItem?.detailData?.certATTPNumber ?? null,
                issueDate:
                    this.editItem?.detailData?.certATTPIssuedDate ?? null,
                issuePlace: this.editItem?.detailData?.certATTPIssuedBy ?? null,
                productName: this.editItem?.detailData?.productName ?? null,
                ingredients: this.editItem?.detailData?.ingredients ?? null,
                shelfLife: this.editItem?.detailData?.productExpiryDate ?? null,
                packaging: this.editItem?.detailData?.packageInfo ?? null,
                signer: this.editItem?.document?.signer ?? null,
                sign_place: this.editItem?.document?.signPlace ?? null,
                signerPosition: this.editItem?.document?.signerPosition ?? null,
                sign_date: this.editItem?.document?.signDate ?? null,
                manufacturerInfo:
                    this.editItem?.document?.productionAddress ?? null,
                // productionProvince: this.editItem?.document?.productionProvince?.id ?? null,
                // productionWard: this.editItem?.document?.productionWard?.id ?? null,
                nationalTechnicalRegulations:
                    this.editItem?.detailData?.nationalTechnicalRegulations ??
                    null,
                circularsOfMinistriesAndBranches:
                    this.editItem?.detailData
                        ?.circularsOfMinistriesAndBranches ?? null,
                localTechnicalStandards:
                    this.editItem?.detailData?.localTechnicalStandards ?? null,
                nationalStandard:
                    this.editItem?.detailData?.nationalStandard ?? null,
                internationalStandards:
                    this.editItem?.detailData?.internationalStandards ?? null,
                manufacturerStandards:
                    this.editItem?.detailData?.manufacturerStandards ?? null,
                isCommitted: this.editItem ? true : false,
            });
            this.qualityIndicatorsDataSource =
                this.editItem?.detailData?.qualityIndicators ?? [];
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

                        this.selectedUploadedFileInfos[typeCode].push(
                            attachment
                        );
                    }
                );
            }
            if (this.editItem.detailData?.documentDetailAttachmentsDto) {
                this.editItem.detailData?.documentDetailAttachmentsDto.forEach(
                    (element) => {
                        if (!this.selectedUploadedFileInfo) {
                            this.selectedUploadedFileInfo = [];
                        }
                        this.selectedUploadedFileInfo.push(element);

                        const fileKySo: FilesKySo = {
                            docId: 'Pr_label',
                            name: element.fileName,
                            state: true,
                            type: element.extension,
                            idInFileServer: element.idInFileServer,
                            base64: null,
                            idAttachment: element.id,
                            stt: element.stt,
                        };

                        //chỉ nhận file pdf để ký
                        const isPdf =
                            fileKySo.name.toLowerCase().endsWith('.pdf') &&
                            fileKySo.type === 'pdf';

                        if (isPdf) {
                            this.fileKySo.push(fileKySo);
                        }
                    }
                );
            }
            //Datpt: hiển thị ảnh chữ ký
            // if (this.editItem.document?.signatureFileBase64Content) {
            //     this.base64Signature =
            //         this.editItem.document.signatureFileBase64Content;
            //     this.signatureImg = `data:image/png;base64,${this.editItem.document.signatureFileBase64Content}`;
            //     this.signatureHeight = 170;
            //     const img = new Image();
            //     img.onload = () => {
            //         this.signatureWidth = (img.width / img.height) * 170;
            //     };
            // }

            if (this.editItem?.document?.signatureIdInFileServer) {
                this._doanhNghiepService
                    .base64FileService(
                        this.editItem.document.signatureIdInFileServer
                    )
                    .subscribe((res: any) => {
                        this.base64Signature = res?.data;
                        const unsafeImageUrl = `data:image/png;base64,${res.data}`;
                        this.signatureImg =
                            this.sanitizer.bypassSecurityTrustUrl(
                                unsafeImageUrl
                            );
                        this.editItem.document.signatureFileBase64Content =
                            unsafeImageUrl;
                        this.signatureHeight = 170;
                        const img = new Image();
                        img.onload = () => {
                            this.signatureWidth =
                                (img.width / img.height) * 170;
                        };
                        img.src = unsafeImageUrl;
                        this.changeDetectorRef.markForCheck();
                    });
            }
            this.changeDetectorRef.markForCheck();
        }
    }

    triggerReplaceFileProductLabel(fileInfo: any) {
        const fileInput = document.getElementById(
            `replaceFileProductLabelInput-${fileInfo.id}-${fileInfo.stt}`
        ) as HTMLInputElement;
        fileInput?.click();
    }

    onReplaceFileProductLabelChange(event: Event, fileInfo: any) {
        const input = event.target as HTMLInputElement;
        if (input.files && input.files.length > 0) {
            const newFile = input.files[0];
            const fileName = newFile.name;
            const extension = fileName.split('.').pop() || '';
            const reader = new FileReader();
            let base64Content;
            const loadingKey = `${fileInfo.id}-${fileInfo.stt}`;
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
                };

                this.filesReplaceToProductLabel.push(replacedFile);

                //đổi file ký số
                const fileKySo: FilesKySo = {
                    docId: 'Pr_label',
                    name: fileName,
                    state: false,
                    type: newFile.type,
                    idInFileServer: fileInfo.idInFileServer,
                    base64: base64Content,
                    idAttachment: fileInfo.id,
                    stt: fileInfo.stt,
                };

                const list = this.selectedUploadedFileInfo;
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

    onFileProductLabelSelected(event: Event) {
        const input = event.target as HTMLInputElement;
        if (input.files && input.files.length > 0) {
            if (!this.uploadedProductLabelFiles) {
                this.uploadedProductLabelFiles = [];
                this.base64ProductLabelFiles = [];
            }
            Array.from(input.files).forEach((file) => {
                const isDuplicate = this.uploadedProductLabelFiles?.some(
                    (f) => f.name === file.name && f.size === file.size
                );
                if (!isDuplicate) {
                    this.uploadedProductLabelFiles.push(file);
                    const existingIndex = this.fileKySo.findIndex(
                        (f) => f.name === file.name && f.docId === 'Pr_label'
                    );
                    const reader = new FileReader();
                    reader.onload = () => {
                        const result = reader.result as string;
                        const base64Content = result.split(',')[1];
                        this.base64ProductLabelFiles.push(base64Content);

                        const fileKySo: FilesKySo = {
                            docId: 'Pr_label',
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
            `fileProductLabelInput`
        ) as HTMLInputElement;
        fileInput.value = '';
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

    btnThemSanPham(stt: any = null, item: any = null) {
        if (stt == null) {
            console.log('data source: ', this.qualityIndicatorsDataSource);
            stt = this.qualityIndicatorsDataSource.length + 1;
        }
        const dialogRef = this._dialog.open(ChiTieuChatLuongComponent, {
            width: '40vw',
            data: {
                stt: stt,
                item: item,
            },
        });
        dialogRef.afterClosed().subscribe((res) => {
            if (res) {
                if (item) {
                    this.qualityIndicatorsDataSource[stt] = res;
                } else {
                    this.qualityIndicatorsDataSource = [
                        ...this.qualityIndicatorsDataSource,
                        res,
                    ];
                }
                this.qualityIndicatorsDataSource = [
                    ...this.qualityIndicatorsDataSource,
                ];
                this.changeDetectorRef.markForCheck();
            }
        });
    }
    btnDeleteSanPham(index: number) {
        this.qualityIndicatorsDataSource.splice(index, 1);
        this.qualityIndicatorsDataSource = [
            ...this.qualityIndicatorsDataSource,
        ];
        this.changeDetectorRef.markForCheck();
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
        const documentDetailAttachmentsDto = this.uploadedProductLabelFiles.map(
            (file: File, index: number) => {
                const fileName = file.name;
                const extension = fileName.split('.').pop() || '';
                return {
                    id: null,
                    fileName: fileName,
                    extension: extension,
                    stt: null,
                    fileBase64Content: this.base64ProductLabelFiles[index],
                    idInFileServer: null,
                };
            }
        );
        return {
            detailData: {
                id: this.editItem?.detailData?.id,
                productAnnouncementNumber: this.form.get(
                    'productAnnouncementNumber'
                )?.value,
                documentDetailAttachmentsDto,
                certATTPNumber: this.form.get('foodSafetyCertificate')?.value,
                certATTPIssuedBy: this.form.get('issuePlace')?.value,
                certATTPIssuedDate: this.form.get('issueDate')?.value,
                productName: this.form.get('productName')?.value,
                ingredients: this.form.get('ingredients')?.value,
                qualityIndicators: this.qualityIndicatorsDataSource,
                productExpiryDate: this.form.get('shelfLife')?.value,
                packageInfo: this.form.get('packaging')?.value,
                nationalTechnicalRegulations: this.form.get(
                    'nationalTechnicalRegulations'
                ).value,
                circularsOfMinistriesAndBranches: this.form.get(
                    'circularsOfMinistriesAndBranches'
                ).value,
                localTechnicalStandards: this.form.get(
                    'localTechnicalStandards'
                ).value,
                nationalStandard: this.form.get('nationalStandard').value,
                internationalStandards: this.form.get('internationalStandards')
                    .value,
                manufacturerStandards: this.form.get('manufacturerStandards')
                    .value,
            },
            document: {
                id: this.editItem?.document?.id,
                companyEmail: this.form.get('mail')?.value,
                companyName: this.form.get('organizationName')?.value,
                companyPhoneNumber: this.form.get('phone')?.value,
                companyCode: this.form.get('businessCode')?.value,
                companyFax: this.form.get('fax')?.value,
                address: this.form.get('address')?.value,
                province: this.form.get('province')?.value,
                ward: this.form.get('ward')?.value,
                signer: this.form.get('signer')?.value,
                signPlace: this.form.get('sign_place')?.value,
                signerPosition: this.form.get('signerPosition')?.value,
                signDate: null,
                nswCode: this.editItem?.document?.nswCode,
                status: null,
                tenThuTuc: null,
                loaiThuTuc: null,
                processDeadlineTime: null,
                lastModifiedTime: null,
                receiveTime: null,
                histories: null,
                productionAddress: this.form.get('manufacturerInfo')?.value,

                productionProvince: this.form.get('productionProvince')?.value,
                productionWard: this.form.get('productionWard')?.value,

                docAttachmentLists: docAttachmentLists,

                signatureIdInFileServer:
                    this.editItem?.document?.signatureIdInFileServer,
                signatureFileBase64Content: this.base64Signature,
            },
        };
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

    removeProductLabelFile(index: number): void {
        if (!this.uploadedProductLabelFiles || !this.base64ProductLabelFiles)
            return;
        const removedFile = this.uploadedProductLabelFiles[index];
        const confirmDialog = this._fuseConfirmService.open({
            title: this._translocoService.translate('banCoChacChan'),
            message:
                this._translocoService.translate('delete') +
                ' ' +
                removedFile.name,
        });
        confirmDialog.afterClosed().subscribe((res) => {
            if (res) {
                this.uploadedProductLabelFiles.splice(index, 1);
                this.base64ProductLabelFiles.splice(index, 1);
                this.fileKySo = this.fileKySo.filter(
                    (f) =>
                        !(f.docId === 'Pr_label' && f.name === removedFile.name)
                );
                if (this.uploadedProductLabelFiles.length === 0) {
                    this.uploadedProductLabelFiles = null;
                    this.base64ProductLabelFiles = null;
                }
                this.changeDetectorRef.markForCheck();
            }
        });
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
    triggerFileInput(docId: number): void {
        const fileInput = document.getElementById(
            `fileInput-${docId}`
        ) as HTMLInputElement;
        if (fileInput) {
            fileInput.click();
        }
    }
    btnEmitSendDocument() {
        if (this.form.invalid) {
            this.form.markAsTouched();
            this._toast.warning('Vui lòng điển đầy đủ thông tin', {
                duration: 4000,
                position: 'top-center',
                className: 'toast-large',
            });
            return;
        }
        if (!this.validateRequiredFiles()) return;

        const dto = this.buildProductAnnouncementDto();
        if (this.filesToReplace.length > 0) {
            this.filesToReplace.forEach((file) => {
                dto.document.docAttachmentLists.push(file);
            });
        }
        if (this.filesReplaceToProductLabel.length > 0) {
            this.filesReplaceToProductLabel.forEach((file) => {
                dto.detailData.documentDetailAttachmentsDto.push(file);
            });
        }
        this.dataEventSend.emit(dto);
    }
    submitted = false;
    btnEmitSaveDocument() {
        this.submitted = true; // đánh dấu đã bấm nút lưu
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            this._toast.error('Vui lòng điển đầy đủ thông tin', {
                duration: 4000,
                position: 'top-center',
                className: 'toast-large',
            });

            return;
        }
        if (!this.validateRequiredFiles()) return;

        const dto = this.buildProductAnnouncementDto();
        if (this.filesToReplace.length > 0) {
            this.filesToReplace.forEach((file) => {
                dto.document.docAttachmentLists.push(file);
            });
        }
        if (this.filesReplaceToProductLabel.length > 0) {
            this.filesReplaceToProductLabel.forEach((file) => {
                dto.detailData.documentDetailAttachmentsDto.push(file);
            });
        }
        this.dataEventSave.emit(dto);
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
                    if (signedData.id !== 'Pr_label') {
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
                            console.log(
                                'filesToReplace: ',
                                this.filesToReplace
                            );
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
                    } else {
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
                            };
                            if (this.filesReplaceToProductLabel.length > 0) {
                                this.filesReplaceToProductLabel.forEach(
                                    (ele, idx) => {
                                        if (ele.name == signedData.filename) {
                                            this.filesReplaceToProductLabel[
                                                idx
                                            ] = replacedFile;
                                        } else {
                                            this.filesReplaceToProductLabel.push(
                                                replacedFile
                                            );
                                        }
                                    }
                                );
                            } else {
                                this.filesReplaceToProductLabel.push(
                                    replacedFile
                                );
                            }
                            console.log(
                                'filesReplaceToProductLabel: ',
                                this.filesReplaceToProductLabel
                            );
                        } else {
                            this.uploadedProductLabelFiles.forEach(
                                (ele, idx) => {
                                    console.log('ele', ele);
                                    if (ele.name == signedData.fileName) {
                                        this.base64ProductLabelFiles[idx] =
                                            signedData.signedResponse.FileDataSigned;
                                    }
                                }
                            );
                        }
                    }
                });
                this.changeDetectorRef.markForCheck();
            }
        });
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
        wardControlName: string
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
                    .get(wardControlName)
                    ?.setValue(this.editItem?.document?.[wardControlName]);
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
        let isFirstLoad = true;
        this.form
            .get(provinceControlName)
            ?.valueChanges.subscribe((provinceId) => {
                if (provinceId) {
                    if (!isFirstLoad) {
                        // Reset ward khi đổi province
                        this.form.get(wardControlName)?.reset();
                    }
                    this.getWardApi(
                        provinceControlName,
                        state,
                        wardControlName
                    );
                } else {
                    state.allList = [];
                    state.filteredList = [];
                }

                isFirstLoad = false;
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

                            if (file.docAttachmentTypeCode) {
                                const docId = file.docAttachmentTypeCode;

                                //loại bỏ file đã xoá khỏi danh sách ký số
                                this.fileKySo = this.fileKySo.filter(
                                    (f) =>
                                        !(
                                            f.docId === docId &&
                                            f.name === file.name
                                        )
                                );

                                this.selectedUploadedFileInfos[docId] =
                                    this.selectedUploadedFileInfos[
                                        docId
                                    ].filter((f) => f.id !== file.id);
                            } else {
                                this.selectedUploadedFileInfo.filter(
                                    (f) => f.id !== file.id
                                );
                            }
                        }
                    });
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
