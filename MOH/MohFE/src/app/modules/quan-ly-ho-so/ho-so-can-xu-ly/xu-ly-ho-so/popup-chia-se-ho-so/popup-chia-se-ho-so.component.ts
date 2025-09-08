import { AsyncPipe, CommonModule, DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import {
    ChangeDetectorRef,
    Component,
    ElementRef,
    HostListener,
    Inject,
    ViewChild,
} from '@angular/core';
import {
    UntypedFormGroup,
    FormBuilder,
    FormControl,
    Validators,
    AbstractControl,
    ValidationErrors,
    ReactiveFormsModule,
} from '@angular/forms';
import { MatAutocompleteModule, MatAutocompleteSelectedEvent } from '@angular/material/autocomplete';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { UserService } from 'app/core/user/user.service';
import { User } from 'app/core/user/user.types';
import { IDocumentModel } from 'app/models/Document.Model';
import { IDrugPrecursorModel } from 'app/models/DrugPrecursor.Model';
import { ILicenseModel } from 'app/models/Licenses.Model';
import { IUserModel } from 'app/models/User.Model';
import { IUserGroupModel } from 'app/models/UserGroup.Model';
import { QuanLyHoSoService } from 'app/modules/quan-ly-ho-so/quan-ly-ho-so.service';
import { forkJoin, map, Observable, of, startWith, takeUntil, tap, throwError } from 'rxjs';
import kySoBanCoYeu from 'assets/json/kyso';
import { MatChipInputEvent, MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import {COMMA, ENTER} from '@angular/cdk/keycodes';

@Component({
    selector: 'app-popup-dong-y-xu-ly',
    templateUrl: './popup-chia-se-ho-so.component.html',
    styleUrls: ['./popup-chia-se-ho-so.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatAutocompleteModule,
        MatProgressSpinnerModule,
        MatTooltipModule,
        MatChipsModule,
        MatIconModule,
        ReactiveFormsModule,
        AsyncPipe,
    ],
})
export class PopupChiaSeHoSoComponent extends BaseComponent {
    isLoading: boolean = false;
    idUserGroup: string = '';
    isHideSelectNextUser: boolean = false;
    isKySo: boolean = false;
    isConverting: boolean = false;
    fileBase64: any;
    fileName: string = '';
    fileSizeError: boolean = false;
    users: IUserModel[] = [];
    searchUserObj = new FormControl(null);
    selectedUser: IUserModel;
    title: string = '';
    pageIndex: number = 0;
    xuLyForm: UntypedFormGroup;
    license: ILicenseModel | undefined;
    maxSizeInMB = 4;
    document: IDocumentModel;
    actionKey: string = '';
    isView: boolean = false;
    userInfo: IUserModel;

    user: User;
    danhSachLyDoGoiY: string[] = [];
    listDanhSachLyDoGoiY: string[] = [];
    isShowDanhSachGoiy: boolean = false;

    // autoComplete Shared
    userList: IUserModel[] = [];
    userSharedList: any[] = [];
    filteredUsers: Observable<IUserModel[]>;
    userSharedCtrl = new FormControl('');
    separatorKeysCodes: number[] = [ENTER, COMMA];
    @ViewChild('userSharedInput') userSharedInput: ElementRef<HTMLInputElement>;

    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private dialogRef: MatDialogRef<PopupChiaSeHoSoComponent>,
        private _formBuilder: FormBuilder,
        private _httpClient: HttpClient,
        private _datePipe: DatePipe,
        private _userService: UserService,
        private _changeDetectorRef: ChangeDetectorRef,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.title = this.data?.title;
        this.idUserGroup = this.data?.idUserGroup;
        this.actionKey = this.data?.obj?.action;

        this.isKySo = this.data?.isKySo;
        this.license = this.data?.license;
        this.document = this.data?.document;
        if (this.data.isHideSelectNextUser) {
            this.isHideSelectNextUser = this.data.isHideSelectNextUser;
        }
        if (this.idUserGroup) {
            this.getUserByGroup();
        }

        this._userService.user$.subscribe((user) => {
            if (user.id) {
                this.userInfo = user;
                this.changeDetectorRef.markForCheck();
            }
        });

        // lấy thông tin user của hệ thống và thông tin user đã chia sẻ
        forkJoin(
            [this.getAllNormalUser(), this.getAllUserDocumentSharedByDocumentId(this.document.id)],
            (normalUsers, userDocumentShareds) => {
                return {
                    normalUsers: normalUsers.data,
                    userDocumentShareds: userDocumentShareds.data
                }
            } 
        ).subscribe({
            next: (res) => {
                this.userList = res.normalUsers;
                this.userSharedList = res.userDocumentShareds.map(ele => {
                    return res.normalUsers.find(user => user.id == ele?.user.id);
                });
                this.filteredUsers = this.userSharedCtrl.valueChanges.pipe(
                    startWith(null),
                    map((value : string | null) => ((value) ? this._filterSharedUser(value) : this.userList.slice()))
                );
                this.changeDetectorRef.markForCheck();
            },
            error: (err) => {
                this._toast.error(this._translocoService.translate("errorMessage"));
            },
            complete: () => {
            }
        });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.xuLyForm = this._formBuilder.group({
            reason: [''],
        });
        // this._quanLyHoSoService.users
        //     .pipe(takeUntil(this._unsubscribeAll))
        //     .subscribe((result: any) => {
        //         this.users = [];
        //         if (result.status) {
        //             this.users = this.mergeArray(this.users, result.data);
        //             if (this.data?.obj) {
        //                 if (this.data?.obj?.nextUserId) {
        //                     this.selectedUser = this.users.find(
        //                         (ele) => ele.id == this.userInfo.id
        //                     );
        //                     if (this.selectedUser) {
        //                         this.searchUserObj.setValue(
        //                             this.selectedUser.fullName
        //                         );
        //                     } else {
        //                         this.selectedUser = this.users.find(
        //                             (ele) =>
        //                                 ele.id == this.data?.obj?.nextUserId
        //                         );
        //                         if (this.selectedUser) {
        //                             this.searchUserObj.setValue(
        //                                 this.selectedUser.fullName
        //                             );
        //                         } else {
        //                             this.searchUserObj.reset();
        //                         }
        //                     }
        //                 }
        //             }
        //         }
        //         this.changeDetectorRef.markForCheck();
        //     });
    }

    getUserInfo() {
        this._userService.user$
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((user: User) => {
                this.user = user;

                this.user.status = 'online';
                // Mark for check
                this._changeDetectorRef.markForCheck();
            });
    }

    getAllNormalUser() : Observable<any> {
        return this._quanLyHoSoService.getAllNormalUser(false);
    }
    getAllUserDocumentSharedByDocumentId(documentId: string) : Observable<any> {
        return this._quanLyHoSoService.getAllUserDocumentSharedByDocumentId(documentId);
    }
    addSharedUser(event: MatChipInputEvent): void{
        const value = event.value
        if (value) {
            this.userSharedList.push(value);
        }
        event.chipInput!.clear();
        this.userSharedCtrl.setValue(null);
    }

    selectedSharedUser(event: MatAutocompleteSelectedEvent): void {
        let user = event.option.value;

        let index = this.userSharedList.findIndex(ele => ele.id == user.id);
        if (index > -1){
            this.userSharedList.splice(index, 1);
        } else{
            this.userSharedList.push(event.option.value);
        }
        this.userSharedInput.nativeElement.value = '';
        this.userSharedCtrl.setValue(null);
    }

    removeSharedUser(user: IUserModel): void {
        let removeIndex = this.userSharedList.findIndex(ele => ele.id == user.id);
        if (removeIndex > -1)
            this.userSharedList.splice(removeIndex, 1);
    }

    private _filterSharedUser(value: string): IUserModel[] {
        if(typeof(value) === 'string') {
            const filterValue = value.toLowerCase();
            return this.userList.filter(user => user.fullName.toLowerCase().includes(filterValue));
        }
        return this.userList;
    }

    loadDanhSachLyDoGoiy() {
        const userId = this.user?.id;
        if (!userId) {
            return;
        }

        const storedReasons = localStorage.getItem(`reasons-${userId}`);
        if (storedReasons) {
            this.listDanhSachLyDoGoiY = JSON.parse(storedReasons);
        }
    }

    onInputChange() {
        const input = this.xuLyForm.get('reason')?.value;
        this.isShowDanhSachGoiy = true;
        if (input) {
            this.danhSachLyDoGoiY = this.listDanhSachLyDoGoiY;
            this.danhSachLyDoGoiY = this.danhSachLyDoGoiY.filter((lyDoGoiY) =>
                lyDoGoiY.toLowerCase().includes(input.toLowerCase())
            );
        } else {
            this.danhSachLyDoGoiY = this.listDanhSachLyDoGoiY;
        }
    }

    onSelectLyDoGoiY(lyDoGoiy: string) {
        this.xuLyForm.get('reason')?.setValue(lyDoGoiy);
        this.danhSachLyDoGoiY = [];
        this.isShowDanhSachGoiy = false;
    }

    @HostListener('document:click', ['$event'])
    capNhatSuKienAnDanhSachGoiY(event: Event) {
        const target = event.target as HTMLElement;
        const isInsideComponent = target.closest('textarea');

        if (!isInsideComponent) {
            this.isShowDanhSachGoiy = false;
        }
    }

    noWhitespaceValidator(control: AbstractControl): ValidationErrors | null {
        const isWhitespace = (control.value || '').trim().length === 0;
        const isValid = !isWhitespace;
        return isValid ? null : { whitespace: true };
    }

    saveReasonToLocalStorage(reason: string) {
        const userId = this.user?.id;
        if (!userId) {
            return;
        }

        let reasons =
            JSON.parse(localStorage.getItem(`reasons-${userId}`)) || [];

        if (reasons.includes(reason)) {
            return;
        }

        if (reasons.length >= 10) {
            reasons.pop();
        }

        reasons.unshift(reason);

        localStorage.setItem(`reasons-${userId}`, JSON.stringify(reasons));
    }

    mergeArray(arrFrom, arrTo) {
        arrTo.forEach((element) => {
            if (!arrFrom.some((ele) => ele.id == element.id)) {
                arrFrom.push(element);
            }
        });
        return arrFrom;
    }
    getUserByGroup() {
        let _obj: IUserModel = {
            fullName: this.searchUserObj.value?.trim(),
            email: this.searchUserObj.value?.trim(),
            userName: this.searchUserObj.value?.trim(),
            phoneNumber: this.searchUserObj.value?.trim(),
        };
        this._quanLyHoSoService
            .searchAllUserByUserGroup(this.idUserGroup, _obj, {
                pageIndex: this.pageIndex,
                pageSize: 10,
                length: 10,
            })
            .subscribe();
    }
    selectUser(user: IUserModel) {
        this.selectedUser = user;
    }
    btnXuLyFakeBanCoYeu() {
        if (this.xuLyForm.invalid) {
            this._toast.error(
                this._translocoService.translate('vuiLongNhapLyDo')
            );
            this.isLoading = false;
            return;
        }
        this.saveReasonToLocalStorage(this.xuLyForm.get('reason').value);

        let _obj = this.data.obj;
        _obj.reason = this.xuLyForm.get('reason').value;
        if (this.selectedUser) {
            _obj.nextUserId = this.selectedUser?.id;
        }
        if (this.fileBase64) {
            _obj.documentAttachmentHistoryDTO = {
                fileName: this.fileName,
                fileBase64Content: this.fileBase64.split(',')[1],
            };
        }
        _obj.sharedUserIds = this.userSharedList.map(ele => ele.id);

        this._quanLyHoSoService.processDocument(_obj).subscribe({
            next: (result) => {
                this.isLoading = false;
                if (result.data) {
                    this._toast.success(result.message);
                } else {
                    this._toast.error(result.messge);
                }
                this.closePopup();
            },
            error: (err) => {
                this.isLoading = false;
                this.closePopup(false);

                if (err.error && err.error.detail) {
                    this._toast.error(err.error.detail);
                } else {
                    console.error('No detail available for this error.');
                }
            },
        });
    }
    btnXuLyFakeCapPhep() {
        if (this.isLoading || this.isConverting) return;
        this.isLoading = true;

        if (this.isKySo) {
            let _license: ILicenseModel = {
                id: this.license.id,
                drugPrecursorLists: this.license.drugPrecursorLists,
                borderGateLists: this.license.borderGateLists,
                document: { id: this.document.id },
                transportationInfo: 'đảm bảo an toàn đi',
                imExportDateAndNumberOfTimes: `từ ${this._datePipe.transform(
                    this.license.imExportStartDate,
                    'dd/MM/yyyy'
                )} đến ngày ${this._datePipe.transform(
                    this.license.imExportEndDate,
                    'dd/MM/yyyy'
                )}`,
                imExportNumberOfTimes: this.license.imExportNumberOfTimes,
                hinhThuc: this.license.hinhThuc,
                loaiHoSo: this.license.loaiHoSo,
                loaiHinh: this.license.loaiHinh,
                expiryDate: this.license.expiryDate,
                issuedByName: this._translocoService.translate(
                    'cucTruongCucHoaChat'
                ),
                governingBodyName:
                    this._translocoService.translate('cucHoaChat'),
                licenseNumber: this.license.expiryDate,
                purpose: this.license.purpose,
                signDate: this.license.signDate,
                loaiGiayToMuaBan: this.license.loaiGiayToMuaBan,
            };

            forkJoin(
                [
                    this._quanLyHoSoService.getFileBase64(this.license.id), //lấy file giấy phép dạng base64

                    this._quanLyHoSoService.getSignatureInformationByUser(), // lấy thông tin chữ ký số của user (ảnh chữ ký)
                ],
                (responseFile: any, responseSignatureInfor: any) => {
                    return {
                        fileBase64: responseFile?.data,
                        signatureInfo: responseSignatureInfor?.data,
                    };
                }
            ).subscribe({
                next: (response) => {
                    this.isLoading = false;
                    if (!response.signatureInfo) {
                        this._toast.error(
                            this._translocoService.translate(
                                'loiThongTinKySoNguoiDung'
                            )
                        );
                        this.changeDetectorRef.markForCheck();
                        return;
                    }

                    let _obj2: any = {
                        documentId: this.document.id,
                        action: this.actionKey,
                        license: _license,
                        nextUserId: this.selectedUser?.id,
                        reason: this.xuLyForm.get('reason').value,

                        licenseSignedBase64: response.fileBase64.base64Content,
                    };
                    if (this.fileBase64) {
                        _obj2.documentAttachmentHistoryDTO = {
                            fileName: this.fileName,
                            fileBase64Content: this.fileBase64.split(',')[1],
                        };
                    }
                    this.isLoading = true;
                    this._quanLyHoSoService
                        .processDocument(_obj2) // gửi lại server
                        .subscribe((result) => {
                            if (result.status) {
                                this.isLoading = false;
                                this._toast.success(result.message);
                                // if (this.isView) {
                                this.closePopup(true);
                                // } else {
                                //     this.closePopup(false);
                                // }
                            }
                        });
                },
                error: (err) => {
                    this.isLoading = false;
                    this._toast.error(err.error.detail);
                    this.changeDetectorRef.markForCheck();
                },
            });
            return;
        }

        if (this.xuLyForm.invalid) {
            this._toast.error(
                this._translocoService.translate('vuiLongNhapLyDo')
            );
            this.isLoading = false;
            return;
        }
        this.saveReasonToLocalStorage(this.xuLyForm.get('reason').value);

        let _obj = this.data.obj;
        _obj.reason = this.xuLyForm.get('reason').value;
        if (this.selectedUser) {
            _obj.nextUserId = this.selectedUser?.id;
        }
        if (this.fileBase64) {
            _obj.documentAttachmentHistoryDTO = {
                fileName: this.fileName,
                fileBase64Content: this.fileBase64.split(',')[1],
            };
        }
        this._quanLyHoSoService.processDocument(_obj).subscribe({
            next: (result) => {
                this.isLoading = false;
                if (result.data) {
                    this._toast.success(result.message);
                } else {
                    this._toast.error(result.messge);
                }
                this.closePopup(result);
            },
            error: (err) => {
                this.isLoading = false;
                this.closePopup(false);

                if (err.error && err.error.detail) {
                    this._toast.error(err.error.detail);
                } else {
                    console.error('No detail available for this error.');
                }
            },
        });
    }
    btnXuLy() {
        if (this.isLoading || this.isConverting) return;
        this.isLoading = true;

        if (this.isKySo) {
            let _license: ILicenseModel = {
                id: this.license.id,
                drugPrecursorLists: this.license.drugPrecursorLists,
                borderGateLists: this.license.borderGateLists,
                document: { id: this.document.id },
                transportationInfo: 'đảm bảo an toàn đi',
                imExportDateAndNumberOfTimes: `từ ${this._datePipe.transform(
                    this.license.imExportStartDate,
                    'dd/MM/yyyy'
                )} đến ngày ${this._datePipe.transform(
                    this.license.imExportEndDate,
                    'dd/MM/yyyy'
                )}`,
                imExportNumberOfTimes: this.license.imExportNumberOfTimes,
                hinhThuc: this.license.hinhThuc,
                loaiHoSo: this.license.loaiHoSo,
                loaiHinh: this.license.loaiHinh,
                expiryDate: this.license.expiryDate,
                issuedByName: this._translocoService.translate(
                    'cucTruongCucHoaChat'
                ),
                governingBodyName:
                    this._translocoService.translate('cucHoaChat'),
                licenseNumber: this.license.expiryDate,
                purpose: this.license.purpose,
                signDate: this.license.signDate,
                loaiGiayToMuaBan: this.license.loaiGiayToMuaBan,
            };

            forkJoin(
                [
                    this._quanLyHoSoService.getFileBase64(this.license.id), //lấy file giấy phép dạng base64
                    this._httpClient.get(
                        'http://localhost:6704/api/mobi/getcert?mst='
                    ), // lấy thông tin chữ ký trog usb
                    this._quanLyHoSoService.getSignatureInformationByUser(), // lấy thông tin chữ ký số của user (ảnh chữ ký)
                ],
                (
                    responseFile: any,
                    responseSignToken: any,
                    responseSignatureInfor: any
                ) => {
                    return {
                        fileBase64: responseFile?.data,
                        Serial: responseSignToken?.Serial,
                        signatureInfo: responseSignatureInfor?.data,
                    };
                }
            ).subscribe({
                next: (response) => {
                    this.isLoading = false;
                    if (!response.Serial) {
                        this._toast.error(
                            this._translocoService.translate(
                                'loiThongTinChuKySo'
                            )
                        );
                        this.changeDetectorRef.markForCheck();
                        return;
                    }
                    if (!response.signatureInfo) {
                        this._toast.error(
                            this._translocoService.translate(
                                'loiThongTinKySoNguoiDung'
                            )
                        );
                        this.changeDetectorRef.markForCheck();
                        return;
                    }
                    var dataSign = {
                        fileData: response.fileBase64.base64Content,
                        certSerial: response.Serial,
                        signDate: null,
                        fieldName: '',
                        typeSign: '4',
                        page: `${1}`,
                        px: 0,
                        py:
                            response.fileBase64.pageInfoDtoList[0].pageHeight -
                            response.signatureInfo.imageHeight,
                        pw: response.signatureInfo.imageWidth,
                        ph: response.fileBase64.pageInfoDtoList[0].pageHeight,
                        imageData: response.signatureInfo.imageSignBase64,
                    }; // set vị trí thông tin file chữ ký
                    this._httpClient
                        .post(
                            `http://localhost:6704/api/mobi/signpdf`,
                            dataSign
                        ) // ký (nhét chữ ký vào ảnh cần ký)
                        .subscribe((response: any) => {
                            let _obj2: any = {
                                documentId: this.document.id,
                                action: this.actionKey,
                                license: _license,
                                nextUserId: this.selectedUser?.id,
                                reason: this.xuLyForm.get('reason').value,

                                licenseSignedBase64: response.FileDataSigned,
                            };
                            if (this.fileBase64) {
                                _obj2.documentAttachmentHistoryDTO = {
                                    fileName: this.fileName,
                                    fileBase64Content:
                                        this.fileBase64.split(',')[1],
                                };
                            }
                            this._quanLyHoSoService
                                .processDocument(_obj2) // gửi lại server
                                .subscribe((result) => {
                                    if (result.status) {
                                        this.isLoading = false;
                                        this._toast.success(result.message);
                                        // if (this.isView) {
                                        this.closePopup(true);
                                        // } else {
                                        //     this.closePopup(false);
                                        // }
                                    }
                                });
                        });
                },
                error: (err) => {
                    this.isLoading = false;
                    this._toast.error(err.error.detail);
                    this.changeDetectorRef.markForCheck();
                },
            });
            return;
        }

        if (this.xuLyForm.invalid) {
            this._toast.error(
                this._translocoService.translate('vuiLongNhapLyDo')
            );
            this.isLoading = false;
            return;
        }
        this.saveReasonToLocalStorage(this.xuLyForm.get('reason').value);

        let _obj = this.data.obj;
        _obj.reason = this.xuLyForm.get('reason').value;
        if (this.selectedUser) {
            _obj.nextUserId = this.selectedUser?.id;
        }
        if (this.fileBase64) {
            _obj.documentAttachmentHistoryDTO = {
                fileName: this.fileName,
                fileBase64Content: this.fileBase64.split(',')[1],
            };
        }
        this._quanLyHoSoService.processDocument(_obj).subscribe({
            next: (result) => {
                this.isLoading = false;
                if (result.data) {
                    this._toast.success(result.message);
                } else {
                    this._toast.error(result.messge);
                }
                this.closePopup(result);
            },
            error: (err) => {
                this.isLoading = false;
                this.closePopup(false);

                if (err.error && err.error.detail) {
                    this._toast.error(err.error.detail);
                } else {
                    console.error('No detail available for this error.');
                }
            },
        });
    }
    eventUpload(event) {
        this.isConverting = true;
        const file: File = event.target.files[0];
        if (file) {
            const fileSizeInMB = file.size / 1024 / 1024; // Kích thước tệp tính bằng MB
            if (fileSizeInMB > this.maxSizeInMB) {
                // Nếu kích thước tệp lớn hơn mức cho phép, hiển thị lỗi
                this.fileSizeError = true;
            } else {
                // Xử lý tệp nếu hợp lệ
                this.fileSizeError = false;

                this.fileName = file.name ?? '';
                const reader = new FileReader();
                reader.readAsDataURL(event.target.files[0]);
                reader.onload = () => {
                    this.fileBase64 = reader.result;
                    this.isConverting = false;
                    this.changeDetectorRef.markForCheck();
                };
            }
        }
    }

    clearFile(): void {
        this.fileName = null;
        const inputFile = document.querySelector(
            'input[type="file"]'
        ) as HTMLInputElement;
        if (inputFile) {
            inputFile.value = '';
        }
    }
    closePopup(result: any = false) {
        if (this.isLoading) return;
        this.users = [];
        this.dialogRef.close(result);
    }
}

