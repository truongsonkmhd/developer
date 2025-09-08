import { CommonModule, DatePipe } from '@angular/common';
import { HttpClient, HttpResponse } from '@angular/common/http';
import {
    ChangeDetectorRef,
    Component,
    Inject,
    Type
} from '@angular/core';
import {
    FormBuilder,
    UntypedFormGroup
} from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialog, MatDialogRef } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { UserService } from 'app/core/user/user.service';
import { User } from 'app/core/user/user.types';
import { IDocumentModel } from 'app/models/Document.Model';
import { ILicenseModel } from 'app/models/Licenses.Model';
import { IUserModel } from 'app/models/User.Model';
import { OnlyofficeEditorComponent } from 'app/modules/quan-ly-ho-so/only-office-editor';
import { QuanLyHoSoService } from 'app/modules/quan-ly-ho-so/quan-ly-ho-so.service';
import { takeUntil } from 'rxjs';

interface DocumentConfig {
    code: string;
    name: string;
    component: Type<any>;
}

@Component({
    selector: 'app-popup-tao-van-ban',
    templateUrl: './popup-tao-van-ban.component.html',
    styleUrls: ['./popup-tao-van-ban.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatAutocompleteModule,
        MatProgressSpinnerModule,
        MatTooltipModule,
        MatCheckboxModule,
        MatTableModule
    ],
})
export class PopupTaoVanBanComponent extends BaseComponent {
    isLoading: boolean = false;
    idUserGroup: string = '';
    title: string = '';
    xuLyForm: UntypedFormGroup;
    license: ILicenseModel | undefined;
    document: IDocumentModel;
    actionKey: string = '';
    userInfo: IUserModel;
    user: User;
    dataSource: DocumentConfig[] = [];
    displayedColumns: string[] = ['documentTypeCode', 'fileCode', 'fileName', 'action'];
    file: any;
    fileName: any;
    fileType: any;

    constructor(
        private _quanLyHoSoService: QuanLyHoSoService,
        private dialogRef: MatDialogRef<PopupTaoVanBanComponent>,
        private _formBuilder: FormBuilder,
        private _httpClient: HttpClient,
        private _datePipe: DatePipe,
        private _dialog: MatDialog,
        private _userService: UserService,
        private _changeDetectorRef: ChangeDetectorRef,
        private _matDialog: MatDialog,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.title = this.data?.title;
        this.idUserGroup = this.data?.idUserGroup;
        this.actionKey = this.data?.obj?.action;
        this.license = this.data?.license;
        this.document = this.data?.document;

        this._userService.user$.subscribe((user) => {
            if (user.id) {
                this.userInfo = user;
                this._changeDetectorRef.markForCheck();
            }
        });
    }

    ngOnInit(): void {
        this.xuLyForm = this._formBuilder.group({
            reason: [''],
        });
        this._quanLyHoSoService.getAllTemplateSupportDocByDocTypeCode(this.document?.documentTypeCode, true).pipe(takeUntil(this._unsubscribeAll))
            .subscribe((result: any) => {
                this.dataSource = result?.data
            });
    }

    openDocumentPopup(component: Type<any>): void {
        this.isLoading = true;
        this._changeDetectorRef.markForCheck();

        const dialogRef = this._matDialog.open(component, {
            width: '45vw',
            panelClass: 'overflow-auto',
            data: {
                license: this.license,
                document: this.document,
                userInfo: this.userInfo
            }
        });

        dialogRef.afterClosed().subscribe(result => {
            this.isLoading = false;
            this._changeDetectorRef.markForCheck();
            if (result) {
                console.log('Document created:', result);
            }
        });
    }

    save(): void {
        this.dialogRef.close();
    }
    downloadDocument(doc: any) {
        this._quanLyHoSoService.downloadTemplateFileSupportDocByDocument(doc.id, this.document?.id)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: HttpResponse<Blob>) => {
                const url = window.URL.createObjectURL(response.body);
                const link = document.createElement('a');
                link.href = url;
                let filename = '' ;
                const contentDisposition = response.headers.get('content-disposition');
                if (contentDisposition) {
                    const filenameRegex = /filename\*=UTF-8''([\w%. -]+)/gmi.exec(contentDisposition);
                    if (filenameRegex && filenameRegex.length > 1) {
                        filename = decodeURIComponent(filenameRegex[1].replace(/['"]/g, ''));
                    } else {
                        filename = contentDisposition.split('filename=')[1]?.trim().replace(/['"]/g, '');
                    }
                }
                link.setAttribute('download', filename);
                document.body.appendChild(link);
                link.click();
                document.body.removeChild(link);
                window.URL.revokeObjectURL(url);
            }, (error) => {
                console.error('Error downloading file:', error);
            });
    }
    closePopup(result: any = false): void {
        if (this.isLoading) return;
        this.dialogRef.close(result);
    }

    btnTao(doc: any) {
        this.isLoading = true;
        this._quanLyHoSoService.createSupportDocumentByTemplate(doc.id, this.document.id).subscribe({
            next: (result) => {
                this.isLoading = false;
                this._toast.success("Thêm mới thành công");
                this.closePopup(true);
                this.editDocumentOnline(result.data);   // mở popup cho phép chỉnh sửa online luôn thay vì nhập form
            },
            error: (err) => {
                this.isLoading = false;
                this.closePopup(false);
                console.error('Error occurred:', err);

                if (err.error && err.error.detail) {
                    const errorDetail = err.error.detail;
                    this._toast.error(errorDetail);
                } else {
                    console.error('No detail available for this error.');
                }
            },
        });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }

    editDocumentOnline(doc: any){
        this._dialog.open(OnlyofficeEditorComponent, {
            width: '80vw', 
            height: '80vh',
            data: {
                fileId: doc.id, 
                fileType: doc.extension,
                fileName: doc.fileName
            },
        });
    }
}