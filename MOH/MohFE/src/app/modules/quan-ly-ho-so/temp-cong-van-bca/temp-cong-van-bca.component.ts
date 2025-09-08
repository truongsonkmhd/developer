import { CommonModule } from '@angular/common';
import { HTTP_INTERCEPTORS, HttpClient } from '@angular/common/http';
import {
    ChangeDetectionStrategy,
    Component,
    Input,
    SimpleChanges,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { authInterceptor } from 'app/core/auth/auth.interceptor';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDocumentModel } from 'app/models/Document.Model';
import { takeUntil } from 'rxjs';
import { QuanLyHoSoService } from '../quan-ly-ho-so.service';

@Component({
    selector: 'app-temp-cong-van-bca',
    templateUrl: './temp-cong-van-bca.component.html',
    styleUrls: ['./temp-cong-van-bca.component.scss'],
    standalone: true,
    imports: [CommonModule, ShareModule, MatTableModule, FormsModule],
    providers: [
        {
            provide: HTTP_INTERCEPTORS,
            useValue: authInterceptor,
            multi: true,
        },
    ],
})
export class TempCongVanBcaComponent extends BaseComponent {
    @Input() document: IDocumentModel = {};
    @Input() dataSource: any[] = [];
    @Input() customFormalitys: any[] = [];
    @Input() borderGates: any[] = [];
    @Input() signName: string = '';
    @Input() deligateName: string = '';
    @Input() rankName: string = '';
    displayColumn: string[] = [
        'stt',
        'traceName',
        'englishName',
        'thanhPhan',
        'quantityUnitName',
        'remainingQuantity',
        'describe',
        'borderGate',
        'cus',
        'customer',
    ];
    nowDate = new Date();
    @Input() soCongVan: string = '';
    constructor(private _quanLyHoSoSer: QuanLyHoSoService) {
        super();
    }
    ngOnInit(): void {
        this._quanLyHoSoSer.dispatchNumber
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response) => {
                if (response) {
                    this.soCongVan = response;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }

    ngOnChanges(changes: SimpleChanges): void {
        //Called before any other lifecycle hook. Use it to inject dependencies, but avoid any serious work here.
        //Add '${implements OnChanges}' to the class.
        console.log('change: ', changes);
        
        if (changes['borderGates']?.firstChange) {
            this.borderGates = changes['borderGates'].currentValue;
            this.changeDetectorRef.markForCheck();
        }
        if (changes['dataSource']?.firstChange) {
            this.dataSource = changes['dataSource'].currentValue;
            this.changeDetectorRef.markForCheck();
        }
        if (changes['customFormalitys']?.firstChange) {
            this.customFormalitys = changes['customFormalitys'].currentValue;
            this.changeDetectorRef.markForCheck();
        }
        if (changes['rankName']?.firstChange) {
            this.rankName = changes['rankName'].currentValue;
            this.changeDetectorRef.markForCheck();
        }
        if (changes['deligateName']?.firstChange) {
            this.deligateName = changes['deligateName'].currentValue;
            this.changeDetectorRef.markForCheck();
        }
        if (changes['signName']?.firstChange) {
            this.signName = changes['signName'].currentValue;
            this.changeDetectorRef.markForCheck();
        }
    }
}
