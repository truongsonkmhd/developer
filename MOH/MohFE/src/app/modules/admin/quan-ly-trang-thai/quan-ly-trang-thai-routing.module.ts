import { inject, NgModule } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    RouterModule,
    RouterStateSnapshot,
    Routes,
} from '@angular/router';
import { QuanLyTrangThaiComponent } from './quan-ly-trang-thai.component';
import { QuanLyTrangThaiService } from './quan-ly-trang-thai.service';
import { DetailTrangThaiComponent } from './detail-trang-thai/detail-trang-thai.component';
import {
    CanDeactiveTrangThai,
    TrangThaiResolver,
} from './quan-ly-trang-thai.resolver';
const stepStatusResolver = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const _quanLyTrangThaiService = inject(QuanLyTrangThaiService);
    _quanLyTrangThaiService
        .searchStepStatus(
            { name: '', code: '', isDeleted: false },
            { pageIndex: 0, pageSize: 10, length: 10 }
        )
        .subscribe();
};
const routes: Routes = [
    {
        path: '',
        component: QuanLyTrangThaiComponent,
        resolve: {
            stepStatus: stepStatusResolver,
        },
        children: [
            {
                path: 'create',
                component: DetailTrangThaiComponent,
                canDeactivate: [CanDeactiveTrangThai],
            },
            {
                path: ':id',
                component: DetailTrangThaiComponent,
                resolve: {
                    user: TrangThaiResolver,
                },
                canDeactivate: [CanDeactiveTrangThai],
            },
        ],
    },
];

@NgModule({
    imports: [RouterModule.forChild(routes)],
    exports: [RouterModule],
})
export class QuanLyTrangThaiRoutingModule {}
