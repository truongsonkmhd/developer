import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CapitalizePipe } from './capitalize.pipe';
import { FileSizeMBPipe } from './fileSizeMB.pipe';
import { MoneyVnd } from './money-vnd.pipe';



@NgModule({
    declarations: [
        CapitalizePipe,
        FileSizeMBPipe,
        MoneyVnd
    ],
    imports: [
        CommonModule,
    ],
    exports: [
        CapitalizePipe,
        FileSizeMBPipe,
        MoneyVnd
    ]
})
export class PipeModule { }
