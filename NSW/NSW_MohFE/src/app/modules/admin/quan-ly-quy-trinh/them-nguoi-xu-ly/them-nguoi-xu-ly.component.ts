import { user } from './../../../../mock-api/common/user/data';
import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    Inject,
    ViewChild,
} from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { QuanLyQuyTrinhService } from '../quan-ly-quy-trinh.service';
import { IUserModel } from 'app/models/User.Model';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { takeUntil } from 'rxjs';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { SelectionModel } from '@angular/cdk/collections';
import {
    MatPaginator,
    MatPaginatorModule,
    PageEvent,
} from '@angular/material/paginator';
import { MatRadioModule } from '@angular/material/radio';
import { IUserGroupModel } from 'app/models/UserGroup.Model';
import { MatDrawer, MatSidenavModule } from '@angular/material/sidenav';
import { FormsModule } from '@angular/forms';

@Component({
    selector: 'app-them-nguoi-xu-ly',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTableModule,
        MatRadioModule,
        MatPaginatorModule,
        MatSidenavModule,
        FormsModule,
    ],
    templateUrl: './them-nguoi-xu-ly.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ThemNguoiXuLyComponent extends BaseComponent {
    dataSource = new MatTableDataSource();
    displayColumn: string[] = [
        'stt',
        'userName',
        'email',
        'phoneNumber',
        'select',
    ];
    displayColumnUserGroup: string[] = ['name'];
    users: IUserModel[];
    userGroups: IUserGroupModel[];
    lengthUserGroups: number = 0;
    lengthUsers: number = 0;
    finalSelected: any[] = [];
    stepIndex: number = 0;
    stt: number = 1;
    selectedUserGroup: IUserGroupModel | undefined;
    selectedUser: IUserModel | undefined;
    selection = new SelectionModel<any>(true, []);
    searchUserObj: IUserModel = {};
    @ViewChild('paginator') paginator: MatPaginator;
    @ViewChild('drawerUser', { static: true }) drawerUser: MatDrawer;
    constructor(
        private _quanLyQuyTrinhService: QuanLyQuyTrinhService,
        private dialogRef: MatDialogRef<ThemNguoiXuLyComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        if (this.data.userGroups) {
            this.selectedUserGroup = this.data.userGroups;
            this.selectUserGroup(this.selectedUserGroup);
            this.changeDetectorRef.markForCheck();
        }
        this._quanLyQuyTrinhService.userGroups
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.stt = 1;
                    this.userGroups = response.data;
                    this.lengthUserGroups = response.totalRecord;
                    if (this.data.users) {
                        this.selectedUser = this.data.users;
                    }
                } else {
                    this.userGroups = [];
                    this.lengthUserGroups = 0;
                }
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyQuyTrinhService.users
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((users: any) => {
                if (users.status) {
                    this.stt = 1;
                    this.users = users.data.filter((ele: any) => {
                        ele.stt = this.stt;
                        this.stt++;
                        ele.stepInProcesses = [];
                        ele.role = null;
                        return ele;
                    });
                    this.lengthUsers = users.totalRecord;
                    this.dataSource = new MatTableDataSource(this.users);
                } else {
                    this.dataSource = new MatTableDataSource([]);
                    this.lengthUsers = 0;
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    selectUserGroup(userGroup: IUserGroupModel) {
        this.selectedUserGroup = userGroup;
        this.searchAllUserByUserGroup({
            pageIndex: 0,
            pageSize: 10,
            length: 10,
        });
        this.drawerUser.open();
    }
    selectUser(user: IUserModel) {
        this.selectedUser = user;
    }
    btnSave() {
        if (!this.selectedUserGroup?.id || !this.selectedUser?.id) {
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }
        let arrData = {
            user: this.selectedUser,
            userGroup: this.selectedUserGroup,
        };
        this.closeModal(arrData);
    }
    closeModal(result: any = false) {
        this.dialogRef.close(result);
    }
    nextStep() {
        this.stepIndex++;
        this.searchAllUserByUserGroup({
            pageIndex: 0,
            pageSize: 10,
            length: 10,
        });
    }
    searchAllUserByUserGroup(event: PageEvent, sort?: string) {
        this._quanLyQuyTrinhService
            .getUserByUserGroup(
                this.selectedUserGroup.id,
                this.searchUserObj,
                event,
                sort
            )
            .subscribe();
    }
    searchAllUserGroup(event: PageEvent) {
        this._quanLyQuyTrinhService.getUserGroups({}, event).subscribe();
    }
}
