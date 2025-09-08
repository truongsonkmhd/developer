import { Component, ElementRef } from '@angular/core';
import { MatDrawerToggleResult } from '@angular/material/sidenav';
import { BaseComponent } from 'app/core/base/Base.component';
import { QuanLyChucDanhComponent } from '../quan-ly-chuc-danh.component';
import { CommonModule } from '@angular/common';
import { ShareModule } from 'app/core/share.module';
import { IChucDanhModel } from 'app/models/ChucDanh.Model';
import { FormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatTooltipModule } from '@angular/material/tooltip';
import { QuanLyChucDanhService } from '../quan-ly-chuc-danh.service';
import { takeUntil } from 'rxjs';

@Component({
    selector: 'app-detail-chuc-danh',
    templateUrl: './detail-chuc-danh.component.html',
    styleUrls: ['./detail-chuc-danh.component.scss'],
    standalone: true,
    imports: [CommonModule, ShareModule, RouterLink, MatTooltipModule],
})
export class DetailChucDanhComponent extends BaseComponent {
    editMode: boolean = false;
    isLoading: boolean = false;
    rank: IChucDanhModel;
    rankForm: UntypedFormGroup;
    constructor(
        private _danhSachChucDanhComponent: QuanLyChucDanhComponent,
        private _formBuilder: FormBuilder,
        private _quanLyChucDanhService: QuanLyChucDanhService,
        private _el: ElementRef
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
        this._danhSachChucDanhComponent._detailDrawer.open();
        this.rankForm = this._formBuilder.group({
            id: [null],
            name: ['', [Validators.required]],
            code: ['', [Validators.required]],
            textDeligateSign: [''],
            textRankSign: [''],
        });
        this._quanLyChucDanhService.editMode
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((editMode) => {
                this.editMode = editMode;
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyChucDanhService.rank
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                this.editMode =
                    this._route.snapshot.queryParamMap.get('editMode') == 'true'
                        ? true
                        : false;
                if (response) {
                    this._danhSachChucDanhComponent._detailDrawer.open();

                    if (response.data) {
                        this.rank = response.data;
                        this.rankForm.patchValue({
                            name: this.rank.name,
                            code: this.rank.code,
                            textDeligateSign: this.rank.textDeligateSign,
                            textRankSign: this.rank.textRankSign,
                        });
                    }
                }
            });
    }
    btnSave() {
        if (this.rankForm.invalid) {
            for (const key of Object.keys(this.rankForm.controls)) {
                if (this.rankForm.controls[key].invalid) {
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

        let _obj: any = this._api.getValue(this.rankForm, [
            {
                name: 'code',
                type: 'string',
            },
            {
                name: 'name',
                type: 'string',
            },
            {
                name: 'textDeligateSign',
                type: 'string',
            },
            {
                name: 'textRankSign',
                type: 'string',
            },
        ]);

        if (_obj.code == '' || _obj.name == '') {
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }
        if (this.isLoading) return;
        this.isLoading = true;
        if (this.rank?.id) {
            _obj.id = this.rank.id;
            this._quanLyChucDanhService
                .updateRank(_obj)
                .subscribe((response) => {
                    this.isLoading = false;
                    if (response.status) {
                        this.processSucess(response);
                    }
                });
        } else {
            this._quanLyChucDanhService
                .createRank(_obj)
                .subscribe((response) => {
                    this.isLoading = false;
                    if (response.status) {
                        this.processSucess(response);
                    }
                });
        }
    }
    processSucess(response) {
        this.isLoading = false;
        this._toast.success(this._translocoService.translate(response.message));
        this._danhSachChucDanhComponent.isCreating = false;
        this._quanLyChucDanhService
            .getRanks({}, { pageIndex: 0, pageSize: 10, length: 10 })
            .subscribe();
        this._router.navigate([`/chuc-danh/`, response.data.id], {
            queryParams: {
                editMode: true,
            },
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
        this._danhSachChucDanhComponent.isCreating = false;
        return this._danhSachChucDanhComponent._detailDrawer.close();
    }
}
