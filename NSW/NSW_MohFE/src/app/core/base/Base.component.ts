import { FUSE_CONFIG } from '@fuse/services/config/config.constants';
import { CommonModule } from '@angular/common';
import {
	ChangeDetectionStrategy,
	ChangeDetectorRef,
	Component,
	InjectionToken,
	OnDestroy,
	OnInit,
	ViewChild,
	inject,
} from '@angular/core';
import { MatDrawer } from '@angular/material/sidenav';
import { Router, ActivatedRoute } from '@angular/router';
import { FuseMediaWatcherService } from '@fuse/services/media-watcher';
import { HotToastService } from '@ngneat/hot-toast';
import { TranslocoService } from '@ngneat/transloco';
import { Subject } from 'rxjs';
import { ApiService } from '../api/api.service';

@Component({
	selector: 'app-base',
	standalone: true,
	imports: [CommonModule],
	templateUrl: './Base.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BaseComponent implements OnInit, OnDestroy {
	@ViewChild('drawer') drawer: MatDrawer;
	drawerMode: 'side' | 'over' = 'side';
	changeDetectorRef: ChangeDetectorRef = inject(ChangeDetectorRef);
	// fuseMediaWatcherService: FuseMediaWatcherService = inject(
	//     FuseMediaWatcherService
	// );
	_unsubscribeAll: Subject<any> = new Subject();
	_api: ApiService = inject(ApiService);
	_router: Router = inject(Router);
	_route: ActivatedRoute = inject(ActivatedRoute);
	_translocoService: TranslocoService = inject(TranslocoService);
	_toast: HotToastService = inject(HotToastService);
	thuTucRouteMap: { [key: string]: string } = {
		'1.001422': 'san-pham-trong-nuoc',
		'2.000948': '',
		'1.006424': 'dang-ky-quang-cao',
		'1.008435': 'giay-phep-attp',
		'1.013423': '',
		'2.001017': '',
		'1.001872': '',
		'2.001024': '',
		'1.001411': 'san-pham-nuoc-ngoai',
		'2.000014': '',
		'1.002158': '',
		'2.000008': '',
		'1.002122': '',
		'1.005438': '',
	};
	constructor() { }
	ngOnDestroy(): void {
		this._unsubscribeAll.next(null);
		this._unsubscribeAll.complete();
	}
	ngOnInit() { }
}
