import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, ViewChild } from '@angular/core';
import { FormControl } from '@angular/forms';
import { PageEvent } from '@angular/material/paginator';
import { MatDrawer, MatSidenavModule } from '@angular/material/sidenav';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink, RouterOutlet } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDocumentTypeModel } from 'app/models/DocumentType.Model';
import { AccentVietnameseService } from 'app/utils/accent-vietnamese.service';
import { debounceTime, takeUntil } from 'rxjs';
import { QuanLyLoaiVanBanService } from '../quan-ly-loai-van-ban.service';

@Component({
    selector: 'app-danh-sach-loai-van-ban',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTableModule,
        MatSidenavModule,
        RouterOutlet,
        RouterLink,
        MatTooltipModule,
    ],
    templateUrl: './danh-sach-loai-van-ban.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DanhSachLoaiVanBanComponent extends BaseComponent {
    @ViewChild('detailDrawer', { static: true }) _detailDrawer: MatDrawer;
    documentTypes: IDocumentTypeModel[] = [];
    displayedColumns: string[] = ['stt', 'code', 'name', 'thaotac'];
    filterDocumentTypes: IDocumentTypeModel[] = [];
    isCreating: boolean = false;
    length: number = 0;
    stt: number = 0;
    searchObj: IDocumentTypeModel = {
        isDeleted: false,
    };
    isDeletedView: boolean = false;
    searchControl = new FormControl('');
    selecteddocumentType: IDocumentTypeModel;
    constructor(
        private _quanLyLoaiVanBanService: QuanLyLoaiVanBanService,
        private _vietNameseToLocal: AccentVietnameseService
    ) {
        super();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this._quanLyLoaiVanBanService.documentTypes
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.stt = 0;
                    this.documentTypes = response.data.filter((ele) => {
                        this.stt++;
                        ele.stt = this.stt;
                        return ele;
                    });
                    this.length = response.totalRecord;
                } else {
                    this.documentTypes = [];
                    this.length = 0;
                }
                this.filterDocumentTypes = this.documentTypes;
                this.changeDetectorRef.markForCheck();
            });
        this.searchControl.valueChanges
            .pipe(debounceTime(800))
            .subscribe((newValue) => {
                let _value =
                    this._vietNameseToLocal.toLowerCaseNonAccentVietnamese(
                        newValue
                    );
                if (!_value) {
                    this.filterDocumentTypes = this.documentTypes;
                } else {
                    this.filterDocumentTypes = this.documentTypes.filter(
                        (ele) => {
                            return (
                                this._vietNameseToLocal
                                    .toLowerCaseNonAccentVietnamese(ele.name)
                                    .includes(_value) ||
                                this._vietNameseToLocal
                                    .toLowerCaseNonAccentVietnamese(ele.code)
                                    .includes(_value)
                            );
                        }
                    );
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    btnSearch() {
        this.searchObj = {
            isDeleted: this.isDeletedView,
        };
        let _value = this._vietNameseToLocal.toLowerCaseNonAccentVietnamese(
            this.searchControl.value
        );
        if (!_value) {
            this.filterDocumentTypes = this.documentTypes;
        } else {
            this.filterDocumentTypes = this.documentTypes.filter((ele) => {
                return (
                    this._vietNameseToLocal
                        .toLowerCaseNonAccentVietnamese(ele.name)
                        .includes(_value) ||
                    this._vietNameseToLocal
                        .toLowerCaseNonAccentVietnamese(ele.code)
                        .includes(_value)
                );
            });
        }
        this.changeDetectorRef.markForCheck();
    }
    clickToDetail(documentType: IDocumentTypeModel) {
        this.isCreating = false;
        this._quanLyLoaiVanBanService.editMode.next(false);
        this._router.navigate(['./', documentType.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: false,
            },
        });
    }
    clickToEdit(documentType: IDocumentTypeModel) {
        this._quanLyLoaiVanBanService.documentType.next(null);
        this._quanLyLoaiVanBanService.editMode.next(true);
        this._router.navigate(['./', documentType.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    clickToCreate() {
        this.isCreating = true;
        this._quanLyLoaiVanBanService.editMode.next(true);
        this._quanLyLoaiVanBanService.documentType.next(null);
        this._router.navigate(['./', 'create'], {
            relativeTo: this._route,
            queryParams: {
                editMode: false,
            },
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
    activatedView() {
        this.isDeletedView = false;
        this.searchObj.isDeleted = this.isDeletedView;
        this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    deletedView() {
        this.isDeletedView = true;
        this.searchObj.isDeleted = this.isDeletedView;
        this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    getDataPaging(event: PageEvent) {
        this._quanLyLoaiVanBanService
            .searchAllDocumentType(this.searchObj, event)
            .subscribe({
                error: (err) => {
                    this.documentTypes = [];
                    this.length = 0;
                    this._toast.error(err.message);
                    this.changeDetectorRef.markForCheck();
                },
            });
    }
    clickToDelete(doccumentType: IDocumentTypeModel) {
        this._quanLyLoaiVanBanService
            .deleteDocumentType(doccumentType.id)
            .subscribe((response: any) => {
                this._toast.success(response.message);
                this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
            });
    }
    clickToRestore(tienChat: IDocumentTypeModel) {
        this._quanLyLoaiVanBanService
            .restoreDocumentType(tienChat.id)
            .subscribe((response) => {
                this.activatedView();
            });
    }
}
