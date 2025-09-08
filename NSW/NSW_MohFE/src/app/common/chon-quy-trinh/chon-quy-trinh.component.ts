import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, Inject, ViewChild } from '@angular/core';
import { FormControl } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import {
    MatPaginator,
    MatPaginatorModule,
    PageEvent,
} from '@angular/material/paginator';
import { MatRadioModule } from '@angular/material/radio';
import { MatTableModule } from '@angular/material/table';
import { ApiService } from 'app/core/api/api.service';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IProcessesModel, LoaiQuyTrinh } from 'app/models/Processes.Model';
import { takeUntil } from 'rxjs';

@Component({
    selector: 'app-chon-quy-trinh',
    templateUrl: './chon-quy-trinh.component.html',
    styleUrls: ['./chon-quy-trinh.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTableModule,
        MatRadioModule,
        MatPaginatorModule,
    ],
})
export class ChonQuyTrinhComponent extends BaseComponent {
    @ViewChild('#paginator', { static: true }) paginator: MatPaginator;
    displayedColumns: string[] = ['stt', 'code', 'name', 'select'];
    loaiQuyTrinh = LoaiQuyTrinh;
    length: number = 0;
    searchObj: IProcessesModel = {
        isDeleted: false,
    };
    searchControl = new FormControl('');
    selectedQuyTrinh: IProcessesModel;
    quyTrinhs: IProcessesModel[] = [];
    constructor(
        private _dialogRef: MatDialogRef<ChonQuyTrinhComponent>,
        private _http: HttpClient,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.searchObj.loaiQuyTrinh = this.data.loaiQuyTrinh;
        if (this.data.quyTrinh) {
            this.selectedQuyTrinh = this.data.quyTrinh;
        }
        this.btnSearch();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    searchQuyTrinh(event: PageEvent) {
        this._http
            .post(this._api.admin_SearchAllProcesses(event), this.searchObj)
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.length = response.totalRecord;
                    let i = 1;
                    this.quyTrinhs = response.data.filter((ele) => {
                        ele.stt = i;
                        i++;
                        return ele;
                    });
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    selectQuyTrinh(quyTrinh: IProcessesModel) {
        this.selectedQuyTrinh = quyTrinh;
    }
    btnSearch() {
        this.searchObj = {
            code: this.searchControl.value?.trim(),
            name: this.searchControl.value?.trim(),
            loaiQuyTrinh: this.data.loaiQuyTrinh,
            isDeleted: false,
        };

        this.searchQuyTrinh({
            pageIndex: 0,
            pageSize: 10,
            length: 10,
        });
    }
    btnSave() {
        this.closePopup(this.selectedQuyTrinh);
    }
    closePopup(result: any = false) {
        this._dialogRef.close(result);
    }
}
