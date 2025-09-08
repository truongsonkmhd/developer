import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, Input } from '@angular/core';
import { FormBuilder, FormsModule } from '@angular/forms';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatRadioModule } from '@angular/material/radio';
import { MatTableModule } from '@angular/material/table';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { LoaiHinhENUM } from 'app/models/Document.Model';

@Component({
    selector: 'app-tthc-04',
    templateUrl: './tthc-04.component.html',
    styleUrls: ['./tthc-04.component.scss'],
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
export class Tthc04Component extends BaseComponent {
    @Input() data: any
    document: any | undefined;
    loaiHinh = LoaiHinhENUM;
    borderGates: any[] = [];
    customFormalitys: any[] = [];
    dataSource: any;
    vehicles: any[] = [];
    isDocPass = null;
    constructor(
        private _httpClient: HttpClient,
        private fb: FormBuilder
    ) {
        super();
    }
    ngOnInit(): void {

    }

    ngOnChanges(): void {
        this.dataSource = this.data
        this.isDocPass = this.dataSource?.documentDTO?.isDocPass;
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    getStampClass(): string {
        switch (this.isDocPass) {
            case null:
                return 'stamp-pending';
            case true:
                return 'stamp-pass';
            case false:
                return 'stamp-fail';
            default:
                return 'stamp-pending';
        }
    }
}
