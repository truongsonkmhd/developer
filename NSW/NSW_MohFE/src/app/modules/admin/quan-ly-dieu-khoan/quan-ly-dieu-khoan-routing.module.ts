import { inject, NgModule } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    RouterModule,
    RouterStateSnapshot,
    Routes,
} from '@angular/router';
import { QuanLyDieuKhoanComponent } from './quan-ly-dieu-khoan.component';
import { QuanLyDieuKhoanService } from './quan-ly-dieu-khoan.service';
import { DetailDieuKhoanComponent } from './detail-dieu-khoan/detail-dieu-khoan.component';
import { CanDeactiveTerm, TermResolver } from './quan-ly-dieu-khoan.resolver';

const termResolver = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const _quanLyDieuKhoanService = inject(QuanLyDieuKhoanService);
    _quanLyDieuKhoanService
        .searchAllTerms(
            {
                isDeleted: false,
            },
            { pageIndex: 0, pageSize: 10, length: 10 }
        )
        .subscribe({
            error: () => {
                _quanLyDieuKhoanService.terms.next([]);
            },
        });
};
const routes: Routes = [
    {
        path: '',
        component: QuanLyDieuKhoanComponent,
        resolve: {
            terms: termResolver,
        },
        children: [
            {
                path: 'create',
                component: DetailDieuKhoanComponent,
                canDeactivate: [CanDeactiveTerm],
            },
            {
                path: ':id',
                component: DetailDieuKhoanComponent,
                resolve: {
                    term: TermResolver,
                },
                canDeactivate: [CanDeactiveTerm],
            },
        ],
    },
];

@NgModule({
    imports: [RouterModule.forChild(routes)],
    exports: [RouterModule],
})
export class QuanLyDieuKhoanRoutingModule {}
