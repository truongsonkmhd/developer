import { messages } from './../../../../mock-api/common/messages/data';
import {
    ChangeDetectionStrategy,
    Component,
    ElementRef,
    ViewEncapsulation,
} from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { DanhSachNhomNguoiDungComponent } from '../danh-sach-nhom-nguoi-dung/danh-sach-nhom-nguoi-dung.component';
import { MatDrawerToggleResult } from '@angular/material/sidenav';
import { IUserGroupModel } from 'app/models/UserGroup.Model';
import { QuanLyNhomNguoiDungService } from '../quan-ly-nhom-nguoi-dung.service';
import { takeUntil } from 'rxjs';
import { CommonModule } from '@angular/common';
import { ShareModule } from 'app/core/share.module';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink } from '@angular/router';
import {
    FormBuilder,
    FormsModule,
    ReactiveFormsModule,
    UntypedFormGroup,
    Validators,
} from '@angular/forms';
import { MatSelectModule } from '@angular/material/select';
import { IUserModel } from 'app/models/User.Model';
import { HttpClient } from '@angular/common/http';
import { MatDialog } from '@angular/material/dialog';
import { ChonNguoiDungComponent } from 'app/common/chon-nguoi-dung/chon-nguoi-dung.component';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { MatTableModule } from '@angular/material/table';
import { DetailErrorNhomNguoiDungComponent } from './detail-error-nhom-nguoi-dung/detail-error-nhom-nguoi-dung.component';

@Component({
    selector: 'app-detail-nhom-nguoi-dung',
    templateUrl: './detail-nhom-nguoi-dung.component.html',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTooltipModule,
        RouterLink,
        FormsModule,
        ReactiveFormsModule,
        MatSelectModule,
        MatTableModule,
        MatTooltipModule,
    ],
    encapsulation: ViewEncapsulation.None,
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DetailNhomNguoiDungComponent extends BaseComponent {
    displayColumn: string[] = [
        'stt',
        'fullName',
        'phoneNumber',
        'email',
        'thaotac',
    ];
    editMode: boolean = false;
    isLoading: boolean = false;
    userGroupForm: UntypedFormGroup;
    userGroup: IUserGroupModel;
    users: IUserModel[] = [];
    constructor(
        private _quanLyNhomNguoiDungService: QuanLyNhomNguoiDungService,
        private _danhSachNhomNguoiDungComponent: DanhSachNhomNguoiDungComponent,
        private _fuseConfirmService: FuseConfirmationService,
        private _formBuilder: FormBuilder,
        private _el: ElementRef,
        private _dialog: MatDialog
    ) {
        super();
        this.editMode =
            this._route.snapshot.queryParamMap.get('editMode') == 'true'
                ? true
                : false;
    }
    ngOnInit(): void {
        this._danhSachNhomNguoiDungComponent._detailDrawer.open();
        this.userGroupForm = this._formBuilder.group({
            id: [''],
            code: ['', [Validators.required]],
            name: ['', [Validators.required]],
        });
        this._quanLyNhomNguoiDungService.editMode
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((editMode) => {
                this.editMode = editMode;
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyNhomNguoiDungService.userGroup
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response) {
                    this._danhSachNhomNguoiDungComponent._detailDrawer.open();
                    if (response.data) {
                        this.userGroup = response.data;
                        this.userGroupForm.patchValue({
                            code: this.userGroup.code,
                            name: this.userGroup.name,
                        });
                        let stt = 1;
                        this.users = this.userGroup.users.filter((ele: any) => {
                            ele.stt = stt;
                            stt++;
                            return ele;
                        });
                    }
                } else {
                    this.userGroupForm.patchValue({
                        name: '',
                    });
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    btnSave() {
        let _userGroup: IUserGroupModel = this._api.getValue(
            this.userGroupForm,
            [
                {
                    name: 'code',
                    type: 'string',
                },
                {
                    name: 'name',
                    type: 'string',
                },
            ]
        );
        for (const key of Object.keys(_userGroup)) {
            if (_userGroup[key] == '') {
                return this._toast.error(
                    this._translocoService.translate('invalid')
                );
            }
        }
        if (this.userGroupForm.invalid) {
            for (const key of Object.keys(this.userGroupForm.controls)) {
                if (
                    this.userGroupForm.controls[key].invalid ||
                    this.userGroupForm.controls[key].value.trim() == ''
                ) {
                    const eleInvalid = this._el.nativeElement.querySelector(
                        `[formControlName='${key}']`
                    );
                    eleInvalid.focus();
                    return;
                }
            }
        }
        if (this.isLoading) return;
        this.isLoading = true;
        _userGroup.users = this.users;
        _userGroup.isDeleted = false;
        if (this.userGroup?.id) {
            _userGroup.id = this.userGroup.id;
            this._quanLyNhomNguoiDungService
                .updateUserGroup(_userGroup)
                .subscribe({
                    next: (response) => {
                        this.processSucess(response);
                    },
                    error: (err) => {
                        this.isLoading = false;
                        this._danhSachNhomNguoiDungComponent.isCreating = false;
                        this._toast.error(err.message);
                    },
                });
        } else {
            this._quanLyNhomNguoiDungService
                .createUserGroup(_userGroup)
                .subscribe({
                    next: (response) => {
                        this.processSucess(response);
                    },
                    error: (err) => {
                        this.isLoading = false;
                        this._danhSachNhomNguoiDungComponent.isCreating = false;
                        this._toast.error(err.message);
                    },
                });
        }
    }

    processSucess(response) {
        let successMessage = response.message;
        let dataMessage = response.data;
        if (
            dataMessage.defaultUserNames &&
            Array.isArray(dataMessage.defaultUserNames) &&
            dataMessage.defaultUserNames.length > 0
        ) {
            this._dialog
                .open(DetailErrorNhomNguoiDungComponent, {
                    width: '80vw',
                    data: { data: dataMessage },
                    disableClose: true,
                    panelClass: 'overflow-auto',
                })
                .afterClosed()
                .subscribe((result) => {
                    if (result) {
                        this._quanLyNhomNguoiDungService.userGroup
                            .pipe(takeUntil(this._unsubscribeAll))
                            .subscribe((response: any) => {
                                if (response) {
                                    this._danhSachNhomNguoiDungComponent._detailDrawer.open();
                                    if (response.data) {
                                        this.userGroup =
                                            dataMessage.userGroupDTO;
                                        this.userGroupForm.patchValue({
                                            code: this.userGroup.code,
                                            name: this.userGroup.name,
                                        });
                                        let stt = 1;
                                        this.users =
                                            dataMessage.allUsers.filter(
                                                (ele: any) => {
                                                    ele.stt = stt;
                                                    stt++;
                                                    return ele;
                                                }
                                            );
                                    }
                                } else {
                                    this.userGroupForm.patchValue({
                                        name: '',
                                    });
                                }
                                this.changeDetectorRef.markForCheck();
                            });
                    }
                });
        } else {
            this._toast.success(successMessage);
        }
        this._danhSachNhomNguoiDungComponent.isCreating = false;
        this._quanLyNhomNguoiDungService
            .getUserGroups({}, { pageIndex: 0, pageSize: 10, length: 10 })
            .subscribe();
        this.isLoading = false;
        if (response.data.id) {
            this._router.navigate([`/nhom-nguoi-dung/`, response.data.id]);
        }
    }

    clickChonUser() {
        const dialogRef = this._dialog.open(ChonNguoiDungComponent, {
            width: '50vw',
            panelClass: 'overflow-auto',
            data: { users: this.users },
        });
        dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                let stt = 1;
                this.users = result
                    .filter((ele) => ele !== undefined && ele !== null)
                    .map((ele) => {
                        ele.stt = stt;
                        stt++;
                        return ele;
                    });
                this.changeDetectorRef.markForCheck();
            }
        });
    }

    clickToDelete(userGroup: IUserGroupModel) {
        const dialogRef = this._fuseConfirmService.open({
            title: this._translocoService.translate('banCoChacChan'),
            message: userGroup.name,
            icon: {
                color: 'warn',
            },
            actions: {
                confirm: {
                    label: this._translocoService.translate('dongY'),
                },
            },
        });
        dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this._quanLyNhomNguoiDungService
                    .deleteUserGroup(userGroup.id)
                    .subscribe({
                        next: (response) => {
                            if (response) {
                                this._toast.success(
                                    this._translocoService.translate('success')
                                );
                                this._quanLyNhomNguoiDungService
                                    .getUserGroups(
                                        {},
                                        {
                                            pageIndex: 0,
                                            pageSize: 10,
                                            length: 10,
                                        }
                                    )
                                    .subscribe();
                                this.closeDrawer();
                            }
                        },
                    });
            }
        });
    }
    clickToRemoveUser(index: number) {
        // this.userGroup.users.splice(index, 1);
        let _arr = Object.assign([], this.users);
        _arr.splice(index, 1);
        this.users = _arr;
        this.changeDetectorRef.markForCheck();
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
        this._danhSachNhomNguoiDungComponent.isCreating = false;
        return this._danhSachNhomNguoiDungComponent._detailDrawer.close();
    }
}
