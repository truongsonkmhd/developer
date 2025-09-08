import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, Type } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterModule } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { GiayPhepAttpComponent } from '../giay-phep-attp/giay-phep-attp.component';
import { CongBoSanPhamTrongNuocComponent } from '../cong-bo-san-pham-trong-nuoc/cong-bo-san-pham-trong-nuoc.component';
import { CongBoSanPhamNuocNgoaiComponent } from '../cong-bo-san-pham-nuoc-ngoai/cong-bo-san-pham-nuoc-ngoai.component';

@Component({
	selector: 'app-xu-ly-ho-so',
	templateUrl: './xu-ly-ho-so.component.html',
	styleUrls: ['./xu-ly-ho-so.component.scss'],
	imports: [
		CommonModule,
		MatButtonModule,
		MatIconModule,
		MatTooltipModule,
		ShareModule,
		RouterModule,
	],
	standalone: true,
	changeDetection: ChangeDetectionStrategy.OnPush,
})
export class XuLyHoSoComponent extends BaseComponent {
	componentMap: { [route: string]: Type<any> } = {
		'san-pham-trong-nuoc': CongBoSanPhamTrongNuocComponent,
		'san-pham-nuoc-ngoai': CongBoSanPhamNuocNgoaiComponent,
		'giay-phep-attp': GiayPhepAttpComponent,
	};

	selectedRoute: string = '';
	thuTuc!: { code: string; route: string; label: string };

	constructor(
	) {
		super();
	}
	ngOnInit(): void {
		this.selectedRoute = localStorage.getItem('component');

		if (this.selectedRoute) {
			this.thuTuc = {
				code: this.selectedRoute,
				route: this.thuTucRouteMap[this.selectedRoute],
				label: this.getLabelFromCode(this.selectedRoute),
			};
		}

		if (!localStorage.getItem('documentId')) {
			this.thuTuc = undefined;
			return;
		}
	}

	navigateToComponent(route: string): void {
		// this._router.navigate([`/doanh-nghiep/xu-ly/${route}`]);
	}

	getLabelFromCode(route: string): string {
		const map: { [key: string]: string } = {
			'san-pham-trong-nuoc': 'Công bố sản phẩm',
			'giay-phep-attp': 'Giấy phép ATTP',
		};
		return map[route] || `Thủ tục ${route}`;
	}

	get selectedComponent(): Type<any> | null {
		return this.componentMap[this.selectedRoute] || null;
	}
}
