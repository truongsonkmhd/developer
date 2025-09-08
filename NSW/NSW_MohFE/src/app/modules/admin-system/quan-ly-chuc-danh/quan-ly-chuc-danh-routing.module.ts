import { inject, NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { QuanLyChucDanhComponent } from './quan-ly-chuc-danh.component';
import { QuanLyChucDanhService } from './quan-ly-chuc-danh.service';
import {
    CanDeactiveChucDanh,
    ChucDanhResolver,
} from './quan-ly-chuc-danh.resolver';
import { DetailChucDanhComponent } from './detail-chuc-danh/detail-chuc-danh.component';

const routes: Routes = [
    {
        path: '',
        component: QuanLyChucDanhComponent,
        resolve: {
            users: () =>
                inject(QuanLyChucDanhService)
                    .getRanks(
                        { isDeleted: false },
                        { pageIndex: 0, pageSize: 10, length: 10 }
                    )
                    .subscribe(),
        },
        children: [
            {
                path: 'create',
                component: DetailChucDanhComponent,
                canDeactivate: [CanDeactiveChucDanh],
            },
            {
                path: ':id',
                component: DetailChucDanhComponent,
                resolve: {
                    user: ChucDanhResolver,
                },
                canDeactivate: [CanDeactiveChucDanh],
            },
        ],
    },
];

@NgModule({
    imports: [RouterModule.forChild(routes)],
    exports: [RouterModule],
})
export class QuanLyChucDanhRoutingModule {}
