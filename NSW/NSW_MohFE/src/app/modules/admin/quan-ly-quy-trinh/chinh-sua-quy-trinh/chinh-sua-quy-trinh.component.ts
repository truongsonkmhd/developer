// import { IProcessesModel } from './../../../../models/Processes.Model';
import { SelectionModel } from '@angular/cdk/collections';
import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, ElementRef } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { ThemNguoiXuLyComponent } from '../them-nguoi-xu-ly/them-nguoi-xu-ly.component';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatChipsModule } from '@angular/material/chips';
import { QuanLyQuyTrinhService } from '../quan-ly-quy-trinh.service';
import { IProcessesModel, LoaiQuyTrinh } from 'app/models/Processes.Model';
import { takeUntil, pipe, debounceTime, Subject } from 'rxjs';
import {
    FormBuilder,
    FormsModule,
    UntypedFormGroup,
    Validators,
} from '@angular/forms';
import {
    RoleStepInProcess,
    RoleStepInProcessXULY,
} from 'app/models/RoleStepInProcess.Model';
import { IStepInProcessModel } from 'app/models/StepInProcess.Model';
import { ThemNhomNguoiDungComponent } from '../them-nhom-nguoi-dung/them-nhom-nguoi-dung.component';
import { MatTooltipModule } from '@angular/material/tooltip';
import { IStepStatusModel } from 'app/models/StepStatus.Model';
import { MatSelectModule } from '@angular/material/select';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { PopupDetailTrangThaiComponent } from '../../quan-ly-trang-thai/popup-detail-trang-thai/popup-detail-trang-thai.component';
import { ChonNguoiDungComponent } from 'app/common/chon-nguoi-dung/chon-nguoi-dung.component';
import { IUserModel } from 'app/models/User.Model';

@Component({
    selector: 'app-chinh-sua-quy-trinh',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        FormsModule,
        MatCheckboxModule,
        MatChipsModule,
        MatTooltipModule,
        MatSelectModule,
        MatAutocompleteModule,
        FormsModule,
    ],
    providers: [],
    templateUrl: './chinh-sua-quy-trinh.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ChinhSuaQuyTrinhComponent extends BaseComponent {
    arrCheckRegex: boolean[] = [];
    buocQuyTrinhs: IStepInProcessModel[] = [];
    borderIndex: number = 0;
    editMode: boolean = false;
    filterStepStatuses: IStepStatusModel[] = [];
    filterInitStepStatus: IStepInProcessModel[] = [];
    indexSelectedBuoc: number = 0;
    idQuyTrinh: string;
    isEditing: boolean = false;
    isQuyTrinhXuLy: boolean = true;
    loaiQuyTrinh = LoaiQuyTrinh;
    loaiQuyTrinhFromQuery: string = '';
    nguoiKyCongVan: IUserModel;
    quyens = RoleStepInProcessXULY;
    quyTrinh: IProcessesModel = {};
    quyTrinhForm: UntypedFormGroup;
    selectedBuoc: IStepInProcessModel;
    selection = new SelectionModel<any>(true, []);
    stepStatuses: IStepStatusModel[] = [];
    searchSubject = new Subject<string>();
    statusQuyTrinh: IProcessesModel = {};
    regexNumber = /^\d+$/;
    constructor(
        private _dialog: MatDialog,
        private _quanLyQuyTrinhService: QuanLyQuyTrinhService,
        private _formBuilder: FormBuilder,
        private ele: ElementRef
    ) {
        super();
        this.idQuyTrinh = this._route.snapshot.paramMap.get('id');
        this.editMode =
            this._route.snapshot.queryParamMap.get('editMode') == 'true'
                ? true
                : false;
        this.loaiQuyTrinhFromQuery =
            this._route.snapshot.queryParamMap.get('loaiQuyTrinh');
        if (this.loaiQuyTrinhFromQuery != this.loaiQuyTrinh.XULY) {
            this.quyens = RoleStepInProcess;
            this.isQuyTrinhXuLy = false;
        }
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.getStepStatuses();
        this.quyTrinhForm = this._formBuilder.group({
            code: ['', [Validators.required]],
            name: ['', [Validators.required]],
            initStepStatus: [null, [Validators.required]],
            initNSWWithDrawStatus: [null],
            approveNSWWithDrawStatus: [null],
            initNSWEditStatus: [null],
            approveNSWEditStatus: [null],
        });
        this.quyTrinh = {
            initStepStatus: {name : ""},
            initNSWWithDrawStatus: { name: ""},
            approveNSWWithDrawStatus: { name: ""},
            initNSWEditStatus: { name : ""},
            approveNSWEditStatus: { name : ""},
        };

        this.initIndexBorder();
        this.arrCheckRegex = [];
        if (this.idQuyTrinh && this.idQuyTrinh != 'create') {
            this.isEditing = true;
            this._quanLyQuyTrinhService.quyTrinh
                .pipe(takeUntil(this._unsubscribeAll))
                .subscribe((quyTrinh: IProcessesModel) => {
                    this.editMode =
                        this._route.snapshot.queryParamMap.get('editMode') ==
                        'true'
                            ? true
                            : false;
                    if (quyTrinh) {
                        this.quyTrinh = quyTrinh;
                        this.statusQuyTrinh = quyTrinh;
                        this.quyTrinhForm.patchValue({
                            code: this.quyTrinh.code,
                            name: this.quyTrinh.name,
                            initStepStatus: this.quyTrinh.initStepStatus?.id,
                            initNSWWithDrawStatus:
                                this.quyTrinh.initNSWWithDrawStatus?.id,
                            approveNSWWithDrawStatus:
                                this.quyTrinh.approveNSWWithDrawStatus?.id,
                            initNSWEditStatus:
                                this.quyTrinh.initNSWEditStatus?.id,
                            approveNSWEditStatus:
                                this.quyTrinh.approveNSWEditStatus?.id,
                        });
                    }
                    this.changeDetectorRef.markForCheck();
                });
            this._quanLyQuyTrinhService
                .getStepInProcessByProcessId(this.idQuyTrinh)
                .subscribe((response) => {
                    if (response.data && response.data.length) {
                        this.buocQuyTrinhs = response.data;
                        this.buocQuyTrinhs.forEach((ele) => {
                            this.arrCheckRegex.push(false);
                        });
                    } else {
                        this.buocQuyTrinhs = [];
                        this.clickToThemBuoc();
                    }
                    this.clickToSelectBuoc(
                        this.buocQuyTrinhs[this.indexSelectedBuoc],
                        this.indexSelectedBuoc
                    );
                    this.changeDetectorRef.markForCheck();
                });
        } else {
            this.quyTrinhForm.reset();
            this.isEditing = false;
            this.editMode = true;
            this.buocQuyTrinhs = [];
            this.clickToThemBuoc();
            this.clickToSelectBuoc(
                this.buocQuyTrinhs[this.indexSelectedBuoc],
                this.indexSelectedBuoc
            );
        }
    }

    initIndexBorder() {
        let n = this.quyens.length;
        let _check = false;
        for (let i = 0; i < n; i++) {
            const element = this.quyens[i];
            if (element.isNSW == 1) {
                _check = true;
            }
            if (element.isNSW != 1 && this.borderIndex == 0 && _check) {
                this.borderIndex = i;
            }
        }
    }
    getStepStatuses() {
        this._quanLyQuyTrinhService.getStepStatus().subscribe((response) => {
            this.stepStatuses = response.data;
            this.filterStepStatuses = Object.assign([], this.stepStatuses);
            this.filterInitStepStatus = Object.assign([], this.stepStatuses);
            this.changeDetectorRef.markForCheck();
        });
    }
    backPage() {
        this._router.navigate([`quy-trinh`]);
    }
    checkRegex(value: string, index: number) {
        if (this.regexNumber.test(value)) {
            this.arrCheckRegex[index] = true;
        } else {
            this.arrCheckRegex[index] = false;
        }
    }
    clickToThemBuoc() {
        let _newStep: IStepInProcessModel = {
            name: '',
            quyens: [],
            deadlineTime: 0,
        };
        this.buocQuyTrinhs.push(_newStep);
        this.arrCheckRegex.push(false);
    }
    clickToXoaBuoc(index: number) {
        if (index >= 0) {
            this.buocQuyTrinhs.splice(index, 1);
        }
    }
    clickToMoveUp(index: number) {
        let _clObj = this.buocQuyTrinhs[index];
        this.buocQuyTrinhs[index] = this.buocQuyTrinhs[index - 1];
        this.buocQuyTrinhs[index - 1] = _clObj;
    }
    clickToMoveDown(index: number) {
        let _clObj = this.buocQuyTrinhs[index];
        this.buocQuyTrinhs[index] = this.buocQuyTrinhs[index + 1];
        this.buocQuyTrinhs[index + 1] = _clObj;
    }
    clickToSelectBuoc(stepInProcess: IStepInProcessModel, index: number) {
        this.selection.clear();
        this.indexSelectedBuoc = index;
        this.quyens.forEach((element) => {
            if (stepInProcess[element.key]) {
                this.selection.toggle(element);
            }
        });

        this.selectedBuoc = this.buocQuyTrinhs[index];
    }
    clickToChinhSuaNguoiXuLy(index: number) {
        // this._quanLyQuyTrinhService.getUsers().subscribe();
        this._quanLyQuyTrinhService
            .getUserGroups({}, { pageIndex: 0, pageSize: 10, length: 10 })
            .subscribe();
        this.indexSelectedBuoc = index;
        this.selectedBuoc = this.buocQuyTrinhs[index];
        const _dialogRef = this._dialog.open(ThemNguoiXuLyComponent, {
            minWidth: '60vw',
            data: {
                users: this.selectedBuoc.defaultUser,
                userGroups: this.selectedBuoc.userGroup,
            },
        });
        _dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this.buocQuyTrinhs[index].defaultUser = result.user;
                this.buocQuyTrinhs[index].userGroup = result.userGroup;
                this.changeDetectorRef.markForCheck();
            }
        });
    }
    clickToSelectUserGroup() {
        if (!this.editMode) {
            return;
        }
        this._quanLyQuyTrinhService
            .getUserGroups({}, { pageIndex: 0, pageSize: 10, length: 10 })
            .subscribe();
        const _dialogRef = this._dialog.open(ThemNhomNguoiDungComponent, {
            width: '60vw',
            data: this.quyTrinh?.userGroupList,
        });
        _dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this.quyTrinh.userGroupList = result;
                this.changeDetectorRef.markForCheck();
            }
        });
    }
    clickToToggleEdit() {
        this.editMode = !this.editMode;
        this._router.navigate([], {
            relativeTo: this._route,
            queryParams: {
                editMode: this.editMode,
                loaiQuyTrinh: this.loaiQuyTrinhFromQuery,
            },
        });
    }
    clickToSelectStep(formControlName: string, value) {
        if (!this.quyTrinh[formControlName]) {
            this.quyTrinh[formControlName] = {};
            this.statusQuyTrinh[formControlName] = {};
        }
        this.quyTrinh[formControlName].name = value.name;
        this.statusQuyTrinh[formControlName].name = value.name;
        this.quyTrinhForm.controls[formControlName].patchValue(value.id);
        this.changeDetectorRef.markForCheck();
    }
    selectQuyen(quyen: any, event) {
        if (!this.editMode) {
            event.stopPropagation();
            event.preventDefault();
            return;
        }
        let _stepInProcess: IStepInProcessModel =
            this.buocQuyTrinhs[this.indexSelectedBuoc];

        _stepInProcess[quyen.key] = event.checked;
        this.selection.toggle(quyen);
    }
    btnSave() {
        if (this.quyTrinhForm.invalid) {
            if (
                this.quyTrinhForm.get('code').value?.trim() == '' ||
                this.quyTrinhForm.get('name').value?.trim() == ''
            ) {
                return this._toast.error(
                    this._translocoService.translate('invalid')
                );
            }
        }
        if (this.loaiQuyTrinhFromQuery == this.loaiQuyTrinh.XULY) {
            if (
                !this.quyTrinhForm.get('initNSWWithDrawStatus').value ||
                !this.quyTrinhForm.get('approveNSWWithDrawStatus').value ||
                !this.quyTrinhForm.get('initNSWEditStatus').value ||
                !this.quyTrinhForm.get('approveNSWEditStatus').value
            ) {
                return this._toast.error(
                    this._translocoService.translate('invalid')
                );
            }
        }
        let _check = false;
        let _checkRoleStep = false;
        let _checkUserGroup = false;
        this.buocQuyTrinhs.forEach((ele) => {
            ele.name = ele.name.trim();
            if (ele.name == '') {
                _check = true;
                return;
            }
            let isHasRoleInStep = false;
            for (const role of this.quyens) {
                if (ele[role.key]) {
                    isHasRoleInStep = true;
                }
            }
            if (isHasRoleInStep == false) {
                _checkRoleStep = true;
            }
            if (ele.sttStepGiveBackDoc > this.buocQuyTrinhs.length) {
                ele.sttStepGiveBackDoc = null;
            }
            if (!ele.userGroup) {
                _checkUserGroup = true;
            }
        });

        if (_checkRoleStep) {
            return this._toast.error(
                this._translocoService.translate('invalidRoleStep')
            );
        }

        if (_check) {
            return this._toast.error(
                this._translocoService.translate('invalidNameStep')
            );
        }
        if (_checkUserGroup) {
            return this._toast.error(
                this._translocoService.translate('validUserGroup')
            );
        }
        let _obj: any = { ...this.quyTrinh };
        _obj.name = this.quyTrinhForm.get('name').value?.trim();
        _obj.code = this.quyTrinhForm.get('code').value?.trim();
        _obj.stepInProcesses = this.buocQuyTrinhs;
        _obj.loaiQuyTrinh = this.loaiQuyTrinhFromQuery;
        _obj.isDeleted = false;
        _obj.initStepStatus = {
            id: this.quyTrinhForm.get('initStepStatus').value,
        };
        if (this.loaiQuyTrinhFromQuery == this.loaiQuyTrinh.XULY) {
            _obj.initNSWWithDrawStatus = {
                id: this.quyTrinhForm.get('initNSWWithDrawStatus').value,
            };
            _obj.approveNSWWithDrawStatus = {
                id: this.quyTrinhForm.get('approveNSWWithDrawStatus').value,
            };
            _obj.initNSWEditStatus = {
                id: this.quyTrinhForm.get('initNSWEditStatus').value,
            };
            _obj.approveNSWEditStatus = {
                id: this.quyTrinhForm.get('approveNSWEditStatus').value,
            };
        }
        if (_obj.name == '' || _obj.code == '') {
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }
        if (this.isEditing) {
            this._quanLyQuyTrinhService
                .updateQuyTrinh(this.quyTrinh.id, _obj)
                .subscribe((res: any) => {
                    if (res) {
                        this._toast.success(
                            this._translocoService.translate(res.message)
                        );
                    }
                });
        } else {
            this._quanLyQuyTrinhService
                .createQuyTrinh(_obj)
                .subscribe((res: any) => {
                    if (res) {
                        this._toast.success(
                            this._translocoService.translate(res.message)
                        );
                        this._router.navigate(['quy-trinh/', res.data.id], {
                            queryParams: {
                                editMode: true,
                                loaiQuyTrinh: this.loaiQuyTrinhFromQuery,
                            },
                        });
                    }
                });
        }
    }
    closedAutocomplete() {
        this.filterStepStatuses = Object.assign([], this.stepStatuses);
    }
    closeFilterStepProcess() {
        this.filterInitStepStatus = Object.assign([], this.stepStatuses);
    }
    blurAuToInput(role: any) {
        this.selectedBuoc[role.status] = this.stepStatuses.find(
            (ele) =>
                ele.id ==
                this.buocQuyTrinhs[this.indexSelectedBuoc][role.statusId]
        )?.name;
        if (role.subStatus) {
            this.selectedBuoc[role.subStatus] = this.stepStatuses.find(
                (ele) =>
                    ele.id ==
                    this.buocQuyTrinhs[this.indexSelectedBuoc][role.subStatusId]
            )?.name;
        }
    }
    filterStepStatus(event, srcArr, tarArr, keyFilter) {

        let _value = event.target.value.trim().toLocaleLowerCase();
        this[tarArr] = this[srcArr].filter((ele) => {
            return ele[keyFilter].toLocaleLowerCase().includes(_value);
        });
        this.changeDetectorRef.markForCheck();
    }
    createStepStatus() {
        const _dialogRef = this._dialog.open(PopupDetailTrangThaiComponent, {
            width: '40vw',
        });
        _dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this.getStepStatuses();
            }
        });
    }
    selectStepStatus(role: any, selectedStepStatus: IStepStatusModel) {
        this.selectedBuoc[role.statusId] = selectedStepStatus.id;
        this.selectedBuoc[role.status] = selectedStepStatus.name;
        this.filterStepStatuses = Object.assign([], this.stepStatuses);
    }
    // chọn trạng thái phụ
    selectSubStepStatus(role: any, selectedStepStatus: IStepStatusModel) {
        this.selectedBuoc[role.subStatusId] = selectedStepStatus.id;
        this.selectedBuoc[role.subStatus] = selectedStepStatus.name;
        this.filterStepStatuses = Object.assign([], this.stepStatuses);
    }
    removeUserGroup(index: number) {
        this.quyTrinh.userGroupList.splice(index, 1);
        this.changeDetectorRef.markForCheck();
    }
    selectUser() {
        let arr = [];
        if ((this, this.nguoiKyCongVan?.id)) {
            arr = [this.nguoiKyCongVan];
        }
        const dialogRef = this._dialog.open(ChonNguoiDungComponent, {
            width: '60vw',
            panelClass: 'overflow-auto',
            data: { users: arr, isSingle: true },
        });
        dialogRef.afterClosed().subscribe((data: IUserModel[]) => {
            if (data.length > 0) {
                this.nguoiKyCongVan = data[0];

                if (this.nguoiKyCongVan.rank) {
                    this.buocQuyTrinhs[
                        this.indexSelectedBuoc
                    ].signRankExportCVC04 =
                        this.nguoiKyCongVan.rank.textRankSign;
                    this.buocQuyTrinhs[
                        this.indexSelectedBuoc
                    ].signNameExportCVC04 = this.nguoiKyCongVan.fullName;
                    this.buocQuyTrinhs[
                        this.indexSelectedBuoc
                    ].signUserIdExportCVC04 = this.nguoiKyCongVan.id;
                } else {
                    this.buocQuyTrinhs[
                        this.indexSelectedBuoc
                    ].signRankExportCVC04 = null;
                    this.buocQuyTrinhs[
                        this.indexSelectedBuoc
                    ].signNameExportCVC04 = null;
                    this.buocQuyTrinhs[
                        this.indexSelectedBuoc
                    ].signUserIdExportCVC04 = null;
                    this._toast.error(
                        this._translocoService.translate('notRank')
                    );
                }
                this.changeDetectorRef.markForCheck();
            }
        });
    }

    // chọn bước quy trình sẽ trả lại
    selectBuocQuyTrinhTraLai(sttInProcess) {
        if (this.selectedBuoc && this.selectedBuoc?.isGiveBackDoc) {
            this.selectedBuoc.sttStepGiveBackDoc = sttInProcess;
        }
    }
}
