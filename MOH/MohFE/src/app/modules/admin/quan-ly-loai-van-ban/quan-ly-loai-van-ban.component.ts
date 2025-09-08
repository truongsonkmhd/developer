import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
    selector: 'app-quan-ly-loai-van-ban',
    templateUrl: './quan-ly-loai-van-ban.component.html',
    standalone: true,
    imports: [CommonModule, RouterOutlet],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class QuanLyLoaiVanBanComponent {}
