import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
    selector: 'app-quan-ly-ho-so',
    standalone: true,
    imports: [CommonModule, RouterOutlet],
    templateUrl: './quan-ly-ho-so.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class QuanLyHoSoComponent {}
