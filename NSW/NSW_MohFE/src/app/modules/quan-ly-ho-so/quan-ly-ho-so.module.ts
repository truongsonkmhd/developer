import { NgModule } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';

import { QuanLyHoSoRoutingModule } from './quan-ly-ho-so-routing.module';
import { MAT_DATE_LOCALE } from '@angular/material/core';

@NgModule({
    declarations: [],
    imports: [CommonModule, QuanLyHoSoRoutingModule],
    providers: [DatePipe, { provide: MAT_DATE_LOCALE, useValue: 'en-Gb' }],
})
export class QuanLyHoSoModule {}
