import { CommonModule } from "@angular/common";
import { ChangeDetectionStrategy, Component } from "@angular/core";
import { RouterOutlet } from "@angular/router";

@Component({
    selector: 'app-doanh-nghiep',
    templateUrl: './doanh-nghiep.component.html',
    styleUrls: ['./doanh-nghiep.component.scss'],
    standalone: true,
    imports: [CommonModule, RouterOutlet],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DoanhNghiepComponent{}