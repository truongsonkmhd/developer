import { MatTableModule } from '@angular/material/table';
import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    OnDestroy,
    OnInit,
    ViewChild,
    ViewEncapsulation,
} from '@angular/core';
import { MatDrawer, MatSidenavModule } from '@angular/material/sidenav';
import { RouterLink, RouterOutlet } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IUserGroupModel } from 'app/models/UserGroup.Model';
import { QuanLyNhomNguoiDungService } from '../quan-ly-nhom-nguoi-dung.service';
import { pipe, takeUntil } from 'rxjs';
import { MatDialog } from '@angular/material/dialog';
import { take } from 'lodash';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { FormControl } from '@angular/forms';
import { MatTooltipModule } from '@angular/material/tooltip';

@Component({
    selector: 'app-danh-sach-nhom-nguoi-dung',
    templateUrl: './danh-sach-nhom-nguoi-dung.component.html',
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
    encapsulation: ViewEncapsulation.None,
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DanhSachNhomNguoiDungComponent
    extends BaseComponent
    implements OnInit, OnDestroy
{
    @ViewChild('matDrawer', { static: true }) _detailDrawer: MatDrawer;
    displayColumn: string[] = ['stt', 'code', 'name', 'thaotac'];
    isCreating: boolean = false;
    length: number = 0;
    selecteduserGroup: IUserGroupModel;
    searchUserGroupObj: IUserGroupModel = {};
    searchUserGroupCtrl = new FormControl('');
    userGroups: IUserGroupModel[] | [];
    pageIndex: number = 0;
    constructor(
        private _quanLyNhomNguoiDungService: QuanLyNhomNguoiDungService,
        private _fuseConfirmService: FuseConfirmationService,
        private _dialog: MatDialog
    ) {
        super();
        this.pageIndex = this._route.snapshot.queryParamMap.get('pageIndex')
            ? parseInt(this._route.snapshot.queryParamMap.get('pageIndex'))
            : 0;
    }

    ngOnInit(): void {
        this._quanLyNhomNguoiDungService.userGroups
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((result: any) => {
                if (result.status) {
                    this.isCreating = false;
                    this.length = result.totalRecord;
                    let i = 1;
                    this.userGroups = result.data.filter((ele) => {
                        ele.stt = i;
                        i++;
                        return ele;
                    });
                } else {
                    this.userGroups = [];
                    this.length = 0;
                }

                this.changeDetectorRef.markForCheck();
            });
        this._quanLyNhomNguoiDungService.userGroup
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                this.selecteduserGroup = response?.data;
                this.changeDetectorRef.markForCheck();
            });

        this._detailDrawer.openedChange.subscribe((opened) => {
            if (!opened) {
                this.selecteduserGroup = null;
                this.changeDetectorRef.markForCheck();
            }
        });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    btnSearch() {
        this.searchUserGroupObj = {
            name: this.searchUserGroupCtrl.value?.trim(),
            code: this.searchUserGroupCtrl.value?.trim(),
        };
        this.searchUserGroups({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    searchUserGroups(event: PageEvent) {
        this._quanLyNhomNguoiDungService
            .getUserGroups(this.searchUserGroupObj, event)
            .subscribe();
    }
    btnAddUserGroup() {
        if (this.isCreating) return;
        this.isCreating = true;
        this._quanLyNhomNguoiDungService.editMode.next(true);
        this._quanLyNhomNguoiDungService.userGroup.next(null);
        this._router.navigate(['nhom-nguoi-dung/create'], {
            queryParams: {
                editMode: true,
            },
        });
    }
    clickToDetail(userGroup: IUserGroupModel) {
        this.isCreating = false;
        this._quanLyNhomNguoiDungService.editMode.next(false);
        this._router.navigate(['./', userGroup.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: false,
            },
        });
        // this._quanLyNhomNguoiDungService.userGroup.next(null);
    }
    clickToEdit(userGroup: IUserGroupModel) {
        this.isCreating = false;
        this._quanLyNhomNguoiDungService.editMode.next(true);
        this._router.navigate(['./', userGroup.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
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
                                    this._translocoService.translate(
                                        response.message
                                    )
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
                                this.onBackdropClicked();
                            }
                        },
                        error: (err) => {
                            this._toast.error(err.error.detail);
                        },
                    });
            }
        });
    }
    onBackdropClicked(): void {
        // Go back to the list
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
