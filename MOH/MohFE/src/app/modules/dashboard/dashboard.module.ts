import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { DashboardRoutingModule } from './dashboard-routing.module';
import { MatIconModule } from '@angular/material/icon';
import { ReactiveFormsModule } from '@angular/forms';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MAT_DATE_LOCALE } from '@angular/material/core';

@NgModule({
    declarations: [],
    imports: [
        CommonModule,
        DashboardRoutingModule,
        MatIconModule,
        MatTooltipModule,
        ReactiveFormsModule,
    ],

    providers: [{ provide: MAT_DATE_LOCALE, useValue: 'en-Gb' }],
})
export class DashboardModule {}
