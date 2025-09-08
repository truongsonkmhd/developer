import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
	selector: 'app-quan-ly-kho-luu-tru',
	standalone: true,
	imports: [RouterOutlet],
	templateUrl: './quan-ly-kho-luu-tru.component.html',
	styleUrls: ['./quan-ly-kho-luu-tru.component.scss'],
	changeDetection: ChangeDetectionStrategy.OnPush,
})
export class QuanLyKhoLuuTruComponent { }