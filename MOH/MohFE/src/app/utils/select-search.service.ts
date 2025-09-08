import { Injectable } from '@angular/core';
import { AccentVietnameseService } from './accent-vietnamese.service';
import { IMauHocPhanModel } from 'app/modules/Models/MauHocPhan.Model';

@Injectable({
    providedIn: 'root',
})
export class SelectSearchService {
    constructor(private _accentVietnameseService: AccentVietnameseService) {}

    filterSelect(
        query: string,
        defaultArray: any,
        fieldNameCompare: string
    ): any {
        return defaultArray.filter((val) => {
            return this._accentVietnameseService
                .toLowerCaseNonAccentVietnamese(val[fieldNameCompare])
                .includes(
                    this._accentVietnameseService.toLowerCaseNonAccentVietnamese(
                        query
                    )
                );
        });
    }

    filterSelectVietnamese(
        query: string,
        defaultArray: any,
        fieldNameCompare: string
    ): any {
        return defaultArray.filter((val) => {
            return val[fieldNameCompare].toLowerCase().includes(
                query.toLocaleLowerCase().trim()
            );
        });
    }
}
