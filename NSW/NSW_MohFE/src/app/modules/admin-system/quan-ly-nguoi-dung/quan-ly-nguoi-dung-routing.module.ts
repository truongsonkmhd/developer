import { NgModule, inject } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CanDeactiveNguoiDung } from './quan-ly-nguoi-dung.guards';
import { QuanLyNguoiDungService } from './quan-ly-nguoi-dung.service';
import { DanhSachNguoiDungComponent } from './danh-sach-nguoi-dung/danh-sach-nguoi-dung.component';
import { QuanLyNguoiDungComponent } from './quan-ly-nguoi-dung.component';
import { DetailNguoiDungComponent } from './detail-nguoi-dung/detail-nguoi-dung.component';
import { NguoiDungResolver } from './quan-ly-nguoi-dung.resolver';

const routes: Routes = [
    {
        path: '',
        component: QuanLyNguoiDungComponent,
        children: [
            {
                path: '',
                component: DanhSachNguoiDungComponent,
                resolve: {
                    users: () =>
                        inject(QuanLyNguoiDungService)
                            .getUsers(
                                { isDeleted: false },
                                { pageIndex: 0, pageSize: 10, length: 10 }
                            )
                            .subscribe(),
                },
                children: [
                    {
                        path: 'create',
                        component: DetailNguoiDungComponent,
                        canDeactivate: [CanDeactiveNguoiDung],
                    },
                    {
                        path: ':id',
                        component: DetailNguoiDungComponent,
                        resolve: {
                            user: NguoiDungResolver,
                        },
                        canDeactivate: [CanDeactiveNguoiDung],
                    },
                ],
            },
        ],
    },
];

@NgModule({
    imports: [RouterModule.forChild(routes)],
    exports: [RouterModule],
})
export class QuanLyNguoiDungRoutingModule {}
