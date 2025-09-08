import { CommonModule } from '@angular/common';
import { Component, ViewChild } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { QuanLyDieuKhoanComponent } from '../quan-ly-dieu-khoan.component';
import { QuanLyDieuKhoanService } from '../quan-ly-dieu-khoan.service';
import { takeUntil } from 'rxjs';
import { TermModel } from 'app/models/Term.Model';
import { FormBuilder, FormsModule, UntypedFormGroup, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatTooltipModule } from '@angular/material/tooltip';
import { QuillModule } from 'ngx-quill';
import Quill from 'quill';

@Component({
    selector: 'app-detail-dieu-khoan',
    templateUrl: './detail-dieu-khoan.component.html',
    styleUrls: ['./detail-dieu-khoan.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        RouterLink,
        MatTooltipModule,
        QuillModule,

        FormsModule,
    ],
})
export class DetailDieuKhoanComponent extends BaseComponent {
    @ViewChild('editQuill', { static: true }) editQuill: any;
    editMode: boolean = false;
    editorContent: string = ''; // Nội dung Quill

    isLoading: boolean = false;
    term: TermModel = {};
    termForm: UntypedFormGroup;
    quillModules: any = {
        toolbar: [
            [{ header: [1, 2, 3, 4, false] }],
            ['bold', 'italic', 'underline'],
            [{ align: [] }],
            ['clean'],
        ],
    };
    constructor(
        private _danhSachDieuKhoan: QuanLyDieuKhoanComponent,
        private _quanLyDieuKhoanService: QuanLyDieuKhoanService,
        private _formBuilder: FormBuilder
    ) {
        super();
        this.editMode =
            this._route.snapshot.queryParamMap.get('editMode') == 'true'
                ? true
                : false;
    }

    ngOnInit(): void {
        this._danhSachDieuKhoan?._detailDrawer?.open();
        this.termForm = this._formBuilder.group({
            description: [''],
            content: [''],
        });
        this._quanLyDieuKhoanService.editMode
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((editMode) => {
                this.editMode = editMode;
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyDieuKhoanService.term
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                this.editMode =
                    this._route.snapshot.queryParamMap.get('editMode') == 'true'
                        ? true
                        : false;
                this._danhSachDieuKhoan._detailDrawer.open();
                if (response?.data) {
                    this.term = response.data;
                    this.termForm.patchValue({
                        description: this.term.description,
                        content: this.term.content,
                    });
                    this.editorContent = this.term.content;
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    onEditorCreated(quill: Quill) {
        // Đặt căn lề trái cho toàn bộ nội dung khi khởi tạo
        quill.format('align', 'left');
    }

    btnSave() {
        if (this.termForm.invalid) {
            return this._toast.error(
                this._translocoService.translate('invalid')
            );
        }
        let _obj: TermModel = this._api.getValue(this.termForm, [
            {
                name: 'description',
            },
        ]);
        _obj.content = this.editorContent;

        // không nhập gì thì báo lỗi ra được còn nếu cách cách cách thì đang không nhận\\
        if (!_obj.content || _obj.content.trim().length === 0) {
            return this._toast.error(
                this._translocoService.translate('invalid') 
            );
        }
        if (this.term.id) {
            _obj.isDeleted = this.term.isDeleted;
            _obj.id = this.term.id;
            this._quanLyDieuKhoanService
                .updateTerm(this.term.id, _obj)
                .subscribe((response) => {
                    this.isLoading = false;
                    if (response.status) {
                        this.processSucess(response);
                    }
                });
        } else {
            this._quanLyDieuKhoanService
                .createTerm(_obj)
                .subscribe((response) => {
                    this.isLoading = false;
                    if (response.status) {
                        this.term = response.data;
                        this.processSucess(response);
                    }
                });
        }
    }
    processSucess(response) {
        this.isLoading = false;
        this._toast.success(this._translocoService.translate(response.message));
        this._danhSachDieuKhoan.isCreating = false;
        this._quanLyDieuKhoanService
            .searchAllTerms({}, { pageIndex: 0, pageSize: 10, length: 10 })
            .subscribe();
        this._router.navigate([`/dieu-khoan/`, response.data.id], {
            queryParams: {
                editMode: true,
            },
        });
    }

    closeDrawer() {
        this._danhSachDieuKhoan.isCreating = false;
        return this._danhSachDieuKhoan._detailDrawer.close();
    }
    toggleEditMode() {
        this._quanLyDieuKhoanService.term.next(null);
        this._quanLyDieuKhoanService.editMode.next(true);
        this._router.navigate(['/dieu-khoan/', this.term.id], {
            relativeTo: this._route,
            queryParams: {
                editMode: true,
            },
        });
    }
}
