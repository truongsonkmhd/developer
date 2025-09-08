import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { QuanLyQuyTrinhRoutingModule } from './quan-ly-quy-trinh-routing.module';
import { QuanLyQuyTrinhComponent } from './quan-ly-quy-trinh.component';


@NgModule({
  declarations: [
    QuanLyQuyTrinhComponent
  ],
  imports: [
    CommonModule,
    QuanLyQuyTrinhRoutingModule
  ]
})
export class QuanLyQuyTrinhModule { }
