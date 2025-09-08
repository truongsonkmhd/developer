import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, Inject, ChangeDetectorRef } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { takeUntil } from 'rxjs';
import { QuanLyHoSoService } from '../quan-ly-ho-so.service';
import { IStepDocModel } from 'app/models/StepDoc.Model';
import { MatSelectModule } from '@angular/material/select';
import { IUserModel } from 'app/models/User.Model';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import {
    FormBuilder,
    FormControl,
    FormsModule,
    ReactiveFormsModule,
    UntypedFormGroup,
} from '@angular/forms';

@Component({
    selector: 'app-popup-chuyen-tiep-buoc-xu-ly',
    templateUrl: './popup-chuyen-tiep-buoc-xu-ly.component.html',
    styleUrls: ['./popup-chuyen-tiep-buoc-xu-ly.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatSelectModule,
        MatAutocompleteModule,
        FormsModule,
        ReactiveFormsModule,
    ],
})
export class PopupChuyenTiepBuocXuLyComponent extends BaseComponent {
    idRequestEdit: string = '';
    isShowSelectUser: boolean = false;
    isLoading: boolean = false;
    pageIndex: number = 0;
    title: string = '';
    stepDocs: IStepDocModel[];
    searchUserCtrl = new FormControl();
    selectedStepDoc: IStepDocModel;
    selectedStepDocId: any;
    selectedUser: IUserModel;
    selectedUserId: any;
    xuLyForm: UntypedFormGroup;
    users: IUserModel[] = [];

    sttCurrentStep: any;

    constructor(
        private _dialogRef: MatDialogRef<PopupChuyenTiepBuocXuLyComponent>,
        private _quanLyHoSoService: QuanLyHoSoService,
        private _formBuilder: FormBuilder,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.title = this.data.title;
        this.idRequestEdit = this.data.obj.requestEditDocId;
        this.sttCurrentStep = this.data?.sttCurrentStep;
        this.getStepDoc();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.xuLyForm = this._formBuilder.group({
            reason: [''],
        });
        this._quanLyHoSoService.users
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((result: any) => {
                if (result.status) {
                    this.users = this.mergeArray(this.users, result.data);
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getStepDoc() {
        this._quanLyHoSoService
            .getStepDocRequestEdit(this.idRequestEdit)
            .subscribe((response) => {
                if (response.status) {
                    this.stepDocs = response.data;
                    console.log('stepDocs', this.stepDocs);
                } else {
                    this.stepDocs = [];
                }
                this.selectStep();
                this.changeDetectorRef.markForCheck();
            });
    }
    selectStep() {
        const nextStep = this.stepDocs
            .filter((step) => step.sttInProcess > this.sttCurrentStep)
            .sort((a, b) => a.sttInProcess - b.sttInProcess)[0];
        console.log('nextStep', nextStep);
        if (nextStep) {
            this.selectedStepDoc = nextStep;
            this.selectedUser = nextStep.defaultUser;
            // this.users = [this.selectedUser];
            // this.selectStepDoc(nextStep);
            this.users = [nextStep.defaultUser];
            this.selectedUser = this.selectedStepDoc.defaultUser;
            this.selectedUserId = nextStep.defaultUser.id;
            this.selectedStepDocId = nextStep.id;
        } else {
            const previousStep = this.stepDocs
                .filter((step) => step.sttInProcess < this.sttCurrentStep)
                .sort((a, b) => b.sttInProcess - a.sttInProcess)[0];

            if (previousStep) {
                this.selectedStepDoc = previousStep;
                // this.selectedUser = previousStep.defaultUser;
                // this.selectStepDoc(previousStep);
                this.users = [previousStep.defaultUser];
                this.selectedUser = this.selectedStepDoc.defaultUser;
                this.selectedUserId = previousStep.defaultUser.id;
                this.selectedStepDocId = previousStep.id;
            } else {
                this.selectedStepDoc = null;
                this.selectedUser = null;
            }
        }
    }

    selectUser(user: IUserModel) {
        this.selectedUser = user;
    }
    // selectStepDoc(stepDoc: IStepDocModel) {
    //     this.selectedStepDoc = stepDoc;
    //     if (this.selectedStepDoc.userInStepDocs.length == 0) {
    //         this.isShowSelectUser = true;
    //         this.users = [];
    //         this.getUserByGroup(this.selectedStepDoc.userGroup.id);
    //     } else {
    //         this.isShowSelectUser = false;
    //         this.selectedUser = this.selectedStepDoc.defaultUser;
    //         this.searchUserCtrl.setValue(
    //             this.selectedStepDoc.defaultUser.fullName
    //         );
    //     }
    // }

    mergeArray(arrFrom, arrTo) {
        arrTo.forEach((element) => {
            if (!arrFrom.some((ele) => ele.id == element.id)) {
                arrFrom.push(element);
            }
        });
        return arrFrom;
    }
    getUserByGroup(idUserGroup: string) {
        let _obj: IUserModel = {
            fullName: this.searchUserCtrl.value?.trim(),
            email: this.searchUserCtrl.value?.trim(),
            userName: this.searchUserCtrl.value?.trim(),
            phoneNumber: this.searchUserCtrl.value?.trim(),
        };
        this._quanLyHoSoService
            .searchAllUserByUserGroup(idUserGroup, _obj, {
                pageIndex: this.pageIndex,
                pageSize: 10,
                length: 10,
            })
            .subscribe((response) => {
                if (response.status) {
                    this.users = response.data;

                    const defaultUser = this.users.find(
                        (user) =>
                            user.id === this.selectedStepDoc?.defaultUser?.id
                    );

                    if (defaultUser) {
                        this.selectedUser = defaultUser;
                        this.selectedUserId = defaultUser.id;
                        this.searchUserCtrl.setValue(
                            this.selectedUser.fullName
                        );
                    } else {
                        this.selectedUser = null;
                    }

                    this.changeDetectorRef.markForCheck();
                } else {
                    this.users = [];
                    this.selectedUser = null;
                }
            });
    }

    btnXuLy() {
        if (this.isLoading) return;
        this.isLoading = true;
        let _obj = this.data.obj;
        _obj.nextUserId = this.selectedUser.id;
        _obj.assignStepStt = this.selectedStepDoc.sttInProcess;
        _obj.reason = this.xuLyForm.get('reason').value;
        this._quanLyHoSoService.processDocument(_obj).subscribe({
            next: (result) => {
                this.isLoading = false;
                if (result) {
                    this.closePopup(result);
                }
                this.changeDetectorRef.markForCheck();
            },
            error: (err) => {
                this.isLoading = false;
                this.changeDetectorRef.markForCheck();
            },
        });
    }
    closePopup(result: any = false) {
        if (this.isLoading) return;
        this.isLoading = true;
        this._dialogRef.close(result);
    }
}
