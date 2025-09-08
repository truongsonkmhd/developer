import { CommonModule } from "@angular/common";
import { ChangeDetectionStrategy, Component } from "@angular/core";
import { FormBuilder, FormControl, ReactiveFormsModule, UntypedFormGroup } from "@angular/forms";
import { MatNativeDateModule } from "@angular/material/core";
import { MatDatepickerModule } from "@angular/material/datepicker";
import { MatPaginatorModule, PageEvent } from "@angular/material/paginator";
import { MatSelectModule } from "@angular/material/select";
import { MatSnackBarModule } from "@angular/material/snack-bar";
import { MatTableModule } from "@angular/material/table";
import { MatTooltipModule } from "@angular/material/tooltip";
import { BaseComponent } from "app/core/base/Base.component";
import { ShareModule } from "app/core/share.module";
import { ISignatureInfo } from "app/models/Signature.Model";
import { ChuKyService } from "../chu-ky.service";
import { takeUntil } from "rxjs";
import { CauHinhChuKyComponent } from "./cau-hinh-chu-ky/cau-hinh-chu-ky.component";
import { MatDialog } from "@angular/material/dialog";
import { FuseConfirmationService } from "@fuse/services/confirmation";

@Component({
    selector: 'app-thong-tin-doanh-nghiep',
    templateUrl: './thong-tin-doanh-nghiep.component.html',
    standalone: true,
    changeDetection: ChangeDetectionStrategy.OnPush,
    imports: [
        MatSelectModule,
        MatTableModule,
        ReactiveFormsModule,
        ShareModule,
        MatDatepickerModule,
        MatNativeDateModule,
        CommonModule,
        MatSnackBarModule,
        MatTooltipModule,
        MatPaginatorModule,
    ],
})
export class ThongTinDoanhNghiepComponent extends BaseComponent {
    displayedColumns: string[] = [
        'stt',
        'tenChuKy',
        'chucDanhKy',
        'nguoiKy',
        'anhChuKy',
        'thaoTac',
    ];
    isNangCao: boolean = false;
    searchForm: UntypedFormGroup;
    searchControl = new FormControl('');
    lengthChuKy: number = 0;
    pageIndex: number = 0;
    signatures: ISignatureInfo[] = [];
    constructor(
        private _fb: FormBuilder,
        private _chuKyService: ChuKyService,
        private _dialog: MatDialog,
        private _fuseConfirmService: FuseConfirmationService,
    ) {
        super();
        this.pageIndex = this._route.snapshot.queryParamMap.get('pageIndex')
            ? parseInt(this._route.snapshot.queryParamMap.get('pageIndex'))
            : 0;
    }

    ngOnInit(): void {
        this.searchForm = this._fb.group({
            name: [''],
            filename: [''],
        });
        this._chuKyService.signatureInfo
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((chuKy: any) => {
                console.log('chuKy', chuKy);
                if (chuKy && chuKy.data) {
                    this.signatures = chuKy.data;
                    this.lengthChuKy = chuKy.totalRecord;
                } else {
                    this.signatures = [];
                    this.lengthChuKy = 0;
                }
                this.changeDetectorRef.markForCheck();
            })
    }

    btnClear() {
        this.searchForm.reset();
    }

    btnSearch() {
        const fakePageEvent: PageEvent = {
            pageIndex: 0,
            pageSize: 10,
            length: 0,
        };

        if (this.isNangCao) {
            this.getChuKy(fakePageEvent);
        } else {
            this.getChuKyNormal(fakePageEvent);
        }
    }

    onPageChange(event: PageEvent): void {
        if (this.isNangCao) {
            this.getChuKy(event);
        } else {
            this.getChuKyNormal(event);
        }
    }

    getChuKy(event: PageEvent) {
        const pageEvent: PageEvent = {
            pageIndex: event.pageIndex,
            pageSize: event.pageSize,
            length: 0,
        };
        const sort = 'stt,desc';
        const dto = {
            name: this.searchForm.get('name')?.value,
            fileName: this.searchForm.get('filename')?.value
        }

        this._chuKyService.searchChuKy(dto, pageEvent, sort).subscribe({
            error: () => {
                this._chuKyService.signatureInfo.next([]);
            }
        })
    }

    getChuKyNormal(event: PageEvent) {
        const pageEvent: PageEvent = {
            pageIndex: event.pageIndex,
            pageSize: event.pageSize,
            length: 0,
        };
        const sort = 'stt,desc';

        this._chuKyService.searchChuKyNormal(this.searchControl.value?.trim() || null, pageEvent, sort)
            .subscribe({
                error: () => {
                    this._chuKyService.signatureInfo.next([])
                }
            })
    }

    dialogAddSignature() {
        const dialogRef = this._dialog.open(CauHinhChuKyComponent, {
            width: '100%',      
            maxWidth: '500px',
            data: null,
            disableClose: true,
            panelClass: 'overflow-auto',
        });

        dialogRef.afterClosed().subscribe((res) => {
            if (res && res.status) {
                const fakePageEvent: PageEvent = {
                    pageIndex: 0,
                    pageSize: 10,
                    length: 0,
                };
                this.getChuKyNormal(fakePageEvent);
            }
        })
    }

    dialogUpdate(signature) {
        if (!signature) return;
        const dialogRef = this._dialog.open(CauHinhChuKyComponent, {
            width: '100%',      
            maxWidth: '500px',
            data: signature,
            disableClose: true,
            panelClass: 'overflow-auto'
        })

        dialogRef.afterClosed().subscribe((res) => {
            if (res && res.status) {
                const fakePageEvent: PageEvent = {
                    pageIndex: 0,
                    pageSize: 10,
                    length: 0,
                };
                this.getChuKyNormal(fakePageEvent);
            }
        })
    }

    dialogConfirmDelete(signature) {
        if (!signature) return;
        const confirmDialog = this._fuseConfirmService.open({
            title: this._translocoService.translate('banCoChacChan'),
            message: this._translocoService.translate('delete') + ' ' + this._translocoService.translate('signature') + ' ' + signature.name,
        });
        confirmDialog.afterClosed().subscribe((res) => {
            if (res) {
                this._chuKyService
                    .deleteChuKy(signature.id)
                    .pipe(takeUntil(this._unsubscribeAll))
                    .subscribe((res) => {
                        if (res.status) {
                            const fakePageEvent: PageEvent = {
                                pageIndex: 0,
                                pageSize: 10,
                                length: 0,
                            };
                            this.getChuKyNormal(fakePageEvent);
                        }
                    });
            }
        });
    }
}