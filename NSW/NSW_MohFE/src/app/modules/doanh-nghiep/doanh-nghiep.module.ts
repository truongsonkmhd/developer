import { CommonModule, DatePipe } from "@angular/common";
import { NgModule } from "@angular/core";
import { MAT_DATE_LOCALE } from "@angular/material/core";
import { DoanhNghiepRoutingModule } from "./doanh-nghiep-routing.module";

@NgModule({
    declarations: [],
    imports: [CommonModule, DoanhNghiepRoutingModule],
    providers: [DatePipe, { provide: MAT_DATE_LOCALE, useValue: 'en-Gb' }],
})
export class DoanhNghiepModule { }