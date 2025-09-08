import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import {
    FormBuilder,
    FormGroup,
    FormControl,
    UntypedFormGroup,
} from '@angular/forms';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { DashboardService } from './dashboard.service';
import { BlurFormatDateService } from 'app/services/blurFormatDate.service';
import { DanhSachDoanhNghiepComponent } from './danh-sach-doanh-nghiep/danh-sach-doanh-nghiep.component';
import { DanhSachDoanhNghiepService } from './danh-sach-doanh-nghiep/danh-sach-doanh-nghiep.service';
import { DanhSachTienChatComponent } from './danh-sach-tien-chat/danh-sach-tien-chat.component';
import { DanhSachTienChatService } from './danh-sach-tien-chat/danh-sach-tien-chat.service';
import { DateTime } from 'luxon';

@Component({
    selector: 'app-dashboard',
    templateUrl: './dashboard.component.html',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatDatepickerModule,
        MatNativeDateModule,
        DanhSachDoanhNghiepComponent,
        DanhSachTienChatComponent,
    ],
})
export class DashboardComponent extends BaseComponent {
    arrStringFormat: string[] = [];
    checkDate: boolean = false;
    countAll: number = 0;
    countCanXuLy: number = 0;
    countDaCapPhep: number = 0;
    countXuLyDieuChinh: number = 0;
    countXuLyThuHoi: number = 0;
    countTheoDoi: number = 0;
    isShowCompany: boolean = true;
    file: any;
    searchForm: UntypedFormGroup;
    searchObj: any = { receiveTime: null, receiveTime_End: null };
    startDateCtrl = new FormControl();
    endDateCtrl = new FormControl();
    numberWeek: number = 0;
    startOfYear: Date = new Date();
    constructor(
        private fb: FormBuilder,
        private _blurFormatDateService: BlurFormatDateService,
        private _dashboardService: DashboardService,
        private _danhSachDoanhNghiepService: DanhSachDoanhNghiepService,
        private _danhSachTienChatService: DanhSachTienChatService
    ) {
        super();
        // this._notificationsService.getCountThongBao();
        this.isShowCompany =
            this._route.snapshot.queryParamMap.get('isShowCompany') == 'true'
                ? true
                : false;
        this.startOfYear.setMonth(0);
        this.startOfYear.setDate(1);
        this.startOfYear.setHours(0, 0, 0);
        if (!this.isShowCompany) {
            this.btnClickToTienChat();
        }
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.searchForm = this.fb.group({
            receiveTime: new FormControl(),
            receiveTime_End: new FormControl(),
        });
        this.btnCount();
        if (this.isShowCompany) {
            this._danhSachDoanhNghiepService
                .searchCompanyInfo(
                    {},
                    { pageIndex: 0, pageSize: 10, length: 10 }
                )
                .subscribe();
        }
    }

    btnGoToCanXuLy() {
        this._router.navigate([`ho-so/can-xu-ly`]);
    }
    btnGoToDaCapPhep() {
        this._router.navigate([`ho-so/da-cap-giay-phep`]);
    }
    btnGoToXuLyDieuChinh() {
        this._router.navigate([`ho-so/dang-dieu-chinh`]);
    }
    btnGoToXuLyThuHoi() {
        this._router.navigate([`ho-so/dang-thu-hoi`]);
    }
    btnGoToTraCuu() {
        this._router.navigate([`ho-so/tra-cuu`]);
    }
    btnCount() {
        if (this.checkDate) {
            return this._toast.error(
                this._translocoService.translate('validDate')
            );
        }
        let _searchObj = this._api.getValue(this.searchForm, [
            { name: 'receiveTime', type: 'date' },
            { name: 'receiveTime_End', type: 'dateEnd' },
        ]);
        this._dashboardService
            .getCountCanXuLy(_searchObj)
            .subscribe((response: any) => {
                if (response?.status) {
                    this.countCanXuLy = response.data.quantity;
                    this.changeDetectorRef.markForCheck();
                }
            });

        this._dashboardService
            .getCountDaCapPhep(_searchObj)
            .subscribe((response: any) => {
                if (response?.status) {
                    this.countDaCapPhep = response.data.quantity;
                    this.changeDetectorRef.markForCheck();
                }
            });
        this._dashboardService
            .getCountXuLyDieuChinh(_searchObj)
            .subscribe((response: any) => {
                if (response?.status) {
                    this.countXuLyDieuChinh = response.data.quantity;
                    this.changeDetectorRef.markForCheck();
                }
            });
        this._dashboardService
            .getCountXuLyThuHoi(_searchObj)
            .subscribe((response: any) => {
                if (response?.status) {
                    this.countXuLyThuHoi = response.data.quantity;
                    this.changeDetectorRef.markForCheck();
                }
            });
        this._dashboardService
            .getCountAll(_searchObj)
            .subscribe((response: any) => {
                if (response?.status) {
                    this.countAll = response.data.quantity;
                    this.changeDetectorRef.markForCheck();
                }
            });
    }
    btnProcessWeek() {
        var tuan1 = this.getWeekNumberInYear(this.startDateCtrl.value);
        var tuan2 = this.getWeekNumberInYear(this.endDateCtrl.value);
        this.numberWeek = tuan2 - tuan1 + 1;
    }
    btnClickToCompany() {
        this.isShowCompany = true;
        this._router.navigate(['.'], {
            queryParams: {
                isShowCompany: true,
            },
        });
        this._danhSachDoanhNghiepService
            .searchCompanyInfo(
                { certBussinessRegistryIssuedDate: this.startOfYear },
                { pageIndex: 0, pageSize: 10, length: 10 }
            )
            .subscribe();
    }
    btnClickToTienChat() {
        this.isShowCompany = false;
        this._router.navigate(['.'], {
            queryParams: {
                isShowCompany: false,
            },
        });
        this._danhSachTienChatService
            .searchTienChat(
                { licenseIssuedDate: this.startOfYear },
                { pageIndex: 0, pageSize: 10, length: 10 }
            )
            .subscribe();
    }
    getWeekNumberInYear(date) {
        var d = new Date(date);
        d.setHours(0, 0, 0, 0);
        d.setDate(d.getDate() + 4 - (d.getDay() || 7));
        var yearStart = new Date(d.getFullYear(), 0, 1);
        var weekNumber = Math.ceil(
            ((new Date(d).getTime() - new Date(yearStart).getTime()) /
                86400000 +
                1) /
                7
        );
        return weekNumber;
    }
    blurDate(event, formGroup, formCtrlName, arrStringFormat) {
        this._blurFormatDateService.blurFormatDate(
            event,
            this[formGroup],
            formCtrlName,
            this[arrStringFormat]
        );
    }
    dateComparisonValidator(control: FormGroup) {
        const ngayBatDau = control.get('receiveTime').value;
        const ngayKetThuc = control.get('receiveTime_End').value;
        this.checkDate = false;
        if (ngayBatDau && ngayKetThuc && ngayBatDau > ngayKetThuc) {
            control.get('receiveTime_End').setErrors({
                dateOrderInvalid: true,
                ngayKetThucNhoHonNgayBatDau: true,
            });
            this.checkDate = true;
        } else {
            const errors = control.get('receiveTime_End').errors;
            if (errors) {
                delete errors.dateOrderInvalid;
                delete errors.ngayKetThucNhoHonNgayBatDau;
                if (!Object.keys(errors).length) {
                    control.get('receiveTime_End').setErrors(null);
                    this.checkDate = false;
                }
            }
        }

        return null;
    }
    eventUpload(event) {
        this.file = event.target.files[0];
    }
    btnConvertToBase64() {
        const reader = new FileReader();
        reader.readAsDataURL(this.file);
        reader.onload = () => {
            console.log('sau khi convert: ', reader.result);
        };
    }
}
