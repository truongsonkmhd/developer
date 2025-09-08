import { CommonModule } from '@angular/common';
import { Component, ViewChild } from '@angular/core';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatTableModule } from '@angular/material/table';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { DanhSachTienChatService } from './danh-sach-tien-chat.service';
import { takeUntil } from 'rxjs';
import { FormBuilder, FormControl, UntypedFormGroup } from '@angular/forms';
import { MatNativeDateModule, MatOption } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { BlurFormatDateService } from 'app/services/blurFormatDate.service';
import {
    MatAutocomplete,
    MatAutocompleteModule,
} from '@angular/material/autocomplete';
import { HttpClient } from '@angular/common/http';
import { isNumber } from 'lodash';
import { MatSelectModule } from '@angular/material/select';

@Component({
    selector: 'app-danh-sach-tien-chat',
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
    templateUrl: './danh-sach-tien-chat.component.html',
    styleUrls: ['./danh-sach-tien-chat.component.scss'],
})
export class DanhSachTienChatComponent extends BaseComponent {
    @ViewChild('originCountryAuto') originCountryAuto: MatAutocomplete;
    @ViewChild('provinceAuto') provinceAuto: MatAutocomplete;
    @ViewChild('districtAuto') districtAuto: MatAutocomplete;
    @ViewChild('wardAuto') wardAuto: MatAutocomplete;
    arrStringFormat: any[] = [];
    displayComlumn: string[] = [
        'stt',
        'casCode',
        'tenKhoaHoc',
        'tenTiengAnh',
        'tenTiengViet',
        'formulaChemical',
        'importInfo',
        'exportInfo',
        'thaotac',
    ];
    searchObj: any = {};
    searchForm: UntypedFormGroup;
    lengthTC: number = 0;
    tienChats: any[] = [];
    allTienChats: any[] = [];
    selectedOriginCountry: any;
    originCountryCtrl = new FormControl('');
    filterOriginCountry: any = [];
    originCountry: any = [];
    originCountryName: string = '';
    selectedProvince: any;
    selectedDistrict: any;
    selectedWard: any;
    pageIndex: number = 0;
    provinces: any = [];
    provinceCtrl = new FormControl('');
    wards: any = [];
    wardCtrl = new FormControl('');
    districts: any = [];
    districtCtrl = new FormControl('');
    filterProvinces: any = [];
    filterDistricts: any = [];
    filterWards: any = [];
    originCountryCode: string = '';
    provinceCode: string = '';
    districtCode: string = '';
    wardCode: string = '';

    searchCtrl = new FormControl();
    selectedTienChats: string[] = [];
    startOfYear: Date = new Date();
    filteredTienChats: string[] = [];

    constructor(
        private _danhSachTienChatService: DanhSachTienChatService,
        private _formBuilder: FormBuilder,
        private _httpClient: HttpClient,
        private _blurFormatDateService: BlurFormatDateService
    ) {
        super();
        this.startOfYear.setMonth(0);
        this.startOfYear.setDate(1);
        this.startOfYear.setHours(0, 0, 0);
    }
    ngOnInit(): void {
        this.searchForm = this._formBuilder.group({
            drugPrecursorIds: [null],
            iupacName: [''],
            englishName: [''],
            vietNameseName: [''],
            licenseIssuedDate: [this.startOfYear],
            licenseIssuedDate_End: [null],
            concentrationFrom: [null],
            concentrationTo: [null],
            originCountryName: [null],
            contractCompanyName: [''],
        });
        this.getAllTienChat();
        this.getOriginCountry();
        this.getProvinces();
        this._danhSachTienChatService.tienChats
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response) => {
                this.tienChats = response.data;
                this.lengthTC = response.totalRecord;
                this.changeDetectorRef.markForCheck();
            });
        this.searchCtrl.valueChanges.subscribe((value) => {
            this.filterTienChats(value);
        });
    }
    btnSearch(event) {
        event.preventDefault();

        this.searchObj = this._api.getValue(this.searchForm, [
            {
                name: 'drugPrecursorIds',
            },
            {
                name: 'iupacName',
                type: 'string',
            },
            {
                name: 'englishName',
                type: 'string',
            },
            {
                name: 'vietNameseName',
                type: 'string',
            },
            {
                name: 'concentrationTo',
                type: 'number',
            },
            {
                name: 'concentrationFrom',
                type: 'number',
            },
            {
                name: 'licenseIssuedDate',
                type: 'date',
            },
            {
                name: 'licenseIssuedDate_End',
                type: 'dateEnd',
            },
            {
                name: 'contractCompanyName',
                type: 'string',
            },
        ]);
        // const selectedCasCodes = this.searchObj.drugPrecursorIds;

        const selectedIds = this.allTienChats
            .filter((tienChat) =>
                this.searchObj.drugPrecursorIds?.includes(tienChat.casCode)
            )
            .map((tienChat) => tienChat.id);

        this.searchObj.drugPrecursorIds = selectedIds;
        this.searchObj.originCountryName = this.originCountryName;
        this.searchObj.originCountryCode = this.originCountryCode;
        this.searchObj.provinceCode = this.selectedProvince?.code;
        this.searchObj.districtCode = this.selectedDistrict?.code;
        this.searchObj.wardCode = this.selectedWard?.code;

        if (
            isNumber(this.searchObj.concentrationTo) &&
            this.searchObj.concentrationTo !== ''
        ) {
            this.searchObj.concentrationTo = parseFloat(
                this.searchObj.concentrationTo
            );
        } else {
            delete this.searchObj.concentrationTo;
        }

        if (
            isNumber(this.searchObj.concentrationFrom) &&
            this.searchObj.concentrationFrom !== ''
        ) {
            this.searchObj.concentrationFrom = parseFloat(
                this.searchObj.concentrationFrom
            );
        } else {
            delete this.searchObj.concentrationFrom;
        }

        for (const key in this.searchObj) {
            if (typeof this.searchObj[key] === 'string') {
                this.searchObj[key] = this.searchObj[key].trim();
            }
        }
        this.getDataPaging({ pageIndex: 0, pageSize: 10, length: 10 });
    }
    blurDate(event, formGroup, formCtrlName, arrStringFormat) {
        this._blurFormatDateService.blurFormatDate(
            event,
            this[formGroup],
            formCtrlName,
            this[arrStringFormat]
        );
    }
    clickToExportExcel() {
        this._danhSachTienChatService
            .exportExcel(this.searchObj)
            .subscribe((response) => {
                this.downloadFileFromBase64(
                    response.data,
                    'Báo cáo xuất nhập khẩu tiền chất công nghiệp.xlsx',
                    'application/vnd.ms-excel'
                );
            });
    }
    downloadFileFromBase64(
        base64Data: string,
        fileName: string,
        fileType: string
    ): void {
        const byteCharacters = atob(base64Data);
        const byteNumbers = new Array(byteCharacters.length);
        for (let i = 0; i < byteCharacters.length; i++) {
            byteNumbers[i] = byteCharacters.charCodeAt(i);
        }
        const byteArray = new Uint8Array(byteNumbers);
        const blob = new Blob([byteArray], { type: fileType });

        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = fileName;
        link.click();

        window.URL.revokeObjectURL(url);
    }
    clickToDetailTienChat(tienChat: any) {
        this._danhSachTienChatService.tienChat.next(null);
        this._router.navigate(['home/tienchat/', tienChat?.id], {
            queryParams: {
                isShowCompany: false,
            },
        });
    }
    getDataPaging(event: PageEvent) {
        this._danhSachTienChatService
            .searchTienChat(this.searchObj, event)
            .subscribe();
    }

    bluroriginCountry() {
        this.originCountryCtrl.setValue(this.selectedOriginCountry?.name);
        this.filterOriginCountry = this.originCountry;
    }
    onEnterSearch(event: KeyboardEvent): void {
        event.preventDefault();
        this.btnSearch(event);
        this.clearOriginCountry();
    }
    filterValue(arrSrc, arrResult, value, keySearch) {
        const _value = value.trim().toLocaleLowerCase();

        if (!this[arrSrc] || !Array.isArray(this[arrSrc])) {
            return;
        }

        this[arrResult] = this[arrSrc].filter((ele) => {
            return ele[keySearch].toLocaleLowerCase().includes(_value);
        });

        this.changeDetectorRef.markForCheck();
    }

    clearOriginCountry() {
        this.originCountryName = '';
        this.originCountryCtrl.reset();
        this.selectedOriginCountry = null;
        this.searchObj.originCountry = null;

        if (this.originCountryAuto && this.originCountryAuto.options) {
            this.originCountryAuto.options
                .find((data: MatOption) => data.selected)
                ?.deselect();
        } else {
            console.warn('originCountryAuto or options is undefined');
        }

        this.filterOriginCountry = this.originCountry;
        this.changeDetectorRef.markForCheck();
    }

    allowOnlyNumbers(event: KeyboardEvent) {
        const charCode = event.key.charCodeAt(0);

        if (
            (charCode < 48 || charCode > 57) &&
            event.key !== 'Backspace' &&
            event.key !== 'Delete' &&
            event.key !== 'ArrowLeft' &&
            event.key !== 'ArrowRight'
        ) {
            event.preventDefault();
        }
    }

    clickSelectOriginCountry(originCountry) {
        this.selectedOriginCountry = originCountry;
        this.originCountryCode = originCountry.code;
        this.originCountryName = this.selectedOriginCountry.name;
    }

    clickSelectProvince(province) {
        this.selectedProvince = province;
        this.provinceCode = province.code;

        this.clearDistrict();
        this.clearWard();
        this.getDistrictByProvince();
    }
    clickSelectDistrict(district) {
        this.selectedDistrict = district;
        this.districtCode = district.code;

        this.clearWard();
        this.getWardByDistrict();
    }
    clickSelectWard(ward) {
        this.selectedWard = ward;
        this.wardCode = ward.code;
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

        this.districtCode = '';
        this.districtCode = '';
        this.wardCode = '';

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
        this.districtCode = '';
        this.wardCode = '';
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
        this.wardCode = '';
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
    getOriginCountry() {
        this._httpClient
            .get(this._api.getAllCountries())
            .pipe(takeUntil(this._unsubscribeAll))
            .subscribe((response: any) => {
                if (response.status) {
                    this.originCountry = response.data;
                    this.filterOriginCountry = this.originCountry;
                    this.changeDetectorRef.markForCheck();
                }
            });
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
    filterTienChats(value: string) {
        this.searchObj = this._api.getValue(this.searchForm, [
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
                name: 'concentrationTo',
            },
            {
                name: 'concentrationFrom',
            },
            {
                name: 'licenseIssuedDate',
                type: 'date',
            },
            {
                name: 'licenseIssuedDate_End',
                type: 'dateEnd',
            },
            {
                name: 'contractCompanyName',
            },
        ]);

        const searchValue = value.trim().toLowerCase();

        const selectedValues = this.searchObj.drugPrecursorIds || [];

        this.filteredTienChats = this.allTienChats.filter((tienChat) => {
            const casCode = tienChat.casCode
                ? tienChat.casCode.toLowerCase()
                : '';
            return casCode.includes(searchValue);
        });

        selectedValues.forEach((selectedCasCode) => {
            if (
                !this.filteredTienChats.some(
                    (tienChat: any) => tienChat.casCode === selectedCasCode
                )
            ) {
                const selectedTienChat = this.allTienChats.find(
                    (tienChat) => tienChat.casCode === selectedCasCode
                );
                if (selectedTienChat) {
                    this.filteredTienChats.push(selectedTienChat);
                }
            }
        });
    }
}
