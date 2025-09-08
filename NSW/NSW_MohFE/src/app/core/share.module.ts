import { NgModule } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { TranslocoModule } from '@ngneat/transloco';
import { PipeModule } from './pipe/pipe.module';
import { NoNumberDirective } from '@fuse/directives/input-value/no-number.directive';

@NgModule({
    declarations: [NoNumberDirective],
    imports: [
        ReactiveFormsModule,
        MatFormFieldModule,
        MatInputModule,
        MatIconModule,
        MatButtonModule,
        TranslocoModule,
        PipeModule
    ],
    exports: [
        ReactiveFormsModule,
        MatFormFieldModule,
        MatInputModule,
        MatIconModule,
        MatButtonModule,
        TranslocoModule,
        PipeModule,
        NoNumberDirective,
    ],
})
export class ShareModule {}
