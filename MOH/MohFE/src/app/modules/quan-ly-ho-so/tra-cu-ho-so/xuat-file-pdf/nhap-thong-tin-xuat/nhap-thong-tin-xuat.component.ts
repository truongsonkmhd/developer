import { SelectionModel } from '@angular/cdk/collections';
import { CommonModule, DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, Inject } from '@angular/core';
import { UntypedFormGroup, FormBuilder, FormControl } from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { UserService } from 'app/core/user/user.service';
import { IDocumentModel } from 'app/models/Document.Model';
import { IDrugPrecursorModel } from 'app/models/DrugPrecursor.Model';
import { ILicenseModel } from 'app/models/Licenses.Model';
import { IUserModel } from 'app/models/User.Model';
import { IUserGroupModel } from 'app/models/UserGroup.Model';
import { QuanLyHoSoService } from 'app/modules/quan-ly-ho-so/quan-ly-ho-so.service';
import { forkJoin, of, takeUntil, tap, throwError } from 'rxjs';
import { debounceTime } from 'rxjs/operators';

@Component({
    selector: 'app-popup-nhap-thong-tin-xuat',
    templateUrl: './nhap-thong-tin-xuat.component.html',
    styleUrls: ['./nhap-thong-tin-xuat.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatAutocompleteModule,
        MatProgressSpinnerModule,
        MatTooltipModule,
    ],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopupNhapThongTinXuatBCAComponent extends BaseComponent {
    isLoading: boolean = false;
    idUserGroup: string = '';
    isHideSelectNextUser: boolean = false;
    isKySo: boolean = false;
    isConverting: boolean = false;
    fileBase64: any;
    fileName: string = '';
    users: IUserModel[] = [];
    searchUserObj = new FormControl(null);
    selectedUser: IUserModel;
    title: string = '';
    pageIndex: number = 0;
    xuLyForm: UntypedFormGroup;
    license: ILicenseModel | undefined;
    document: IDocumentModel;
    actionKey: string = '';
    isView: boolean = false;
    userInfo: IUserModel;
    selection = new SelectionModel<any>(true, []);
    searchUser: IUserModel = {};

    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private dialogRef: MatDialogRef<PopupNhapThongTinXuatBCAComponent>,
        private _formBuilder: FormBuilder,
        private _httpClient: HttpClient,
        private _datePipe: DatePipe,
        private _userService: UserService,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.xuLyForm = this._formBuilder.group({
            // soCongVan: new FormControl('', []),
            selectedUser: new FormControl('', []),
        });
        this.getUsers({ pageIndex: 0, pageSize: 999, length: 10 });

        this.xuLyForm
            .get('selectedUser')
            ?.valueChanges.pipe(debounceTime(300))
            .subscribe((value) => {
                this.getUsers(value);
            });
    }

    getUsers(event: PageEvent) {
        this.searchUser = {
            fullName: this.xuLyForm.get('selectedUser')?.value,
            email: this.xuLyForm.get('selectedUser')?.value,
            phoneNumber: this.xuLyForm.get('selectedUser')?.value,
            userName: this.xuLyForm.get('selectedUser')?.value,
        };

        this._httpClient
            .post(this._api.ds_searchUsers(event), this.searchUser)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.users = response.data;

                    if (this.data?.users && Array.isArray(this.data.users)) {
                        this.data.users.forEach((ele) => {
                            if (ele?.id) {
                                this.selection.select(ele.id);
                            }
                        });
                    }
                } else {
                }
                this.changeDetectorRef.markForCheck();
            });
    }

    closePopup(result: any = false) {
        if (this.isLoading) return;
        this.users = [];
        this.dialogRef.close(result);
    }

    btnXuLy() {
        // const soCongVan = this.xuLyForm.get('soCongVan')?.value;
        const selectedUser = this.userInfo;
        if (!selectedUser) {
            // if (!soCongVan) {
            //     this._toast.error(
            //         this._translocoService.translate('vuiLongNhapSoCongVan')
            //     );
            // }
            if (!selectedUser) {
                this._toast.error(
                    this._translocoService.translate('vuiLongChonUser')
                );
            }
            return;
        }
        this.dialogRef.close({ selectedUser });
    }

    selectUser(user: IUserModel) {
        this.userInfo = user;
    }
}
