import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, ElementRef, Inject, type OnInit } from '@angular/core';
import { FormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IUserModel } from 'app/models/User.Model';
import { takeUntil } from 'rxjs';

@Component({
    selector: 'app-thong-tin-ca-nhan',
    standalone: true,
    imports: [CommonModule, ShareModule],
    templateUrl: './thong-tin-ca-nhan.component.html',
    styleUrls: ['./thong-tin-ca-nhan.component.scss'],
    providers: [
        // {
        //     provide: HTTP_INTERCEPTORS,
        //     useFactory: authInterceptor,
        //     multi: true,
        // },
    ],
})
export class ThongTinCaNhanComponent extends BaseComponent implements OnInit {
    userEdit: IUserModel;
    userForm: UntypedFormGroup;
    constructor(
        private _dialogRef: MatDialogRef<ThongTinCaNhanComponent>,
        private _formBuilder: FormBuilder,
        private _httpClient: HttpClient,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private ele: ElementRef
    ) {
        super();
    }
    ngOnInit(): void {
        this.userForm = this._formBuilder.group({
            email: [''],
            password: [
                '',
                [Validators.minLength(6), Validators.maxLength(100)],
            ],
            phoneNumber: [''],
            avatar: [''],
            oldPassword: [
                '',
                [Validators.minLength(6), Validators.maxLength(100)],
            ],
        });
        this.getUserInfo();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    getUserInfo() {
        this._httpClient
            .get(this._api.getInfoUserById(this.data?.id))
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((resUser: any) => {
                if (resUser) {
                    this.userEdit = resUser.data;
                    this.setValueForm(this.userEdit);
                }
            });
    }
    setValueForm(data: IUserModel) {
        this.userForm.patchValue({
            email: data?.email,
            phoneNumber: data?.phoneNumber,
            avatar: data?.avatar,
        });
        this.changeDetectorRef.markForCheck();
    }
    btnSave() {
        if (this.userForm.invalid) {
            // for (const key of Object.keys(this.userForm.controls)) {
            //     if (this.userForm.controls[key].invalid) {
            //         const invalidEle = this.ele.nativeElement.querySelector(
            //             `[formControlName='${key}']`
            //         );
            //         invalidEle.focus();
            //         this._toast.error(
            //             this._translocoService.translate('invalid')
            //         );
            //         return;
            //     }
            // }
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }

        let _obj: any = this._api.getValue(this.userForm, [
            {
                name: 'email',
            },
            {
                name: 'phoneNumber',
            },
            {
                name: 'oldPassword',
            },
            {
                name: 'password',
            },
        ]);

        if (_obj.password?.trim() == '' || _obj.oldPassword?.trim() == '') {
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }
        if (
            _obj.password?.trim().length < 6 ||
            _obj.oldPassword?.trim().length < 6 ||
            _obj.password?.trim().length > 100 ||
            _obj.oldPassword?.trim().length > 100
        ) {
            return this._toast.error(
                this._translocoService.translate('passwordLengthValid')
            );
        }
        _obj = { ...this.userEdit, ..._obj };
        this._httpClient
            .put(this._api.updateUserInfo(this.userEdit.id), _obj)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe({
                next: (response: any) => {
                    if (response.status) {
                        this._toast.success(
                            this._translocoService.translate('success')
                        );
                    }
                },
                error: (err) => {
                    this._toast.error(err.error.detail);
                },
            });
    }
    btnClosePopup(result: any = false) {
        this._dialogRef.close(result);
    }
}
