import { SelectionModel } from '@angular/cdk/collections';
import { CommonModule, DatePipe } from '@angular/common';
import { HTTP_INTERCEPTORS, HttpClient } from '@angular/common/http';
import {
    ChangeDetectionStrategy,
    Component,
    Inject,
    type OnInit,
} from '@angular/core';
import { FormControl, FormsModule } from '@angular/forms';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialog, MatDialogRef } from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { authInterceptor } from 'app/core/auth/auth.interceptor';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDocumentModel } from 'app/models/Document.Model';
import { IDrugPrecursorModel } from 'app/models/DrugPrecursor.Model';
import { ILicenseModel } from 'app/models/Licenses.Model';
import { differenceInCalendarDays } from 'date-fns';
import { debounceTime, takeUntil, forkJoin, mergeMap, throwError, from, map } from 'rxjs';
import { QuanLyHoSoService } from '../../quan-ly-ho-so.service';
import { PopupKetQuaXuLyComponent } from '../popup-ket-qua-xu-ly/popup-ket-qua-xu-ly.component';
import { PopupXuLyHangLoatComponent } from '../popup-xu-ly-hang-loat.component';
import { PageDirect } from 'app/models/PageDirection.Model';

@Component({
    selector: 'app-popup-danh-sach-phieu-trinh',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTableModule,
        MatPaginatorModule,
        MatCheckboxModule,
        MatSelectModule,
        FormsModule,
    ],
    providers: [
        DatePipe,

        {
            provide: HTTP_INTERCEPTORS,
            useFactory: authInterceptor,
            multi: true,
        },
    ],
    templateUrl: './popup-danh-sach-phieu-trinh.component.html',
    styleUrls: ['./popup-danh-sach-phieu-trinh.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopupDanhSachPhieuTrinhComponent extends BaseComponent implements OnInit {
    displayedColumns: string[] = [
        'stt',
        'loaiHoSo',
        'code',
        'purpose',
        'ngayTra',
        'stepStatusName',
        // 'thaoTac'
    ];
    hoSos: IDocumentModel[] = [];
    idDocuments: string[];
    isLoading: boolean = false;
    length: number = 0;
    stt: number = 1;
    selectedHoso: any = {};
    searchCtrl = new FormControl('');
    searchObj: IDocumentModel = {};
    selection = new SelectionModel<IDocumentModel>(true, []);
    reasonAllCtrl = new FormControl('');
    pageIndex: number = 0;
    isView: boolean = false;
    license: ILicenseModel | undefined;
    editDrugPrecursors: IDrugPrecursorModel[] = [];
    drugPrecursors: any[] = [];
    borderGates: any[] = [];
    ngayHetHanCtrl = new FormControl(null);
    soKyHieuCtrl = new FormControl();
    pageDir = PageDirect;

    constructor(
        private dialogRef: MatDialogRef<PopupXuLyHangLoatComponent>,
        private _quanLyHoSoService: QuanLyHoSoService,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private _httpClient: HttpClient,
        private _datePipe: DatePipe,
        private _dialog: MatDialog
    ) {
        super();
        this.idDocuments = data;
        this.getHoSoPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.reasonAllCtrl.valueChanges
            .pipe(debounceTime(500))
            .subscribe((newValue) => {
                this.hoSos.map((ele: any) => {
                    if (this.selectedHoso[ele.id]) {
                        ele.reason = newValue;
                    }
                });
                this.changeDetectorRef.markForCheck();
            });
        this._quanLyHoSoService.danhSachPhieuTrinh
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((hoSos: any) => {
                if (hoSos && hoSos.data) {
                    this.stt = this.pageIndex * 5;
                    this.hoSos = hoSos.data.map((ele) => {
                        this.stt++;
                        if (this.selectedHoso[ele.id]) {
                            return this.selectedHoso[ele.id];
                        }
                        ele.stt = this.stt;
                        ele.reason = '';
                        return ele;
                    });
                    this.length = hoSos.totalRecord;
                } else {
                    this.hoSos = [];
                    this.length = 0;
                }
                this.isLoading = false;
                this.changeDetectorRef.markForCheck();
            });
    }
    btnSearch() {
        this.searchObj = {
            purpose: this.searchCtrl.value?.trim(),
            code: this.searchCtrl.value?.trim(),
        };
        this.getHoSoPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    getHoSoPaging(event: PageEvent) {
        if (this.isLoading) return;
        this.isLoading = true;
        this.pageIndex = event.pageIndex;
        this._quanLyHoSoService
            .listGiveBackByDocuments(
                this.idDocuments,
                event
            )
            .subscribe();
    }


    closePopup(result: any = false) {
        if (this.isLoading) return;
        this.isLoading = true;
        const resultData = { key: 'open' };
        this.dialogRef.close(resultData);
    }
    selectRow(event, element) {
        this.selection.toggle(element.id);
        if (event.checked) {
            if (this.reasonAllCtrl.value) {
                element.reason = this.reasonAllCtrl.value;
            }
            this.selectedHoso[element.id] = element;
        } else {
            element.reason = '';
            delete this.selectedHoso[element.id];
        }
    }
    isNearDeadline(document : IDocumentModel): boolean {
        const currentTime = new Date();
        const difference = differenceInCalendarDays(
            new Date(document?.processDeadlineTime),
            currentTime
        );
        return difference <= 2 && difference >= 0;
    }

    isOverdue(document: IDocumentModel): boolean {
        const currentTime = new Date();
        if (!document?.processDeadlineTime) {
            return false;
        }
    
        return new Date(document.processDeadlineTime) < currentTime;
    }

    clickToXuLyHoSo(hoSo: IDocumentModel) {
        const resultData = { key: 'close' };
        this.dialogRef.close(resultData);
        this._quanLyHoSoService.document.next(null);
        this._router.navigate(['ho-so/phieu-trinh', hoSo.id],{
            queryParams: {
                pageIndex: this.pageIndex,
                pageBack: this.pageDir.CANXULY,
            },
        });
    }
}
