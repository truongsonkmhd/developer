import { CommonModule } from '@angular/common';
import { Component, ElementRef, ViewChild } from '@angular/core';
import {
    FormBuilder,
    FormControl,
    UntypedFormGroup,
    Validators,
} from '@angular/forms';
import { MatDrawerToggleResult } from '@angular/material/sidenav';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IUserModel } from 'app/models/User.Model';
import { QuanLyNguoiDungService } from '../quan-ly-nguoi-dung.service';
import { DanhSachNguoiDungComponent } from '../danh-sach-nguoi-dung/danh-sach-nguoi-dung.component';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { MatDialog } from '@angular/material/dialog';
import { takeUntil, map, filter, debounceTime } from 'rxjs';
import { RouterLink } from '@angular/router';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatSelectModule } from '@angular/material/select';
import { MatTabsModule } from '@angular/material/tabs';
import { MatSliderModule } from '@angular/material/slider';
import { ImageResizeService } from 'app/services/image-resize.service';
import { ViewChuKySoComponent } from 'app/common/view-chu-ky-so/view-chu-ky-so.component';
import { IChucDanhModel } from 'app/models/ChucDanh.Model';
@Component({
    selector: 'app-detail-nguoi-dung',
    templateUrl: './detail-nguoi-dung.component.html',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        RouterLink,
        MatTooltipModule,
        MatSelectModule,
        MatTabsModule,
        MatSliderModule,
    ],
})
export class DetailNguoiDungComponent extends BaseComponent {
    @ViewChild('inputFile') inputFile: ElementRef;
    editMode: boolean = false;
    isLoading: boolean = false;
    isUploading: boolean = false;
    userForm: UntypedFormGroup;
    user: IUserModel;
    users: IUserModel[] = [];
    roles: any[] = [];
    ranks: IChucDanhModel[] = [];
    tyLePhanTram = new FormControl(100);
    resizedImageBase64: string | null = null;
    defaultWidth: number = 300;
    defaultHeight: number = 0;
    signatureInformation: any = {};
    resizeWidth: number = 300;
    resizeHeight: number = 0;
    base64Image: any;
    prefixFileBase64: string = 'data:image/png;base64,';
    constructor(
        private _quanLyNguoiDungService: QuanLyNguoiDungService,
        private _danhSachNguoiDungComponent: DanhSachNguoiDungComponent,
        private _el: ElementRef,
        private imageResizeService: ImageResizeService,
        private _formBuilder: FormBuilder,
        private _dialog: MatDialog
    ) {
        super();
        this.editMode =
            this._route.snapshot.queryParamMap.get('editMode') == 'true'
                ? true
                : false;
    }
    ngOnInit(): void {
        this._danhSachNguoiDungComponent._detailDrawer.open();
        this.userForm = this._formBuilder.group({
            id: [null],
            userName: ['', [Validators.required]],
            fullName: ['', [Validators.required]],
            email: ['', [Validators.email]],
            phoneNumber: [''],
            roles: [[], [Validators.required]],
            rank: [[], [Validators.required]],
        });
        this._quanLyNguoiDungService.editMode
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((editMode) => {
                this.editMode = editMode;
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyNguoiDungService.user
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response) {
                    this._danhSachNguoiDungComponent._detailDrawer.open();
                    this.editMode =
                        this._route.snapshot.queryParamMap.get('editMode') ==
                        'true'
                            ? true
                            : false;
                    if (response.data) {
                        this.user = response.data;
                        let _arrRole = [];
                        this.user.roles.forEach((ele) => {
                            _arrRole.push(ele.id);
                        });
                        this.userForm.patchValue({
                            fullName: this.user.fullName,
                            email: this.user.email,
                            phoneNumber: this.user.phoneNumber,
                            userName: this.user.userName,
                            roles: _arrRole,
                            rank: this.user?.rank?.id,
                        });
                        this._quanLyNguoiDungService
                            .getSignatureInformationByUser(this.user.id)
                            .subscribe((result) => {
                                if (result.data) {
                                    this.signatureInformation = result.data;
                                    this.base64Image = this.resizedImageBase64 =
                                        this.prefixFileBase64 +
                                        this.signatureInformation
                                            .imageSignBase64;
                                    this.defaultHeight = this.resizeHeight =
                                        this.signatureInformation.imageHeight;
                                    this.defaultWidth = this.resizeWidth =
                                        this.signatureInformation.imageWidth;
                                } else {
                                    this.signatureInformation = {};
                                    this.resizedImageBase64 = null;
                                    this.base64Image = null;
                                }
                                this.changeDetectorRef.markForCheck();
                            });
                    }
                } else {
                    this.userForm.patchValue({
                        name: '',
                    });
                }
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyNguoiDungService
            .searchRole()
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response) => {
                if (response?.status) {
                    this.roles = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
        this._quanLyNguoiDungService
            .searchRanks()
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response) => {
                if (response?.status) {
                    this.ranks = response.data;
                    this.changeDetectorRef.markForCheck();
                }
            });
        this.tyLePhanTram.valueChanges
            .pipe(debounceTime(300))
            .subscribe(async (newValue) => {
                this.resizeHeight = (this.defaultHeight * newValue) / 100;
                this.resizeWidth = (this.defaultWidth * newValue) / 100;

                this.resizedImageBase64 = await this.imageResizeService
                    .resizeBase64Image(
                        this.base64Image,
                        this.resizeWidth,
                        this.resizeHeight
                    )
                    .toPromise();
            });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }

    btnSave() {
        let _user: IUserModel = this._api.getValue(this.userForm, [
            { name: 'fullName', type: 'string' },
            { name: 'userName', type: 'string' },
            { name: 'email', type: 'string' },
            { name: 'phoneNumber', type: 'string' },
        ]);
        if(_user.userName.length > 50)
        {
            return this._toast.error(this._translocoService.translate("lengOfUsernameNotOver50"))
        }
        if(_user.fullName.length >100) {
            return this._toast.error(this._translocoService.translate("lengOfFullnameNotOver100"))
        }
        if (this.userForm.invalid) {
            for (const key of Object.keys(this.userForm.controls)) {
                if (this.userForm.controls[key].invalid) {
                    const eleInvalid = this._el.nativeElement.querySelector(
                        `[formControlName='${key}']`
                    );

                    if (
                        key === 'email' &&
                        this.userForm.controls[key].errors?.['email']
                    ) {
                        eleInvalid.focus();
                        return this._toast.error('Email sai định dạng');
                    }

                    eleInvalid.focus();
                    return this._toast.error(
                        this._translocoService.translate('invalid')
                    );
                }
            }
        }

        if (
            !this.userForm.get('roles').value.length ||
            _user.userName == '' ||
            _user.fullName == ''
        ) {
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }

        if (this.isLoading) return;
        this.isLoading = true;

        _user.isDeleted = false;
        _user.roles = this.userForm
            .get('roles')
            ?.value.map((ele) => ({ id: ele }));
        _user.rank = { id: this.userForm.get('rank')?.value };

        if (this.user?.id) {
            _user.id = this.user.id;
            this._quanLyNguoiDungService.updateUser(_user).subscribe({
                next: (response) => {
                    this.processSucess(response);
                },
                error: (err) => {
                    this.isLoading = false;
                    this._danhSachNguoiDungComponent.isCreating = false;
                    this.handleError(err);
                },
            });
        } else {
            this._quanLyNguoiDungService.createUser(_user).subscribe({
                next: (response) => {
                    this.processSucess(response);
                },
                error: (err) => {
                    this.isLoading = false;
                    this._danhSachNguoiDungComponent.isCreating = false;
                    this.handleError(err);
                },
            });
        }
    }

    private handleError(err: any) {
        if (err.error && err.error.detail) {
            const errorMessageMatch = err.error.detail.match(/"([^"]*)"/);
            const errorMessage = errorMessageMatch
                ? errorMessageMatch[1]
                : err.error.detail;
            this._toast.error(this._translocoService.translate(errorMessage));
        } else {
            this._toast.error(this._translocoService.translate('server_error'));
        }
    }

    btnSaveSignatureInfo() {
        if (!this.user || !this.user.id) {
            return this._toast.error(
                this._translocoService.translate('invalidUser')
            );
        }
        this.btnSave();
        let _signatureInfo: any = {
            imageWidth: this.resizeWidth,
            imageHeight: this.resizeHeight,
            imageSignBase64: this.resizedImageBase64.split(
                'data:image/png;base64,'
            )[1],
            user: {
                id: this.user.id,
            },
        };
        this.isUploading = false;
        if (this.signatureInformation.id) {
            _signatureInfo.id = this.signatureInformation.id;
            this._quanLyNguoiDungService
                .updateSignature(_signatureInfo)
                .subscribe((response) => {
                    if (response) {
                        this._toast.success(
                            this._translocoService.translate('success')
                        );
                    } else {
                        this._toast.error(response.message);
                    }
                });
        } else {
            this._quanLyNguoiDungService
                .saveSignature(_signatureInfo)
                .subscribe((response) => {
                    if (response) {
                        this._toast.success(
                            this._translocoService.translate('success')
                        );
                    } else {
                        this._toast.error(response.message);
                    }
                });
        }
    }
    btnXemTruocChuKySo() {
        const dialogRef = this._dialog.open(ViewChuKySoComponent, {
            width: '80vw',
            height: '100vh',
            data: {
                file: this.resizedImageBase64,
                width: this.resizeWidth,
                height: this.resizeHeight,
            },
            panelClass: 'overflow',
        });
        dialogRef.afterClosed().subscribe((result) => {
            console.log('result: ', result);
        });
    }
    processSucess(response) {
        this.isLoading = false;
        this._toast.success(this._translocoService.translate(response.message));
        this._danhSachNguoiDungComponent.isCreating = false;
        this._quanLyNguoiDungService
            .getUsers({}, { pageIndex: 0, pageSize: 10, length: 10 })
            .subscribe();
        this._router.navigate([`/nguoi-dung/`, response.data.id], {
            queryParams: {
                editMode: true,
            },
        });
    }
    sliderChange(event) {
        this.tyLePhanTram.setValue(event.target.value);
    }
    async resizeImage(base64Image: string): Promise<void> {
        try {
            this.resizedImageBase64 = await this.imageResizeService
                .resizeBase64Image(
                    base64Image,
                    this.defaultWidth,
                    this.defaultHeight
                )
                .toPromise();
        } catch (error) {
            console.error('Error resizing image:', error);
        }
    }
    onFileSelected(event: any): void {
        const file = event.target.files[0];
        if (file) {
            this.isUploading = true;
            const img = new Image();
            const reader = new FileReader();
            reader.onload = (e: any) => {
                this.base64Image = e.target.result;
                img.src = e.target.result;
                img.onload = () => {
                    let percent = this.defaultWidth / img.width;
                    this.defaultHeight = img.height * percent;
                    this.resizeHeight = this.defaultHeight;
                    this.resizeWidth = this.defaultWidth;
                    this.resizeImage(this.base64Image);
                };
            };
            reader.readAsDataURL(file);
        }
    }
    clearSignFile() {
        this.inputFile.nativeElement.value = null;
        this.isUploading = false;
        this.base64Image =
            this.prefixFileBase64 + this.signatureInformation.imageSignBase64;
        this.resizeImage(this.base64Image);
    }
    toggleEditMode(): void {
        this.editMode = !this.editMode;
        this._router.navigate(['./'], {
            queryParams: {
                editMode: this.editMode,
            },
            relativeTo: this._route,
        });
        // Mark for check
        this.changeDetectorRef.markForCheck();
    }
    closeDrawer(): Promise<MatDrawerToggleResult> {
        this._danhSachNguoiDungComponent.isCreating = false;
        return this._danhSachNguoiDungComponent._detailDrawer.close();
    }
}
