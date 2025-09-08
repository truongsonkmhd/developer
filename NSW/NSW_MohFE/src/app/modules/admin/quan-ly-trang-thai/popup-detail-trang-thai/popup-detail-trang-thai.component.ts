import { CommonModule } from '@angular/common';
import { Component, ElementRef, inject } from '@angular/core';
import { DetailTrangThaiComponent } from '../detail-trang-thai/detail-trang-thai.component';
import { ShareModule } from 'app/core/share.module';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink } from '@angular/router';
import { QuanLyTrangThaiComponent } from '../quan-ly-trang-thai.component';
import { FormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { IStepStatusModel } from 'app/models/StepStatus.Model';
import { QuanLyTrangThaiService } from '../quan-ly-trang-thai.service';
import { MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { MatDrawerToggleResult } from '@angular/material/sidenav';
import { HotToastService } from '@ngneat/hot-toast';

@Component({
    selector: 'app-popup-detail-trang-thai',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTooltipModule,
        RouterLink,
        DetailTrangThaiComponent,
    ],
    providers: [
        {
            provide: DetailTrangThaiComponent,
            useExisting: PopupDetailTrangThaiComponent,
        },
        QuanLyTrangThaiComponent,
    ],
    templateUrl: './popup-detail-trang-thai.component.html',
    styleUrls: ['./popup-detail-trang-thai.component.scss'],
})
export class PopupDetailTrangThaiComponent extends DetailTrangThaiComponent {
    public _toast = inject(HotToastService);
    constructor(
        private dialogRef: MatDialogRef<PopupDetailTrangThaiComponent>,
        protected _danhSachTrangThaiComponent: QuanLyTrangThaiComponent,
        protected _formBuilder: FormBuilder,
        protected _quanLyTrangThaiService: QuanLyTrangThaiService,
        protected _ele: ElementRef
    ) {
        super(
            _danhSachTrangThaiComponent,
            _formBuilder,
            _quanLyTrangThaiService,
            _ele
        );
    }
    ngOnInit(): void {
        super.ngOnInit();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    btnSave() {
        if (this.stepStatusForm.invalid) {
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }
        let _obj: IStepStatusModel = this._api.getValue(this.stepStatusForm, [
            {
                name: 'code',
            },
            {
                name: 'name',
            },
        ]);
        this._quanLyTrangThaiService
            .createStepStatus(_obj)
            .subscribe((response) => {
                this.isLoading = false;
                if (response.status) {
                    this._toast.success(
                        this._translocoService.translate('processSuccess')
                    );
                    this.closeDrawer(true);
                }
            });
    }
    closeDrawer(result: any = false): Promise<MatDrawerToggleResult> {
        this.dialogRef.close(result);
        return;
    }
}
