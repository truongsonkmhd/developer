import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { result } from 'lodash';
import { CommonModule } from '@angular/common';
import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IUserModel } from 'app/models/User.Model';
import { SelectionModel } from '@angular/cdk/collections';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { HttpClient } from '@angular/common/http';
import { takeUntil } from 'rxjs';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatRadioModule } from '@angular/material/radio';
import { FormControl, FormsModule } from '@angular/forms';

@Component({
    selector: 'app-chon-nguoi-dung',
    templateUrl: './chon-nguoi-dung.component.html',
    styleUrls: ['./chon-nguoi-dung.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatCheckboxModule,
        MatTableModule,
        MatPaginatorModule,
        MatRadioModule,
        FormsModule,
    ],
})
export class ChonNguoiDungComponent extends BaseComponent {
    displayedColumn: string[] = [
        'userName',
        'fullname',
        'email',
        'phoneNumber',
        'select',
    ];
    dataSource = new MatTableDataSource<IUserModel[]>([]);
    length: number = 0;
    listUser: IUserModel[] = [];
    users: IUserModel[];
    searchUser: IUserModel = {};
    selectedUser: any;
    selection = new SelectionModel<any>(true, []);
    searchCtrl = new FormControl('');
    constructor(
        private _dialogRef: MatDialogRef<ChonNguoiDungComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private _httpClient: HttpClient
    ) {
        super();
        this.getUsers({ pageIndex: 0, pageSize: 10, length: 10 });
        this.listUser = Object.assign([], this.data?.users);
    }
    ngOnInit(): void {}
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    getUsers(event: PageEvent) {
        this._httpClient
            .post(this._api.as_searchUsers(event), this.searchUser)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.users = response.data;
                    this.data?.users.forEach((ele) => {
                        if (ele?.id) {
                            this.selection.select(ele.id);
                        }
                    });
                    this.length = response.totalRecord;
                    this.dataSource = new MatTableDataSource(response.data);
                } else {
                    this.dataSource.data = [];
                    this.length = 0;
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    btnSearch() {
        this.searchUser = {
            fullName: this.searchCtrl.value.trim(),
            email: this.searchCtrl.value.trim(),
            phoneNumber: this.searchCtrl.value.trim(),
            userName: this.searchCtrl.value.trim(),
        };
        this.getUsers({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    btnSave() {
        if (this.selection.selected.length == 0) {
            return this._toast.error(
                this._translocoService.translate('validUser')
            );
        }
        this.selectedUser = this.selection.selected.map((ele) => {
            return this.listUser.find((ele1) => ele1.id == ele);
        });
        this.closeDialog(this.selectedUser);
    }
    clickSelectUser(user: IUserModel) {
        if (!this.listUser.find((ele) => ele.id == user.id)?.id) {
            this.listUser.push(user);
        }
        if (this.data?.isSingle) {
            this.selection.clear();
            this.selection.toggle(user.id);
            return;
        }
        this.selection.toggle(user.id);
    }
    closeDialog(result: any = false) {
        this.listUser = [];
        this.data = [];
        this.selection.clear();
        this.changeDetectorRef.markForCheck();
        this._dialogRef.close(result);
    }
}
