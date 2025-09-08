import { CommonModule } from '@angular/common';
import { Component, ViewChild } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { DanhSachDoanhNghiepService } from './danh-sach-doanh-nghiep.service';
import { takeUntil } from 'rxjs';
import { ShareModule } from 'app/core/share.module';
import { MatTableModule } from '@angular/material/table';
import { FormBuilder, FormControl, UntypedFormGroup } from '@angular/forms';
import { BlurFormatDateService } from 'app/services/blurFormatDate.service';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule, MatOption } from '@angular/material/core';
import { ICompanyModel } from 'app/models/Company.Model';
import { MatTooltipModule } from '@angular/material/tooltip';
import {
    MatPaginator,
    MatPaginatorModule,
    PageEvent,
} from '@angular/material/paginator';
import {
    MatAutocomplete,
    MatAutocompleteModule,
} from '@angular/material/autocomplete';
import { HttpClient } from '@angular/common/http';
import { TranslocoService } from '@ngneat/transloco';
import { MatSelectModule } from '@angular/material/select';

@Component({
    selector: 'app-danh-sach-doanh-nghiep',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTableModule,
        MatDatepickerModule,
        MatNativeDateModule,
        MatTooltipModule,
        MatPaginatorModule,
        MatAutocompleteModule,
        MatSelectModule,
    ],
    templateUrl: './danh-sach-doanh-nghiep.component.html',
    styleUrls: ['./danh-sach-doanh-nghiep.component.scss'],
})
export class DanhSachDoanhNghiepComponent extends BaseComponent {
    @ViewChild('provinceAuto') provinceAuto: MatAutocomplete;
    @ViewChild('districtAuto') districtAuto: MatAutocomplete;
    @ViewChild('wardAuto') wardAuto: MatAutocomplete;
    @ViewChild(MatPaginator, { static: true }) paginator: MatPaginator;
    arrStringFormat: any[] = [];
    doanhNghieps: ICompanyModel[] = [];
    displayedColumns: string[] = [
        'stt',
        'taxCode',
        'infor',
        'address',
        'quantityDoc',
        'thaotac',
    ];
    districts: any = [];
    districtCtrl = new FormControl('');
    filterProvinces: any = [];
    filterDistricts: any = [];
    filterWards: any = [];
    lengthDN: number = 0;
    searchObj: any = {};
    searchForm: UntypedFormGroup;
    selectedProvince: any;
    selectedDistrict: any;
    selectedWard: any;
    pageIndex: number = 0;
    provinces: any = [];
    provinceCtrl = new FormControl('');
    wards: any = [];
    wardCtrl = new FormControl('');
    startOfYear: Date = new Date();
    constructor(
        private _danhSachDoanhNghiepService: DanhSachDoanhNghiepService,
        private _formBuilder: FormBuilder,
        private _blurFormatDateService: BlurFormatDateService,
        private _httpClient: HttpClient,
        private _transloco: TranslocoService
    ) {
        super();
        this.pageIndex = this._route.snapshot.queryParamMap.get('pageIndex')
            ? parseInt(this._route.snapshot.queryParamMap.get('pageIndex'))
            : 0;
        this.startOfYear.setMonth(0);
        this.startOfYear.setDate(1);
        this.startOfYear.setHours(0, 0, 0);
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.searchForm = this._formBuilder.group({
            province: [null],
            district: [null],
            ward: [null],
            companyName: [''],
            documentReceiveTime: [this.startOfYear],
            documentReceiveTime_End: [null],
            taxCode: [''],
        });
        this.getProvinces();
        this._danhSachDoanhNghiepService.doanhNghieps
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    let i = this.pageIndex * 10 + 1;
                    this.doanhNghieps = response.data.filter((ele) => {
                        ele.stt = i;
                        i++;
                        return ele;
                    });
                    this.lengthDN = response.totalRecord;
                } else {
                    this.doanhNghieps = [];
                    this.lengthDN = 0;
                }
            });

        // this.paginator._intl.nextPageLabel = this._transloco.translate('nextPage');
        // this.paginator._intl.previousPageLabel = this._transloco.translate('prePage');

        // this.paginator._intl.getRangeLabel = (page: number, pageSize: number, length: number) => {
        //     const start = page * pageSize + 1;
        //     const end = (page + 1) * pageSize;
        //     return ` ${start} - ${end} ${this._transloco.translate('ofPage')} ${length}`;
        // };
        // this.changeDetectorRef.markForCheck();
    }
    btnSearch() {
        let _obj = this._api.getValue(this.searchForm, [
            {
                name: 'companyName',
                type: 'string',
            },
            {
                name: 'taxCode',
                type: 'string',
            },
            {
                name: 'documentReceiveTime',
                type: 'date',
            },
            {
                name: 'documentReceiveTime_End',
                type: 'dateEnd',
            },
        ]);

        this.searchObj = { ...this.searchObj, ..._obj };
        this.getDataPaging({
            pageIndex: this.pageIndex,
            pageSize: 10,
            length: 10,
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
    clickToDetailDoanhNghiep(doanhNghiep: ICompanyModel) {
        this._router.navigate(['/home/company', doanhNghiep.id]);
        this._danhSachDoanhNghiepService.doanhNghiep.next(null);
    }
    getDataPaging(event: PageEvent) {
        this.pageIndex = event.pageIndex;
        this._router.navigate([], {
            queryParams: {
                pageIndex: event.pageIndex,
            },
        });
        this._danhSachDoanhNghiepService
            .searchCompanyInfo(this.searchObj, event)
            .subscribe({
                error: () => {
                    this._danhSachDoanhNghiepService.doanhNghieps.next([]);
                },
            });
    }
    clickSelectProvince(province) {
        this.selectedProvince = province;
        this.searchObj.province = {
            id: this.selectedProvince.id,
        };
        this.clearDistrict();
        this.clearWard();
        this.getDistrictByProvince();
    }
    clickSelectDistrict(district) {
        this.selectedDistrict = district;
        this.searchObj.district = {
            id: this.selectedDistrict.id,
        };
        this.clearWard();
        this.getWardByDistrict();
    }
    clickSelectWard(ward) {
        this.selectedWard = ward;
        this.searchObj.ward = {
            id: this.selectedWard.id,
        };
    }
    clearProvince() {
        this.provinceCtrl.reset();
        this.districtCtrl.reset();
        this.wardCtrl.reset();
        this.selectedProvince = null;
        this.selectedDistrict = null;
        this.selectedWard = null;
        this.filterDistricts = [];
        this.filterWards = [];
        this.districts = [];
        this.wards = [];
        this.searchObj.province = null;
        this.searchObj.district = null;
        this.searchObj.ward = null;

        this.provinceAuto.options
            .find((data: MatOption) => data.selected)
            ?.deselect();
        this.filterProvinces = this.provinces;

        this.changeDetectorRef.markForCheck();
    }
    clearDistrict() {
        this.districtCtrl.reset();
        this.wardCtrl.reset();
        this.selectedDistrict = null;
        this.selectedWard = null;
        this.filterWards = [];
        this.wards = [];
        this.searchObj.district = null;
        this.searchObj.ward = null;
        this.districtAuto.options
            .find((data: MatOption) => data.selected)
            ?.deselect();
        this.filterDistricts = this.districts;
        this.changeDetectorRef.markForCheck();
    }
    clearWard() {
        this.wardCtrl.reset();
        this.selectedWard = null;
        this.filterWards = this.wards;
        this.wardAuto.options
            .find((data: MatOption) => data.selected)
            ?.deselect();
        this.searchObj.ward = null;
        this.filterWards = this.wards;
        this.changeDetectorRef.markForCheck();
    }
    blurProvince() {
        this.provinceCtrl.setValue(this.selectedProvince?.name);
    }
    blurDistrict() {
        this.districtCtrl.setValue(this.selectedDistrict?.name);
    }
    blurWard() {
        this.wardCtrl.setValue(this.selectedWard?.name);
    }
    filterValue(arrSrc, arrResult, value, keySearch) {
        const _value = value.trim().toLocaleLowerCase();
        this[arrResult] = this[arrSrc].filter((ele) => {
            return ele[keySearch].toLocaleLowerCase().includes(_value);
        });
        this.changeDetectorRef.markForCheck();
    }
    getProvinces() {
        this._httpClient
            .post(this._api.searchProvince(), {})
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.provinces = response.data;
                    this.filterProvinces = this.provinces;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getDistrictByProvince() {
        this._httpClient
            .post(
                this._api.searchDistrictByProvince(this.selectedProvince.id),
                {}
            )
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.districts = response.data;
                    this.filterDistricts = this.districts;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    getWardByDistrict() {
        this._httpClient
            .post(this._api.searchWardByDistrict(this.selectedDistrict.id), {})
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.wards = response.data;
                    this.filterWards = this.wards;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }

    onEnterSearch(event: KeyboardEvent): void {
        event.preventDefault();
        this.btnSearch();
    }
}
