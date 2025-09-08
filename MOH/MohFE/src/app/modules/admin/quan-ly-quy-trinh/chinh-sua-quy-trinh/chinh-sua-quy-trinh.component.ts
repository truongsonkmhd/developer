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
import { MatTabsModule } from '@angular/material/tabs';
import { RoleStepInProcessFailureXULY } from 'app/models/RoleStepInProcessFailureXULY.Modal';
import { Bm01Component } from 'app/common/van-ban/bm-01/bm-01.component';
import { Bm02Component } from 'app/common/van-ban/bm-02/bm-02.component';
import { Bm04Component } from 'app/common/van-ban/bm-04/bm-04.component';
import { TiepNhanDangKyComponent } from 'app/common/van-ban/tiep-nhan-dang-ky/tiep-nhan-dang-ky.component';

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
        MatTabsModule,
    ],
    providers: [],
    templateUrl: './chinh-sua-quy-trinh.component.html',
    styleUrls: ['./chinh-sua-quy-trinh.component.scss'],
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

    selectedSubStep: IStepInProcessModel | null = null;
    selectedSubStepIndex: number | null = null;
    currentTab: 'branchDocPass' | 'branchDocFail' | null = null;
    quenHoSoKhongDat = RoleStepInProcessFailureXULY;
    selectedStepIndex: number | null = null;
    docCodes: string[] = ['BM-01', 'BM-03'];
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
            recievePaidInfoNswStatus: [null],
        });
        this.quyTrinh = {
            initStepStatus: { name: '' },
            initNSWWithDrawStatus: { name: '' },
            approveNSWWithDrawStatus: { name: '' },
            initNSWEditStatus: { name: '' },
            approveNSWEditStatus: { name: '' },
            recievePaidInfoNswStatus: { name: '' },
        };
        this.statusQuyTrinh = {
            initStepStatus: { name: '' },
            initNSWWithDrawStatus: { name: '' },
            approveNSWWithDrawStatus: { name: '' },
            initNSWEditStatus: { name: '' },
            approveNSWEditStatus: { name: '' },
            recievePaidInfoNswStatus: { name: '' },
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
                            recievePaidInfoNswStatus:
                                this.quyTrinh.recievePaidInfoNswStatus?.id,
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
        if (this.buocQuyTrinhs.some((step) => step.isHasBranching)) {
            this._toast.error(
                this._translocoService.translate('cannotAddStepAfterBranching')
            );
            return;
        }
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
        const branchchingStepIndex = this.buocQuyTrinhs.findIndex(
            (step) => step.isHasBranching
        );
        if (branchchingStepIndex !== -1 && index === branchchingStepIndex - 1) {
            this._toast.error(
                this._translocoService.translate(
                    'Không thể di chuyển bước xuống dưới bước rẽ nhánh'
                )
            );
            return;
        }

        if (index < this.buocQuyTrinhs.length - 1) {
            let _clObj = this.buocQuyTrinhs[index];
            this.buocQuyTrinhs[index] = this.buocQuyTrinhs[index + 1];
            this.buocQuyTrinhs[index + 1] = _clObj;
            this.changeDetectorRef.markForCheck();
        }

        // let _clObj = this.buocQuyTrinhs[index];
        // this.buocQuyTrinhs[index] = this.buocQuyTrinhs[index + 1];
        // this.buocQuyTrinhs[index + 1] = _clObj;
    }
    clickToSelectBuoc(stepInProcess: IStepInProcessModel, index: number) {
        this.selection.clear();
        this.indexSelectedBuoc = index;

        this.selectedSubStep = null;
        this.selectedSubStepIndex = null;
        this.currentTab = null;
        this.selectedStepIndex = null;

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
        // if (!this.editMode) {
        //     event.stopPropagation();
        //     event.preventDefault();
        //     return;
        // }
        // let _stepInProcess: IStepInProcessModel =
        //     this.buocQuyTrinhs[this.indexSelectedBuoc];

        // _stepInProcess[quyen.key] = event.checked;
        // this.selection.toggle(quyen);
        if (!this.editMode) {
            event.stopPropagation();
            event.preventDefault();
            return;
        }

        let step: IStepInProcessModel;
        let targetQuyens = this.quyens;

        // Xác định bước và danh sách quyền
        if (
            this.currentTab &&
            this.selectedSubStep &&
            this.selectedStepIndex !== null &&
            this.selectedSubStepIndex !== null
        ) {
            // Bước rẽ nhánh
            const branchArray =
                this.currentTab === 'branchDocPass'
                    ? this.buocQuyTrinhs[this.selectedStepIndex].branchDocPass
                    : this.buocQuyTrinhs[this.selectedStepIndex].branchDocFail;
            step = branchArray[this.selectedSubStepIndex];
            targetQuyens =
                this.currentTab === 'branchDocFail'
                    ? this.quenHoSoKhongDat
                    : this.quyens;
        } else {
            // Bước chính
            step = this.buocQuyTrinhs[this.indexSelectedBuoc];
        }

        if (event.checked) {
            // Thêm quyền khi được chọn
            step[quyen.key] = true;
            step[quyen.status] = step[quyen.status] || '';
            step[quyen.statusId] = step[quyen.statusId] || null;
            if (quyen.subStatus) {
                step[quyen.subStatus] = step[quyen.subStatus] || '';
                step[quyen.subStatusId] = step[quyen.subStatusId] || null;
            }
            this.selection.select(quyen);
        } else {
            // Xóa hoàn toàn các trường khi bỏ chọn
            delete step[quyen.key];
            delete step[quyen.status];
            delete step[quyen.statusId];
            if (quyen.subStatus) {
                delete step[quyen.subStatus];
                delete step[quyen.subStatusId];
            }
            this.selection.deselect(quyen);
        }

        this.changeDetectorRef.markForCheck();
    }
    btnSave() {
        if (this.quyTrinhForm.invalid) {
            if (
                this.quyTrinhForm.get('code').value?.trim() === '' ||
                this.quyTrinhForm.get('name').value?.trim() === ''
            ) {
                return this._toast.error(
                    this._translocoService.translate('invalid')
                );
            }
        }
        if (this.loaiQuyTrinhFromQuery === this.loaiQuyTrinh.XULY) {
            if (
                !this.quyTrinhForm.get('initNSWWithDrawStatus').value ||
                !this.quyTrinhForm.get('approveNSWWithDrawStatus').value ||
                !this.quyTrinhForm.get('initNSWEditStatus').value ||
                !this.quyTrinhForm.get('approveNSWEditStatus').value ||
                !this.quyTrinhForm.get('recievePaidInfoNswStatus').value
            ) {
                return this._toast.error(
                    this._translocoService.translate('invalid')
                );
            }
        }

        let _check = false; // Kiểm tra tên bước rỗng
        let _checkRoleStep = false; // Kiểm tra quyền
        let _checkUserGroup = false; // Kiểm tra nhóm người dùng

        // Hàm kiểm tra một bước (chính hoặc rẽ nhánh)
        const validateStep = (
            step: IStepInProcessModel,
            isBranchFail: boolean = false
        ) => {
            step.name = step.name?.trim() || '';
            if (step.name === '') {
                _check = true;
                return;
            }
            let isHasRoleInStep = false;
            const roles = isBranchFail ? this.quenHoSoKhongDat : this.quyens;
            for (const role of roles) {
                if (step[role.key]) {
                    isHasRoleInStep = true;
                    break;
                }
            }
            if (!isHasRoleInStep) {
                _checkRoleStep = true;
            }
            if (!step.userGroup) {
                _checkUserGroup = true;
            }
        };

        // Kiểm tra các bước chính
        this.buocQuyTrinhs.forEach((ele) => {
            validateStep(ele);
            if (ele.sttStepGiveBackDoc > this.buocQuyTrinhs.length) {
                ele.sttStepGiveBackDoc = null;
            }
            // Kiểm tra các bước rẽ nhánh
            if (ele.isHasBranching) {
                ele.branchDocPass?.forEach((subStep) => validateStep(subStep));
                ele.branchDocFail?.forEach((subStep) =>
                    validateStep(subStep, true)
                );
            }
        });

        if (_check) {
            return this._toast.error(
                this._translocoService.translate('invalidNameStep')
            );
        }
        if (_checkRoleStep) {
            return this._toast.error(
                this._translocoService.translate('invalidRoleStep')
            );
        }
        if (_checkUserGroup) {
            return this._toast.error(
                this._translocoService.translate('validUserGroup')
            );
        }

        // Hàm làm sạch trường rỗng
        const cleanObject = (obj: any): any => {
            if (Array.isArray(obj)) {
                return obj.map(cleanObject);
            }
            if (obj && typeof obj === 'object') {
                return Object.fromEntries(
                    Object.entries(obj)
                        .filter(([key]) => key !== '')
                        .map(([key, value]) => [key, cleanObject(value)])
                );
            }
            return obj;
        };

        let _obj: any = { ...this.quyTrinh };
        _obj.name = this.quyTrinhForm.get('name').value?.trim();
        _obj.code = this.quyTrinhForm.get('code').value?.trim();
        _obj.stepInProcesses = cleanObject(this.buocQuyTrinhs); // Làm sạch trường rỗng
        _obj.loaiQuyTrinh = this.loaiQuyTrinhFromQuery;
        _obj.isDeleted = false;
        _obj.initStepStatus = {
            id: this.quyTrinhForm.get('initStepStatus').value,
        };
        if (this.loaiQuyTrinhFromQuery === this.loaiQuyTrinh.XULY) {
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
            _obj.recievePaidInfoNswStatus = {
                id: this.quyTrinhForm.get('recievePaidInfoNswStatus').value,
            };
        }
        if (_obj.name === '' || _obj.code === '') {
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
        // this.selectedBuoc[role.status] = this.stepStatuses.find(
        //     (ele) =>
        //         ele.id ==
        //         this.buocQuyTrinhs[this.indexSelectedBuoc][role.statusId]
        // )?.name;
        // if (role.subStatus) {
        //     this.selectedBuoc[role.subStatus] = this.stepStatuses.find(
        //         (ele) =>
        //             ele.id ==
        //             this.buocQuyTrinhs[this.indexSelectedBuoc][role.subStatusId]
        //     )?.name;
        // }
        if (
            this.currentTab &&
            this.selectedSubStep &&
            this.selectedStepIndex !== null &&
            this.selectedSubStepIndex !== null
        ) {
            const branchArray =
                this.currentTab === 'branchDocPass'
                    ? this.buocQuyTrinhs[this.selectedStepIndex].branchDocPass
                    : this.buocQuyTrinhs[this.selectedStepIndex].branchDocFail;
            const subStep = branchArray[this.selectedSubStepIndex];

            subStep[role.status] = this.stepStatuses.find(
                (ele) => ele.id == subStep[role.statusId]
            )?.name;
            if (role.subStatus) {
                subStep[role.subStatus] = this.stepStatuses.find(
                    (ele) => ele.id == subStep[role.subStatusId]
                )?.name;
            }
        } else {
            this.buocQuyTrinhs[this.indexSelectedBuoc][role.status] =
                this.stepStatuses.find(
                    (ele) =>
                        ele.id ==
                        this.buocQuyTrinhs[this.indexSelectedBuoc][
                            role.statusId
                        ]
                )?.name;
            if (role.subStatus) {
                this.buocQuyTrinhs[this.indexSelectedBuoc][role.subStatus] =
                    this.stepStatuses.find(
                        (ele) =>
                            ele.id ==
                            this.buocQuyTrinhs[this.indexSelectedBuoc][
                                role.subStatusId
                            ]
                    )?.name;
            }
        }
        this.changeDetectorRef.markForCheck();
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
    selectStepStatus(role: any, selectedStepStatus: IStepStatusModel): void {
        let step: IStepInProcessModel;
        if (
            this.currentTab &&
            this.selectedSubStep &&
            this.selectedStepIndex !== null &&
            this.selectedSubStepIndex !== null
        ) {
            // Bước rẽ nhánh
            const branchArray =
                this.currentTab === 'branchDocPass'
                    ? this.buocQuyTrinhs[this.selectedStepIndex].branchDocPass
                    : this.buocQuyTrinhs[this.selectedStepIndex].branchDocFail;
            step = branchArray[this.selectedSubStepIndex];
        } else {
            // Bước chính
            step =
                this.selectedBuoc || this.buocQuyTrinhs[this.indexSelectedBuoc];
        }

        step[role.statusId] = selectedStepStatus.id;
        step[role.status] = selectedStepStatus.name;
        this.filterStepStatuses = Object.assign([], this.stepStatuses);
        this.changeDetectorRef.markForCheck();
    }
    // chọn trạng thái phụ
    selectSubStepStatus(role: any, selectedStepStatus: IStepStatusModel): void {
        let step: IStepInProcessModel;
        if (
            this.currentTab &&
            this.selectedSubStep &&
            this.selectedStepIndex !== null &&
            this.selectedSubStepIndex !== null
        ) {
            // Bước rẽ nhánh
            const branchArray =
                this.currentTab === 'branchDocPass'
                    ? this.buocQuyTrinhs[this.selectedStepIndex].branchDocPass
                    : this.buocQuyTrinhs[this.selectedStepIndex].branchDocFail;
            step = branchArray[this.selectedSubStepIndex];
        } else {
            // Bước chính
            step =
                this.selectedBuoc || this.buocQuyTrinhs[this.indexSelectedBuoc];
        }

        step[role.subStatusId] = selectedStepStatus.id;
        step[role.subStatus] = selectedStepStatus.name;
        this.filterStepStatuses = Object.assign([], this.stepStatuses);
        this.changeDetectorRef.markForCheck();
    }
    removeUserGroup(index: number) {
        this.quyTrinh.userGroupList.splice(index, 1);
        this.changeDetectorRef.markForCheck();
    }
    selectUser(): void {
        let arr = [];
        if (this.nguoiKyCongVan?.id) {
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

                let step: IStepInProcessModel;
                if (
                    this.currentTab &&
                    this.selectedSubStep &&
                    this.selectedStepIndex !== null &&
                    this.selectedSubStepIndex !== null
                ) {
                    // Bước rẽ nhánh
                    const branchArray =
                        this.currentTab === 'branchDocPass'
                            ? this.buocQuyTrinhs[this.selectedStepIndex]
                                  .branchDocPass
                            : this.buocQuyTrinhs[this.selectedStepIndex]
                                  .branchDocFail;
                    step = branchArray[this.selectedSubStepIndex];
                } else {
                    // Bước chính
                    step = this.buocQuyTrinhs[this.indexSelectedBuoc];
                }

                if (this.nguoiKyCongVan.rank) {
                    step.signRankExportCVC04 =
                        this.nguoiKyCongVan.rank.textRankSign;
                    step.signNameExportCVC04 = this.nguoiKyCongVan.fullName;
                    step.signUserIdExportCVC04 = this.nguoiKyCongVan.id;
                } else {
                    step.signRankExportCVC04 = null;
                    step.signNameExportCVC04 = null;
                    step.signUserIdExportCVC04 = null;
                    this._toast.error(
                        this._translocoService.translate('notRank')
                    );
                }

                this.changeDetectorRef.markForCheck();
            }
        });
    }

    // chọn bước quy trình sẽ trả lại
    selectBuocQuyTrinhTraLai(sttInProcess: number): void {
        let step: IStepInProcessModel;
        if (
            this.currentTab &&
            this.selectedSubStep &&
            this.selectedStepIndex !== null &&
            this.selectedSubStepIndex !== null
        ) {
            // Bước rẽ nhánh
            const branchArray =
                this.currentTab === 'branchDocPass'
                    ? this.buocQuyTrinhs[this.selectedStepIndex].branchDocPass
                    : this.buocQuyTrinhs[this.selectedStepIndex].branchDocFail;
            step = branchArray[this.selectedSubStepIndex];
        } else {
            // Bước chính
            step =
                this.selectedBuoc || this.buocQuyTrinhs[this.indexSelectedBuoc];
        }

        if (step.isGiveBackDoc) {
            step.sttStepGiveBackDoc = sttInProcess;
        }

        this.changeDetectorRef.markForCheck();
    }
    selectBuocQuyTrinhPheDuyet(sttNumber: number) {
        let step: IStepInProcessModel;
        if (
            this.currentTab &&
            this.selectedSubStep &&
            this.selectedStepIndex !== null &&
            this.selectedSubStepIndex !== null
        ) {
            // Bước rẽ nhánh
            const branchArray =
                this.currentTab === 'branchDocPass'
                    ? this.buocQuyTrinhs[this.selectedStepIndex].branchDocPass
                    : this.buocQuyTrinhs[this.selectedStepIndex].branchDocFail;
            step = branchArray[this.selectedSubStepIndex];
        } else {
            // Bước chính
            step =
                this.selectedBuoc || this.buocQuyTrinhs[this.indexSelectedBuoc];
        }

        step.sttStepApproveAppraiseDoc = sttNumber;

        this.changeDetectorRef.markForCheck();
    }

    clickToThemSubBuoc(
        stepIndex: number,
        branch: 'branchDocPass' | 'branchDocFail'
    ) {
        const _newSubStep: IStepInProcessModel = this.initializeNewSubStep();
        if (branch === 'branchDocPass') {
            this.buocQuyTrinhs[stepIndex].branchDocPass.push(_newSubStep);
        } else {
            this.buocQuyTrinhs[stepIndex].branchDocFail.push(_newSubStep);
        }
        this.changeDetectorRef.markForCheck();
    }
    trackByFn(index: number, item: IStepInProcessModel) {
        return item.id || index;
    }
    get hasBranchingStep(): boolean {
        return this.buocQuyTrinhs.some((step) => step.isHasBranching);
    }
    clickToXoaSubBuoc(
        stepIndex: number,
        subStepIndex: number,
        branch: 'branchDocPass' | 'branchDocFail'
    ) {
        if (subStepIndex >= 0) {
            if (branch === 'branchDocPass') {
                this.buocQuyTrinhs[stepIndex].branchDocPass.splice(
                    subStepIndex,
                    1
                );
            } else {
                this.buocQuyTrinhs[stepIndex].branchDocFail.splice(
                    subStepIndex,
                    1
                );
            }
            this.changeDetectorRef.markForCheck();
        }
    }
    clickToMoveUpSubBuoc(
        stepIndex: number,
        subStepIndex: number,
        branch: 'branchDocPass' | 'branchDocFail'
    ) {
        if (subStepIndex <= 0) return;
        const branchArray =
            branch === 'branchDocPass'
                ? this.buocQuyTrinhs[stepIndex].branchDocPass
                : this.buocQuyTrinhs[stepIndex].branchDocFail;
        const temp = branchArray[subStepIndex];
        branchArray[subStepIndex] = branchArray[subStepIndex - 1];
        branchArray[subStepIndex - 1] = temp;
        this.changeDetectorRef.markForCheck();
    }

    clickToMoveDownSubBuoc(
        stepIndex: number,
        subStepIndex: number,
        branch: 'branchDocPass' | 'branchDocFail'
    ) {
        const branchArray =
            branch === 'branchDocPass'
                ? this.buocQuyTrinhs[stepIndex].branchDocPass
                : this.buocQuyTrinhs[stepIndex].branchDocFail;
        if (subStepIndex >= branchArray.length - 1) return;
        const temp = branchArray[subStepIndex];
        branchArray[subStepIndex] = branchArray[subStepIndex + 1];
        branchArray[subStepIndex + 1] = temp;
        this.changeDetectorRef.markForCheck();
    }
    toggleBranchConfigTabs(index: number, event?: any) {
        // if (this.buocQuyTrinhs[index].isHasBranching) {
        //     this.buocQuyTrinhs[index].isHasBranching = false;
        //     this.buocQuyTrinhs[index].branchDocPass = [];
        //     this.buocQuyTrinhs[index].branchDocFail = [];
        // } else {
        //     this.buocQuyTrinhs.forEach((step, i) => {
        //         if (i !== index) {
        //             step.isHasBranching = false;
        //             step.branchDocPass = [];
        //             step.branchDocFail = [];
        //         }
        //     });
        //     this.buocQuyTrinhs[index].isHasBranching = true;
        //     this.buocQuyTrinhs[index].branchDocPass = [];
        //     this.buocQuyTrinhs[index].branchDocFail = [];
        //     this.clickToThemSubBuoc(index, 'branchDocPass');
        //     this.clickToThemSubBuoc(index, 'branchDocFail');
        // }
        // this.changeDetectorRef.markForCheck();
        const isChecked = event
            ? event.checked
            : !this.buocQuyTrinhs[index].isHasBranching;

        if (isChecked) {
            // Bật rẽ nhánh cho bước được chọn
            this.buocQuyTrinhs.forEach((step, i) => {
                if (i !== index) {
                    step.isHasBranching = false;
                    step.branchDocPass = [];
                    step.branchDocFail = [];
                }
            });
            this.buocQuyTrinhs[index].isHasBranching = true;
            this.buocQuyTrinhs[index].branchDocPass = [];
            this.buocQuyTrinhs[index].branchDocFail = [];
            this.clickToThemSubBuoc(index, 'branchDocPass');
            this.clickToThemSubBuoc(index, 'branchDocFail');
        } else {
            // Tắt rẽ nhánh
            this.buocQuyTrinhs[index].isHasBranching = false;
            this.buocQuyTrinhs[index].branchDocPass = [];
            this.buocQuyTrinhs[index].branchDocFail = [];
        }
        this.changeDetectorRef.markForCheck();
    }
    onTabChange(event: any): void {
        // this.currentTab = event.index === 0 ? 'branchDocPass' : 'branchDocFail';
        // this.changeDetectorRef.markForCheck();
        this.currentTab = event.index === 0 ? 'branchDocPass' : 'branchDocFail';

        // Lấy bước quy trình đang có cấu hình rẽ nhánh
        const branchingStepIndex = this.buocQuyTrinhs.findIndex(
            (step) => step.isHasBranching
        );
        if (branchingStepIndex !== -1) {
            const branchArray =
                this.currentTab === 'branchDocPass'
                    ? this.buocQuyTrinhs[branchingStepIndex].branchDocPass
                    : this.buocQuyTrinhs[branchingStepIndex].branchDocFail;

            // Kiểm tra xem có bước rẽ nhánh nào trong tab không
            if (branchArray && branchArray.length > 0) {
                // Bỏ chọn bước chính
                this.indexSelectedBuoc = null;
                this.selectedBuoc = null;
                this.selection.clear();

                // Chọn bước đầu tiên trong tab
                this.selectSubStep(
                    this.buocQuyTrinhs[branchingStepIndex],
                    branchingStepIndex,
                    branchArray[0],
                    0,
                    this.currentTab
                );
            }
        }

        this.changeDetectorRef.markForCheck();
    }

    selectSubStep(
        stepInProcess: IStepInProcessModel,
        stepIndex: number,
        subStep: IStepInProcessModel,
        subStepIndex: number,
        branch: 'branchDocPass' | 'branchDocFail'
    ): void {
        this.selection.clear();
        this.indexSelectedBuoc = null;
        this.selectedStepIndex = stepIndex;
        this.selectedSubStep = subStep;
        this.selectedSubStepIndex = subStepIndex;
        this.currentTab = branch;

        const targetQuyens =
            branch === 'branchDocFail' ? this.quenHoSoKhongDat : this.quyens;

        targetQuyens.forEach((element) => {
            if (subStep[element.key]) {
                this.selection.select(element);
            }
        });

        this.selectedBuoc = this.buocQuyTrinhs[stepIndex];
        this.changeDetectorRef.markForCheck();
    }

    clickToChinhSuaNguoiXuLySubStep(
        stepIndex: number,
        subStepIndex: number,
        branch: 'branchDocPass' | 'branchDocFail'
    ) {
        this._quanLyQuyTrinhService
            .getUserGroups({}, { pageIndex: 0, pageSize: 10, length: 10 })
            .subscribe();
        this.indexSelectedBuoc = stepIndex;

        const targetStep =
            branch === 'branchDocPass'
                ? this.buocQuyTrinhs[stepIndex].branchDocPass[subStepIndex]
                : this.buocQuyTrinhs[stepIndex].branchDocFail[subStepIndex];
        const _dialogRef = this._dialog.open(ThemNguoiXuLyComponent, {
            minWidth: '60vw',
            data: {
                users: targetStep.defaultUser,
                userGroups: targetStep.userGroup,
            },
        });

        _dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                if (branch === 'branchDocPass') {
                    this.buocQuyTrinhs[stepIndex].branchDocPass[
                        subStepIndex
                    ].defaultUser = result.user;
                    this.buocQuyTrinhs[stepIndex].branchDocPass[
                        subStepIndex
                    ].userGroup = result.userGroup;
                } else {
                    this.buocQuyTrinhs[stepIndex].branchDocFail[
                        subStepIndex
                    ].defaultUser = result.user;
                    this.buocQuyTrinhs[stepIndex].branchDocFail[
                        subStepIndex
                    ].userGroup = result.userGroup;
                }
                this.changeDetectorRef.markForCheck();
            }
        });
    }
    initializeNewSubStep(): IStepInProcessModel {
        const newStep: IStepInProcessModel = {
            name: '',
            quyens: [],
            deadlineTime: 0,
        };
        return newStep;
    }
    selectMultipleDocCodes(event: any, quyen: any) {
        let step: IStepInProcessModel;
        if (
            this.currentTab &&
            this.selectedSubStep &&
            this.selectedStepIndex !== null &&
            this.selectedSubStepIndex !== null
        ) {
            const branchArray =
                this.currentTab === 'branchDocPass'
                    ? this.buocQuyTrinhs[this.selectedStepIndex].branchDocPass
                    : this.buocQuyTrinhs[this.selectedStepIndex].branchDocFail;
            step = branchArray[this.selectedSubStepIndex];
        } else {
            step = this.buocQuyTrinhs[this.indexSelectedBuoc];
        }

        step.allowDraftingDocCodes = event.value;
        this.changeDetectorRef.markForCheck();
    }
    clearStepStatus(role: any, statusKey: string, statusIdKey: string) {
        let step: IStepInProcessModel;
        if (
            this.currentTab &&
            this.selectedSubStep &&
            this.selectedStepIndex !== null &&
            this.selectedSubStepIndex !== null
        ) {
            const branchArray =
                this.currentTab === 'branchDocPass'
                    ? this.buocQuyTrinhs[this.selectedStepIndex].branchDocPass
                    : this.buocQuyTrinhs[this.selectedStepIndex].branchDocFail;
            step = branchArray[this.selectedSubStepIndex];
        } else {
            step = this.buocQuyTrinhs[this.indexSelectedBuoc];
        }

        step[statusKey] = null;
        step[statusIdKey] = null;
        this.changeDetectorRef.markForCheck();
    }

    /**
     *
     * @returns lấy danh sách bước quy trình có thể trả về (theo quy trình rẽ nhánh Đạt hoặc Không Đạt)
     */
    getBuocQuyTrinhCanGiveBack() {
        let buocQuyTrinhCanGiveBackList = [];
        let n = this.buocQuyTrinhs.length - 1;
        for (let index in this.buocQuyTrinhs) {
            if (Number(index) < n) {
                buocQuyTrinhCanGiveBackList.push(this.buocQuyTrinhs[index]);
            } else {
                buocQuyTrinhCanGiveBackList.push(this.buocQuyTrinhs[index]);
                let fielName =
                    this.selectedBuoc['isDocPass'] ?? true
                        ? 'branchDocPass'
                        : 'branchDocFail';
                let buocQuyTrinhsBranch = this.buocQuyTrinhs[index][fielName];
                if (!!buocQuyTrinhsBranch?.length) {
                    buocQuyTrinhCanGiveBackList =
                        buocQuyTrinhCanGiveBackList.concat(buocQuyTrinhsBranch);
                }
            }
        }
        return buocQuyTrinhCanGiveBackList;
    }
    clickToAddToIndex(index) {
        let _newStep: IStepInProcessModel = {
            name: '',
            quyens: [],
            deadlineTime: 0,
        };
        this.buocQuyTrinhs.splice(index + 1, 0, _newStep);
        this.arrCheckRegex.splice(index + 1, 0, false);
    }
}
