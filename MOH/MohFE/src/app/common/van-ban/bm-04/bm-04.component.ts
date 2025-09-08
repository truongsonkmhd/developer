import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { result } from 'lodash';
import { CommonModule } from '@angular/common';
import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IUserModel } from 'app/models/User.Model';
import { SelectionModel } from '@angular/cdk/collections';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { HttpClient } from '@angular/common/http';
import { takeUntil } from 'rxjs';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatRadioModule } from '@angular/material/radio';
import { FormBuilder, FormControl, FormGroup, FormsModule } from '@angular/forms';

@Component({
    selector: 'app-bm-04',
    templateUrl: './bm-04.component.html',
    styleUrls: ['./bm-04.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatCheckboxModule,
        MatTableModule,
        MatPaginatorModule,
        MatRadioModule,
        FormsModule,
    ],
})
export class Bm04Component extends BaseComponent {
    requestForm: FormGroup;
    dataSource = new MatTableDataSource<IUserModel[]>([]);
    length: number = 0;
    listUser: IUserModel[] = [];
    users: IUserModel[];
    searchUser: IUserModel = {};
    selectedUser: any;
    selection = new SelectionModel<any>(true, []);
    searchCtrl = new FormControl('');
    constructor(
        private _dialogRef: MatDialogRef<Bm04Component>,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private _httpClient: HttpClient,
        private fb: FormBuilder
    ) {
        super();
        this.requestForm = this.fb.group({
            number: [''],
            day: [''],
            month: [''],
            year: [''],
            fullName: [''],
            workplace: [''],
            address: [''],
            phone: [''],
            email: [''],
            requirements: [''],
            requirement1: [''],
            requirement2: [''],
            requirement3: [''],
            requirement4: [''],
            reason: [''],
            contactName: [''],
            contactPhone: [''],
            guidance: ['']
        });
    }
    ngOnInit(): void { }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    closeDialog(result: any = false) {
        this.selection.clear();
        this.changeDetectorRef.markForCheck();
        this._dialogRef.close(result);
    }
}
