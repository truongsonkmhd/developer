import { CommonModule } from '@angular/common';
import { Component, Inject } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { QuanLyQuyTrinhService } from '../quan-ly-quy-trinh.service';
import { IUserGroupModel } from 'app/models/UserGroup.Model';
import { takeUntil } from 'rxjs';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatTableModule } from '@angular/material/table';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { SelectionModel } from '@angular/cdk/collections';
import { TrangThaiHoSo } from 'app/models/Document.Model';
import { FormControl } from '@angular/forms';

@Component({
    selector: 'app-them-nhom-nguoi-dung',
    templateUrl: './them-nhom-nguoi-dung.component.html',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTableModule,
        MatPaginatorModule,
        MatCheckboxModule,
    ],
})
export class ThemNhomNguoiDungComponent extends BaseComponent {
    arrData: IUserGroupModel[] = [];
    displayColumn: string[] = ['stt', 'code', 'name', 'select'];
    lengthUserGroup: number = 0;
    selection = new SelectionModel<any>(true, []);
    searchUserGroupObj: IUserGroupModel = {};
    searchUserGroupCtrl = new FormControl('');
    userGroups: IUserGroupModel[] = [];
    constructor(
        private _quanLyQuyTrinhService: QuanLyQuyTrinhService,
        private _dialogRef: MatDialogRef<ThemNhomNguoiDungComponent>,
        @Inject(MAT_DIALOG_DATA) public data: IUserGroupModel[]
    ) {
        super();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this._quanLyQuyTrinhService.userGroups
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    let i = 1;
                    this.userGroups = response.data.filter((ele) => {
                        ele.stt = i;
                        i++;
                        return ele;
                    });
                    if (this.data) {
                        this.arrData = this.data;
                        this.data.forEach((ele) => {
                            this.selection.select(ele.id);
                        });
                    }
                    this.lengthUserGroup = response.totalRecord;
                } else {
                    this.userGroups = [];
                    this.lengthUserGroup = 0;
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    selectUserGroup(event, userGroup: IUserGroupModel) {
        if (event.checked) {
            if (this.arrData.indexOf(userGroup) < 0) {
                this.arrData.push(userGroup);
            }
        }
    }
    btnSearch() {
        this.searchUserGroupObj = {
            name: this.searchUserGroupCtrl.value?.trim(),
            code: this.searchUserGroupCtrl.value?.trim(),
        };
        this.searchUserGroup({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    searchUserGroup(event: PageEvent) {
        this._quanLyQuyTrinhService
            .getUserGroups(this.searchUserGroupObj, event)
            .subscribe();
    }
    btnSave() {
        let _arrData = this.selection.selected.map((ele) => {
            return this.arrData.find((ele1) => ele1.id == ele);
        });
        this.closePopup(_arrData);
    }
    closePopup(reuslt: any = false) {
        this._dialogRef.close(reuslt);
    }
}
