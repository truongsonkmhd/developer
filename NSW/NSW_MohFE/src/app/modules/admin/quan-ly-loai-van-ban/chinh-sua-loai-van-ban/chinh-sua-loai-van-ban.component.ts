import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    ElementRef,
    Inject,
    ViewChild,
} from '@angular/core';
import {
    FormBuilder,
    FormControl,
    UntypedFormGroup,
    Validators,
} from '@angular/forms';
import { MatSelectModule } from '@angular/material/select';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDocumentTypeModel } from 'app/models/DocumentType.Model';
import { IProcessesModel, LoaiQuyTrinh } from 'app/models/Processes.Model';
import { QuanLyLoaiVanBanService } from '../quan-ly-loai-van-ban.service';
import { takeUntil } from 'rxjs';
import { result } from 'lodash';
import { DanhSachLoaiVanBanComponent } from '../danh-sach-loai-van-ban/danh-sach-loai-van-ban.component';
import { MatDrawerToggleResult } from '@angular/material/sidenav';
import { RouterLink } from '@angular/router';
import { ChonQuyTrinhComponent } from 'app/common/chon-quy-trinh/chon-quy-trinh.component';
import { MatDialog, MatDialogRef } from '@angular/material/dialog';
import {
    MatTab,
    MatTabChangeEvent,
    MatTabsModule,
} from '@angular/material/tabs';
import { MatTableModule } from '@angular/material/table';
import { HttpClient } from '@angular/common/http';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatRadioModule } from '@angular/material/radio';
@Component({
    selector: 'app-chinh-sua-loai-van-ban',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatSelectModule,
        RouterLink,
        MatTabsModule,
        MatTableModule,
        MatPaginatorModule,
        MatRadioModule,
    ],
    templateUrl: './chinh-sua-loai-van-ban.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ChinhSuaLoaiVanBanComponent extends BaseComponent {
    @ViewChild('tab1', { static: true }) tab1: MatTab;
    documentType: IDocumentTypeModel | undefined;
    documentTypeForm: UntypedFormGroup;
    displayedColumns: string[] = ['stt', 'code', 'name', 'select'];
    editMode: boolean = false;
    editLicenseProcess: IProcessesModel[] = [];
    filterQuyTrinhs: IProcessesModel[] = [];
    loaiQuyTrinh = LoaiQuyTrinh;
    length: number = 0;
    quyTrinhCtrl = new FormControl('');
    quyTrinhs: IProcessesModel[] = [];
    selectedQuyTrinh: IProcessesModel;
    selectedQuyTrinhThuHoi: IProcessesModel;
    selectedQuyTrinhDieuChinh: IProcessesModel;
    searchQuyTrinhObj: IProcessesModel = {};
    retrieveLicenseProcess: IProcessesModel[] = [];
    constructor(
        private _quanLyLoaiVanBanService: QuanLyLoaiVanBanService,
        private _formBuilder: FormBuilder,
        private _danhSachLoaiVanBanComponent: DanhSachLoaiVanBanComponent,
        private _dialog: MatDialog,
        private el: ElementRef,
        private _http: HttpClient
    ) {
        super();
        this.editMode =
            this._route.snapshot.queryParamMap.get('editMode') == 'true'
                ? true
                : false;
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this._danhSachLoaiVanBanComponent._detailDrawer.open();
        this.documentTypeForm = this._formBuilder.group({
            name: ['', [Validators.required]],
            documentProcessingTime: [
                null,
                [Validators.pattern(/^(([0-9]*)|([0-9]*[\\.][0-9]{1,2}))$/)],
            ],
            isDeleted: [false],
            isActivated: [true],
        });
        this._quanLyLoaiVanBanService.editMode
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((editMode) => {
                this.editMode = editMode;
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyLoaiVanBanService.documentType
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.documentType = response.data;
                    this.documentTypeForm.patchValue({
                        name: this.documentType.name,
                        isActivated: this.documentType.isActivated,
                        documentProcessingTime:
                            this.documentType.documentProcessingTime,
                    });
                }
                this.btnSearchQuyTrinh({ index: 0, tab: this.tab1 });
                this.changeDetectorRef.markForCheck();
            });
    }
    btnSearchQuyTrinh(tabEvent: MatTabChangeEvent) {
        this.quyTrinhCtrl.reset();
        this.searchQuyTrinhObj.code = '';
        this.searchQuyTrinhObj.name = '';
        if (tabEvent.index == 2) {
            this.searchQuyTrinhObj.loaiQuyTrinh = this.loaiQuyTrinh.THUHOI;
            this.selectedQuyTrinhThuHoi =
                this.documentType?.retrieveLicenseProcess;
        } else if (tabEvent.index == 1) {
            this.searchQuyTrinhObj.loaiQuyTrinh = this.loaiQuyTrinh.DIEUCHINH;
            this.selectedQuyTrinhDieuChinh =
                this.documentType?.editLicenseProcess;
        } else {
            this.searchQuyTrinhObj.loaiQuyTrinh = this.loaiQuyTrinh.XULY;
            this.selectedQuyTrinh = this.documentType?.process;
        }

        this.searchQuyTrinh({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    btnSearch() {
        this.searchQuyTrinhObj.code = this.quyTrinhCtrl.value?.trim();
        this.searchQuyTrinhObj.name = this.quyTrinhCtrl.value?.trim();
        this.searchQuyTrinh({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    searchQuyTrinh(event: PageEvent) {
        this._http
            .post(
                this._api.admin_SearchAllProcesses(event),
                this.searchQuyTrinhObj
            )
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.length = response.totalRecord;
                    let i = 1;
                    this.quyTrinhs = response.data.filter((ele) => {
                        ele.stt = i;
                        i++;
                        return ele;
                    });
                    this.filterQuyTrinhs = Object.assign([], this.quyTrinhs);
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    selectQuyTrinhXuLy(element: IProcessesModel) {
        this.documentType.process = element;
        this.selectedQuyTrinh = element;
    }
    selectQuyTrinhDieuChinh(element: IProcessesModel) {
        this.documentType.editLicenseProcess = element;
        this.selectedQuyTrinhDieuChinh = element;
    }
    selectQuyTrinhThuHoi(element: IProcessesModel) {
        this.documentType.retrieveLicenseProcess = element;
        this.selectedQuyTrinhThuHoi = element;
    }

    btnSave() {
        if (this.documentTypeForm.invalid) {
            for (const key of Object.keys(this.documentTypeForm.controls)) {
                if (this.documentTypeForm.controls[key].invalid) {
                    const invalidEle = this.el.nativeElement.querySelector(
                        `[formControlName='${key}']`
                    );
                    invalidEle.focus();
                    return;
                }
            }
        }
        this.documentType.name = this.documentTypeForm
            .get('name')
            ?.value.trim();
        if (this.documentType.name == '') {
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }
        this.documentType.documentProcessingTime = this.documentTypeForm.get(
            'documentProcessingTime'
        ).value;
        this.documentType.isDeleted = false;

        this._quanLyLoaiVanBanService
            .updateDocumentType(this.documentType)
            .subscribe((result: any) => {
                if (result) {
                    this._toast.success(
                        this._translocoService.translate(result.message)
                    );
                    this._quanLyLoaiVanBanService
                        .getAllDocumentType()
                        .subscribe();
                }
            });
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
        this._danhSachLoaiVanBanComponent.isCreating = false;
        return this._danhSachLoaiVanBanComponent._detailDrawer.close();
    }
}
