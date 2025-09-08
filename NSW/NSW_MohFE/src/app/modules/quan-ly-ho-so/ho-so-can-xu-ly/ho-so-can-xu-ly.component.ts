import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { BaseComponent } from 'app/core/base/Base.component';
import { RouterOutlet } from '@angular/router';

@Component({
    selector: 'app-ho-so-can-xu-ly',
    standalone: true,
    imports: [CommonModule, RouterOutlet],
    templateUrl: './ho-so-can-xu-ly.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HoSoCanXuLyComponent extends BaseComponent {}
