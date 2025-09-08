import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { DanhSachDoanhNghiepService } from '../danh-sach-doanh-nghiep.service';
import { ShareModule } from 'app/core/share.module';
import { ICompanyModel } from 'app/models/Company.Model';
import { takeUntil } from 'rxjs';
import { MatTableModule } from '@angular/material/table';
import { FormBuilder, FormControl, UntypedFormGroup } from '@angular/forms';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { BlurFormatDateService } from 'app/services/blurFormatDate.service';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatSelectModule } from '@angular/material/select';
import { HttpClient } from '@angular/common/http';

@Component({
    selector: 'app-detail-doanh-nghiep',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTableModule,
        MatPaginatorModule,
        MatDatepickerModule,
        MatNativeDateModule,
        MatAutocompleteModule,
        MatSelectModule,
    ],
    templateUrl: './detail-doanh-nghiep.component.html',
    styleUrls: ['./detail-doanh-nghiep.component.scss'],
})
export class DetailDoanhNghiepComponent extends BaseComponent {
    arrStringFormat: any[] = [];
    doanhNghiep: ICompanyModel;
    dataSource: any[] = [];
    displayComlumn: string[] = [
        'stt',
        'casCode',
        'tenKhoaHoc',
        'tenTiengAnh',
        'tenTiengViet',
        'formulaChemical',
        'importInfo',
        'exportInfo',
    ];
    idCompany: string = '';
    searchForm: UntypedFormGroup;

    searchCtrl = new FormControl();
    selectedTienChats: string[] = [];
    allTienChats: any[] = [];
    filteredTienChats: string[] = [];

    constructor(
        private _danhSachDoanhNghiepService: DanhSachDoanhNghiepService,
        private _formBuilder: FormBuilder,
        private _httpClient: HttpClient,
        private _blurFormatDateService: BlurFormatDateService
    ) {
        super();
        this.idCompany = this._route.snapshot.paramMap.get('id');
    }
    ngOnInit(): void {
        this.searchForm = this._formBuilder.group({
            drugPrecursorIds: [],
            iupacName: [''],
            englishName: [''],
            vietNameseName: [''],
            licenseIssuedDate: [null],
            licenseIssuedDate_End: [null],
        });
        this._danhSachDoanhNghiepService.doanhNghiep
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response?.status) {
                    this.doanhNghiep = response.data;
                    this.dataSource = this.doanhNghiep.drugPrecursorList;
                    this.changeDetectorRef.markForCheck();
                }
            });
        this.getAllTienChat();
        this.searchCtrl.valueChanges.subscribe((value) => {
            this.filterTienChats(value);
        });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    btnSearch() {
        let _obj: any = this._api.getValue(this.searchForm, [
            {
                name: 'drugPrecursorIds',
            },
            {
                name: 'iupacName',
            },
            {
                name: 'englishName',
            },
            {
                name: 'vietNameseName',
            },
            {
                name: 'licenseIssuedDate',
                type: 'date',
            },
            {
                name: 'licenseIssuedDate_End',
                type: 'dateEnd',
            },
        ]);

        for (const key in _obj) {
            if (typeof _obj[key] === 'string') {
                _obj[key] = _obj[key].trim();
            }
        }

        _obj.drugPrecursorIds = this.allTienChats
            .filter((tienChat) =>
                _obj.drugPrecursorIds.includes(tienChat.casCode)
            )
            .map((tienChat) => tienChat.id);

        this._danhSachDoanhNghiepService
            .getCompanyInfoById(_obj, this.idCompany)
            .subscribe({
                error: (err) => {
                    this._danhSachDoanhNghiepService.doanhNghiep.next(null);
                },
            });
    }
    blurDate(event, formGroup, formCtrlName, arrStringFormat) {
        this._blurFormatDateService.blurFormatDate(
            event,
            this[formGroup],
            formCtrlName,
            this[arrStringFormat]
        );
    }
    backPage() {
        this._router.navigate(['home'], {
            queryParams: {
                isShowCompany: true,
            },
        });
        this._danhSachDoanhNghiepService.doanhNghiep.next(null);
    }

    getAllTienChat() {
        this._httpClient
            .get(this._api.allTienChat())
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.allTienChats = response.data;
                    this.filteredTienChats = this.allTienChats;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }

    filterTienChats(value: string) {
        let _obj: any = this._api.getValue(this.searchForm, [
            {
                name: 'drugPrecursorIds',
            },
            {
                name: 'iupacName',
            },
            {
                name: 'englishName',
            },
            {
                name: 'vietNameseName',
            },
            {
                name: 'licenseIssuedDate',
                type: 'date',
            },
            {
                name: 'licenseIssuedDate_End',
                type: 'dateEnd',
            },
        ]);

        const searchValue = value.trim().toLowerCase();
    
        const selectedValues = _obj.drugPrecursorIds || [];
    
        this.filteredTienChats = this.allTienChats.filter((tienChat) => {
            const casCode = tienChat.casCode ? tienChat.casCode.toLowerCase() : '';
            return casCode.includes(searchValue);
        });
    
        selectedValues.forEach((selectedCasCode) => {
            if (!this.filteredTienChats.some((tienChat : any) => tienChat.casCode === selectedCasCode)) {
                const selectedTienChat = this.allTienChats.find((tienChat) => tienChat.casCode === selectedCasCode);
                if (selectedTienChat) {
                    this.filteredTienChats.push(selectedTienChat);
                }
            }
        });
    }
}
