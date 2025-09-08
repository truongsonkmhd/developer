import { CommonModule } from '@angular/common';
import { Component, ElementRef } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { QuanLyTrangThaiComponent } from '../quan-ly-trang-thai.component';
import { MatDrawerToggleResult } from '@angular/material/sidenav';
import { QuanLyTrangThaiService } from '../quan-ly-trang-thai.service';
import { FormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { takeUntil } from 'rxjs';
import { IStepStatusModel } from 'app/models/StepStatus.Model';
import { ShareModule } from 'app/core/share.module';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink } from '@angular/router';

@Component({
    selector: 'app-detail-trang-thai',
    standalone: true,
    imports: [CommonModule, ShareModule, MatTooltipModule, RouterLink],
    templateUrl: './detail-trang-thai.component.html',
    styleUrls: ['./detail-trang-thai.component.scss'],
})
export class DetailTrangThaiComponent extends BaseComponent {
    editMode: boolean = false;
    isLoading: boolean = false;
    stepStatusForm: UntypedFormGroup;
    rankForm: UntypedFormGroup;
    stepStatus: IStepStatusModel = {};
    constructor(
        protected _danhSachTrangThaiComponent: QuanLyTrangThaiComponent,
        protected _formBuilder: FormBuilder,
        protected _quanLyTrangThaiService: QuanLyTrangThaiService,
        protected _el: ElementRef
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
        this._danhSachTrangThaiComponent?._detailDrawer?.open();
        this.stepStatusForm = this._formBuilder.group({
            id: [null],
            name: ['', [Validators.required]],
            code: ['', [Validators.required]],
        });
        this._quanLyTrangThaiService.editMode
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((editMode) => {
                this.editMode = editMode;
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyTrangThaiService.stepStatus
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response) {
                    this.editMode =
                        this._route.snapshot.queryParamMap.get('editMode') ==
                        'true'
                            ? true
                            : false;
                    this._danhSachTrangThaiComponent._detailDrawer.open();
                    if (response) {
                        if (response.data) {
                            this.stepStatus = response.data;
                            this.stepStatusForm.patchValue({
                                name: this.stepStatus.name,
                                code: this.stepStatus.code,
                            });
                        }
                    }
                }
            });
    }
    btnSave() {
        if (this.stepStatusForm.invalid) {
            for (const key of Object.keys(this.stepStatusForm.controls)) {
                if (this.stepStatusForm.controls[key].invalid) {
                    const eleInvalid = this._el.nativeElement.querySelector(
                        `[formControlName='${key}']`
                    );

                    eleInvalid.focus();
                    return this._toast.error(
                        this._translocoService.translate('invalid')
                    );
                }
            }
        }
        let _obj: IStepStatusModel = this._api.getValue(this.stepStatusForm, [
            {
                name: 'code',
                type: 'string',
            },
            {
                name: 'name',
                type: 'string',
            },
        ]);

        for (const key of Object.keys(_obj)) {
            if (_obj[key] == '') {
                return this._toast.error(
                    this._translocoService.translate('invalid')
                );
            }
        }

        if (this.stepStatus.id) {
            _obj.isDeleted = this.stepStatus.isDeleted;
            _obj.id = this.stepStatus.id;
            this._quanLyTrangThaiService
                .updateStepStatus(_obj)
                .subscribe((response) => {
                    this.isLoading = false;
                    if (response.status) {
                        this.processSucess(response);
                    }
                });
        } else {
            this._quanLyTrangThaiService
                .createStepStatus(_obj)
                .subscribe((response) => {
                    this.isLoading = false;
                    if (response.status) {
                        this.stepStatus = response.data;
                        this.processSucess(response);
                    }
                });
        }
    }
    processSucess(response) {
        this.isLoading = false;
        this._toast.success(this._translocoService.translate(response.message));
        this._danhSachTrangThaiComponent.isCreating = false;
        this._quanLyTrangThaiService
            .searchStepStatus(
                { isDeleted: false },
                { pageIndex: 0, pageSize: 10, length: 10 }
            )
            .subscribe();
        // this._quanLyTrangThaiService.getStepStatus().subscribe();
        this._router.navigate([`/trang-thai/`, response.data.id], {
            queryParams: {
                editMode: true,
            },
        });
    }

    toggleEditMode() {
        this._quanLyTrangThaiService.stepStatus.next(null);
        this._quanLyTrangThaiService.editMode.next(true);
        this._router.navigate(['/trang-thai/', this.stepStatus.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }

    closeDrawer(): Promise<MatDrawerToggleResult> {
        this._danhSachTrangThaiComponent.isCreating = false;
        return this._danhSachTrangThaiComponent._detailDrawer.close();
    }
}
