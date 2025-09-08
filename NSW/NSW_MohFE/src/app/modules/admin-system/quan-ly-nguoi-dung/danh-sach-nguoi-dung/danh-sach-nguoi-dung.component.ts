import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { MatDrawer, MatSidenavModule } from '@angular/material/sidenav';
import { RouterLink, RouterOutlet } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IUserModel } from 'app/models/User.Model';
import { QuanLyNguoiDungService } from '../quan-ly-nguoi-dung.service';
import { takeUntil } from 'rxjs';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { HttpClient } from '@angular/common/http';
import { MatTableModule } from '@angular/material/table';
import { FormControl } from '@angular/forms';
import { MatTooltipModule } from '@angular/material/tooltip';

@Component({
    selector: 'app-danh-sach-nguoi-dung',
    templateUrl: './danh-sach-nguoi-dung.component.html',
    styleUrls: ['./danh-sach-nguoi-dung.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatSidenavModule,
        RouterOutlet,
        RouterLink,
        MatPaginatorModule,
        MatTableModule,
        MatTooltipModule,
    ],
})
export class DanhSachNguoiDungComponent
    extends BaseComponent
    implements OnInit, OnDestroy
{
    @ViewChild('matDrawer', { static: true }) _detailDrawer: MatDrawer;
    displayColumn: string[] = [
        'stt',
        'userName',
        'name',
        'phoneNumber',
        'email',
        'thaotac',
    ];
    isCreating: boolean = false;
    length: number = 0;
    users: IUserModel[] = [];
    selecteduser: IUserModel;
    searchUserObj: IUserModel = {};
    searchUserCtrl = new FormControl('');
    pageIndex: number = 0;
    constructor(
        private _quanLyNguoiDungService: QuanLyNguoiDungService,
        private _fuseConfirm: FuseConfirmationService,
        private _http: HttpClient
    ) {
        super();
        this.pageIndex = this._route.snapshot.queryParamMap.get('pageIndex')
            ? parseInt(this._route.snapshot.queryParamMap.get('pageIndex'))
            : 0;
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this._quanLyNguoiDungService.users
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((result: any) => {
                if (result.status) {
                    this.isCreating = false;
                    this.length = result.totalRecord;
                    let i = 1;
                    this.users = result.data.filter((ele) => {
                        ele.stt = i;
                        i++;
                        return ele;
                    });
                } else {
                    this.length = 0;
                    this.users = [];
                }
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyNguoiDungService.user
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response) {
                    this.selecteduser = response.data;
                } else {
                    this.selecteduser = null;
                }
                this.changeDetectorRef.markForCheck();
            });

        this._detailDrawer.openedChange.subscribe((opened) => {
            if (!opened) {
                this.selecteduser = null;
                this.changeDetectorRef.markForCheck();
            }
        });
    }
    btnSearch() {
        this.searchUserObj = {
            userName: this.searchUserCtrl.value?.trim(),
            fullName: this.searchUserCtrl.value?.trim(),
            email: this.searchUserCtrl.value?.trim(),
            phoneNumber: this.searchUserCtrl.value?.trim(),
            isDeleted: false,
        };
        this.searchUsers({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    searchUsers(event: PageEvent) {
        this._quanLyNguoiDungService
            .getUsers(this.searchUserObj, event)
            .subscribe();
    }
    btnAddUser() {
        if (this.isCreating) return;
        this.isCreating = true;
        this._quanLyNguoiDungService.editMode.next(true);
        this._quanLyNguoiDungService.user.next(null);
        this._router.navigate(['create'], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    btnSync() {
        this._http
            .post(this._api.as_syncUserFromAD(), {})
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response) => {
                this.btnSearch();
            });
    }
    clickToDetail(user: IUserModel) {
        this.isCreating = false;
        this._quanLyNguoiDungService.editMode.next(false);
        this._router.navigate(['./', user.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: false,
            },
        });
    }
    clickToEdit(user: IUserModel) {
        this._quanLyNguoiDungService.user.next(null);
        this._quanLyNguoiDungService.editMode.next(true);
        this.isCreating = false;
        this._router.navigate(['./', user.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    clickToDelete(user: IUserModel) {
        const dialogRef = this._fuseConfirm.open({
            title: this._translocoService.translate('banCoChacChan'),
            message: user.fullName,
        });
        dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this._quanLyNguoiDungService
                    .deleteUser(user.id)
                    .subscribe((response: any) => {
                        if (response.status) {
                            this._toast.success(
                                this._translocoService.translate(
                                    response.message
                                )
                            );
                            this.onBackdropClicked();
                            this._quanLyNguoiDungService
                                .getUsers(
                                    {},
                                    { pageIndex: 0, pageSize: 10, length: 10 }
                                )
                                .subscribe();
                        }
                    });
            }
        });
    }
    onBackdropClicked() {
        this._router.navigate(['./'], { relativeTo: this._route });
        this.isCreating = false;
        // Mark for check
        this.changeDetectorRef.markForCheck();
    }
    /**
     * Track by function for ngFor loops
     *
     * @param index
     * @param item
     */
    trackByFn(index: number, item: any): any {
        return item.id || index;
    }
}
