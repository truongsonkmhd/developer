import { CommonModule } from '@angular/common';
import { Component, ViewChild } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { DanhSachTienChatService } from '../danh-sach-tien-chat.service';
import { takeUntil } from 'rxjs';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule } from '@angular/material/paginator';
import { FormBuilder, FormControl, UntypedFormGroup } from '@angular/forms';
import {
    MatAutocomplete,
    MatAutocompleteModule,
} from '@angular/material/autocomplete';
import { HttpClient } from '@angular/common/http';
import { MatNativeDateModule, MatOption } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { BlurFormatDateService } from 'app/services/blurFormatDate.service';

@Component({
    selector: 'app-detail-tien-chat',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatTableModule,
        MatPaginatorModule,
        MatAutocompleteModule,
        MatDatepickerModule,
        MatNativeDateModule,
    ],
    templateUrl: './detail-tien-chat.component.html',
    styleUrls: ['./detail-tien-chat.component.scss'],
})
export class DetailTienChatComponent extends BaseComponent {
    @ViewChild('provinceAuto') provinceAuto: MatAutocomplete;
    @ViewChild('districtAuto') districtAuto: MatAutocomplete;
    @ViewChild('wardAuto') wardAuto: MatAutocomplete;
    arrStringFormat: any[] = [];
    displayedColumns: string[] = [
        'stt',
        'taxCode',
        'infor',
        'address',
        'importInfo',
        'exportInfo',
    ];
    districts: any = [];
    districtCtrl = new FormControl('');
    isShowCompany: boolean = false;
    filterProvinces: any = [];
    filterDistricts: any = [];
    filterWards: any = [];
    provinceCtrl = new FormControl();
    provinces: any = [];
    searchForm: UntypedFormGroup;
    selectedProvince: any;
    selectedDistrict: any;
    selectedWard: any;
    searchObj: any = {};
    tienChat: any;
    wards: any[] = [];
    wardCtrl = new FormControl('');
    constructor(
        private _danhSachTienChatService: DanhSachTienChatService,
        private _formBuilder: FormBuilder,
        private _httpClient: HttpClient,
        private _blurFormatDateService: BlurFormatDateService
    ) {
        super();
    }
    ngOnInit(): void {
        this._route.queryParamMap.subscribe((value) => {
            this.isShowCompany =
                value['isShowCompany'] == 'true' ? true : false;
        });
        this.searchForm = this._formBuilder.group({
            province: [null],
            district: [null],
            ward: [null],
            companyName: [''],
            licenseIssuedDate: [null],
            licenseIssuedDate_End: [null],
            taxCode: [''],
        });
        this.getProvinces();
        this._danhSachTienChatService.tienChat
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((value) => {
                if (value) {
                    this.tienChat = value.data;
                }
                this.changeDetectorRef.markForCheck();
            });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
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
                name: 'licenseIssuedDate',
                type: 'date',
            },
            {
                name: 'licenseIssuedDate_End',
                type: 'dateEnd',
            },
        ]);
        this.searchObj = { ...this.searchObj, ..._obj };
        this._danhSachTienChatService
            .getTienChatById(this.searchObj, this.tienChat.id)
            .subscribe();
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
    blurDate(event, formGroup, formCtrlName, arrStringFormat) {
        this._blurFormatDateService.blurFormatDate(
            event,
            this[formGroup],
            formCtrlName,
            this[arrStringFormat]
        );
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
    filterValue(arrSrc, arrResult, value, keySearch) {
        const _value = value.trim().toLocaleLowerCase();
        this[arrResult] = this[arrSrc].filter((ele) => {
            return ele[keySearch].toLocaleLowerCase().includes(_value);
        });
        this.changeDetectorRef.markForCheck();
    }
    onEnterSearch(event: KeyboardEvent): void {
        event.preventDefault();
        this.btnSearch();
    }
    backPage() {
        this._router.navigate(['home'], {
            queryParams: {
                isShowCompany: this.isShowCompany,
            },
        });
        this._danhSachTienChatService.tienChat.next(null);
    }
}
