import { QuanLyTienChatComponent } from './../quan-ly-tien-chat.component';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { CommonModule } from '@angular/common';
import { Component, ElementRef, type OnInit } from '@angular/core';
import { QuanLyTienChatService } from '../quan-ly-tien-chat.service';
import { takeUntil } from 'rxjs';
import { IDrugPrecursorModel } from 'app/models/DrugPrecursor.Model';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink } from '@angular/router';
import { FormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { MatSelectModule } from '@angular/material/select';

@Component({
    selector: 'app-detail-tien-chat',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTooltipModule,
        RouterLink,
        MatSelectModule,
    ],
    templateUrl: './detail-tien-chat.component.html',
    styleUrls: ['./detail-tien-chat.component.scss'],
})
export class DetailTienChatComponent extends BaseComponent implements OnInit {
    editMode: boolean = false;
    isLoading: boolean = false;
    tienChat: IDrugPrecursorModel = {};
    tienChatForm: UntypedFormGroup;
    constructor(
        private _danhSachTienChat: QuanLyTienChatComponent,
        private _quanLyTienChatService: QuanLyTienChatService,
        private _formBuilder: FormBuilder,
        private _el: ElementRef
    ) {
        super();
    }
    ngOnInit(): void {
        this._danhSachTienChat?._detailDrawer?.open();
        this.tienChatForm = this._formBuilder.group({
            casCode: ['', [Validators.required]],
            hsCode: ['', [Validators.required]],
            englishName: ['', [Validators.required]],
            vietNameseName: ['', [Validators.required]],
            iupacName: ['', [Validators.required]],
            formulaChemical: ['', [Validators.required]],
            describe: [''],
            drugPrecursorType: [''],
        });
        this._quanLyTienChatService.editMode
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((editMode) => {
                this.editMode = editMode;
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyTienChatService.tienChat
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                this.editMode =
                    this._route.snapshot.queryParamMap.get('editMode') == 'true'
                        ? true
                        : false;
                this._danhSachTienChat._detailDrawer.open();

                if (response?.status) {
                    this.tienChat = response.data;
                    this.tienChatForm.patchValue({
                        casCode: this.tienChat.casCode,
                        hsCode: this.tienChat.hsCode,
                        englishName: this.tienChat.englishName,
                        vietNameseName: this.tienChat.vietNameseName,
                        iupacName: this.tienChat.iupacName,
                        formulaChemical: this.tienChat.formulaChemical,
                        describe: this.tienChat.describe,
                        drugPrecursorType: this.tienChat.drugPrecursorType,
                    });
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    btnSave() {
        if (this.tienChatForm.invalid) {
            for (const key of Object.keys(this.tienChatForm.controls)) {
                if (this.tienChatForm.controls[key].invalid) {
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
        let _obj: IDrugPrecursorModel = this._api.getValue(this.tienChatForm, [
            {
                name: 'casCode',
                type: 'string',
            },
            {
                name: 'hsCode',
                type: 'string',
            },
            {
                name: 'englishName',
                type: 'string',
            },
            {
                name: 'vietNameseName',
                type: 'string',
            },
            {
                name: 'iupacName',
                type: 'string',
            },
            {
                name: 'formulaChemical',
                type: 'string',
            },
            {
                name: 'describe',
                type: 'string',
            },
            {
                name: 'drugPrecursorType',
                type: 'string',
            },
        ]);
        for (const key of Object.keys(_obj)) {
            if (
                key != 'drugPrecursorType' &&
                key != 'describe' &&
                _obj[key] == ''
            ) {
                return this._toast.error(
                    this._translocoService.translate('invalid')
                );
            }
        }
        if (this.tienChat.id) {
            _obj.isDeleted = this.tienChat.isDeleted;
            _obj.id = this.tienChat.id;
            this._quanLyTienChatService
                .updateTienChat(this.tienChat.id, _obj)
                .subscribe((response) => {
                    this.isLoading = false;
                    if (response.status) {
                        this.processSucess(response);
                    }
                });
        } else {
            _obj.isDeleted = false;
            this._quanLyTienChatService
                .createTienChat(_obj)
                .subscribe((response) => {
                    this.isLoading = false;
                    if (response.status) {
                        this.tienChat = response.data;
                        this.processSucess(response);
                    }
                });
        }
    }
    processSucess(response) {
        this.isLoading = false;
        this._toast.success(this._translocoService.translate(response.message));
        this._danhSachTienChat.isCreating = false;
        this._quanLyTienChatService
            .searchAllTienChat(
                { isDeleted: false },
                { pageIndex: 0, pageSize: 10, length: 10 }
            )
            .subscribe();
        this._router.navigate([`/tien-chat/`, response.data.id], {
            queryParams: {
                editMode: true,
            },
        });
    }
    toggleEditMode() {
        this._quanLyTienChatService.tienChat.next(null);
        this._quanLyTienChatService.editMode.next(true);
        this._router.navigate(['/tien-chat/', this.tienChat.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
    closeDrawer() {
        this._danhSachTienChat.isCreating = false;
        return this._danhSachTienChat._detailDrawer.close();
    }
}
