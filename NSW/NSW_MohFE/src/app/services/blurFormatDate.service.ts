import { Injectable } from '@angular/core';
import { HotToastService } from '@ngneat/hot-toast';
import moment from 'moment';
@Injectable({
    providedIn: 'root',
})
export class BlurFormatDateService {
    constructor(private _toast: HotToastService) {}
    blurFormatDate(event, formGroup, formCtrlName, arrStringDate) {
        if (event && !event.target.value) return;
        let valueDate = '';
        let strDate = '';
        let change = true;
        if (!event) {
            //Trường hợp dùng date-toggle
            event = { target: { value: '' } };
            event.target.value = moment(
                formGroup.controls[formCtrlName].value
            ).format('DD/MM/yyyy');
            change = false;
        }
        if (
            moment(event.target.value, 'DD/MM/yyyy').format() == 'Invalid date'
        ) {
            // formGroup.controls[formCtrlName]?.setValue(null);
            formGroup.controls[formCtrlName]?.reset();
        }

        if (
            //Kiểm tra nếu đã tồn tại
            arrStringDate?.some((ele) => {
                return (
                    `${ele.controlName}` === `${formCtrlName}` &&
                    `${ele.oldValue}` === `${event.target.value}`
                );
            })
        ) {
            valueDate = moment(event.target.value, 'DD/MM/yyyy').format();
            formGroup.controls[formCtrlName]?.setValue(valueDate);
            return;
        }

        let subStr = event.target.value.slice(0, 2);
        if (subStr.includes('/')) {
            //Kiểm tra date bị format về D/MM/yyyy
            subStr = subStr.slice(0, 1);
        }
        if (subStr < 13 && change) {
            valueDate = moment(event.target.value, 'MM/DD/yyyy').format();
            strDate = moment(event.target.value, 'MM/DD/yyyy').format(
                'DD/MM/yyyy'
            );
        } else {
            valueDate = moment(event.target.value, 'DD/MM/yyyy').format();
            strDate = moment(event.target.value, 'DD/MM/yyyy').format(
                'DD/MM/yyyy'
            );
        }
        if (strDate != 'Invalid date') {
            arrStringDate.push({
                oldValue: strDate,
                controlName: formCtrlName,
            });
        }

        formGroup.controls[formCtrlName]?.setValue(valueDate);
    }
    pushDefaultValue(
        formCtrlName: any[],
        defaultValue: any[],
        arrStringDate: any[]
    ) {
        if (formCtrlName.length == defaultValue.length) {
            formCtrlName.forEach((ele, idx) => {
                arrStringDate.push({
                    controlName: ele,
                    oldValue: moment(defaultValue[idx]).format('DD/MM/yyyy'),
                });
            });
        } else {
            this._toast.error('Dữ liệu không khớp với nhau');
        }
    }
    formatDateStart(value) {
        if (value) {
            return new Date(value).toISOString();
        } else {
            return null;
        }
    }
    formatDateEnd(value) {
        if (value) {
            return new Date(
                new Date(value).setHours(23, 59, 59, 999)
            ).toISOString();
        } else {
            return null;
        }
    }
}
