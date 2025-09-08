import { Pipe, PipeTransform } from "@angular/core";

@Pipe({name: 'moneyVnd'})
export class MoneyVnd implements PipeTransform{
    transform(value: any, ...args: any[]) {
        if(value == null || value === '') return '';

        const numberValue = Number(value);
        if(isNaN(numberValue)) return value;

        return numberValue.toLocaleString('vi-VN', {
            style: 'currency',
            currency: 'VND',
            minimumFractionDigits: 0,
            maximumFractionDigits: 2
        })
    }
}