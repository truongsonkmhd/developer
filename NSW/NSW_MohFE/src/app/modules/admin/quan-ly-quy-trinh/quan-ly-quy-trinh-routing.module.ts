import { NgModule, inject } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    RouterModule,
    RouterStateSnapshot,
    Routes,
} from '@angular/router';
import { QuanLyQuyTrinhComponent } from './quan-ly-quy-trinh.component';
import { DanhSachQuyTrinhComponent } from './danh-sach-quy-trinh/danh-sach-quy-trinh.component';
import { ChinhSuaQuyTrinhComponent } from './chinh-sua-quy-trinh/chinh-sua-quy-trinh.component';
import { QuanLyQuyTrinhService } from './quan-ly-quy-trinh.service';
const quyTrinhResolver = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    let idQuyTrinh = route.paramMap.get('id');
    const _quanLyQuyTrinhService = inject(QuanLyQuyTrinhService);
    if (idQuyTrinh != 'create') {
        _quanLyQuyTrinhService.getQuyTrinhById(idQuyTrinh).subscribe();
    }
};
const routes: Routes = [
    {
        path: '',
        component: QuanLyQuyTrinhComponent,
        children: [
            {
                path: '',
                component: DanhSachQuyTrinhComponent,
                resolve: {
                    quyTrinhs: () =>
                        inject(QuanLyQuyTrinhService)
                            .searchAllQuyTrinh(
                                { isDeleted: false },
                                { pageIndex: 0, pageSize: 10, length: 10 }
                            )
                            .subscribe(),
                },
            },
            {
                path: 'create',
                component: ChinhSuaQuyTrinhComponent,
            },
            {
                path: ':id',
                component: ChinhSuaQuyTrinhComponent,
                resolve: {
                    quyTrinh: quyTrinhResolver,
                },
            },
        ],
    },
];

@NgModule({
    imports: [RouterModule.forChild(routes)],
    exports: [RouterModule],
})
export class QuanLyQuyTrinhRoutingModule {}
