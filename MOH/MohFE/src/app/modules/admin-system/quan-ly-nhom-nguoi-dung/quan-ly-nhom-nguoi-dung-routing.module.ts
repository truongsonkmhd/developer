import { NgModule, inject } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { QuanLyNhomNguoiDungComponent } from './quan-ly-nhom-nguoi-dung.component';
import { DanhSachNhomNguoiDungComponent } from './danh-sach-nhom-nguoi-dung/danh-sach-nhom-nguoi-dung.component';
import { QuanLyHoSoService } from 'app/modules/quan-ly-ho-so/quan-ly-ho-so.service';
import { QuanLyNhomNguoiDungService } from './quan-ly-nhom-nguoi-dung.service';
import { DetailNhomNguoiDungComponent } from './detail-nhom-nguoi-dung/detail-nhom-nguoi-dung.component';
import { CanDeactiveNhomNguoiDung } from './quan-ly-nhom-nguoi-dung.guards';
import { NhomNguoiDungResolver } from './quan-ly-nhom-nguoi-dung.resolver';

const routes: Routes = [
    {
        path: '',
        component: QuanLyNhomNguoiDungComponent,
        children: [
            {
                path: '',
                component: DanhSachNhomNguoiDungComponent,
                resolve: {
                    userGroups: () =>
                        inject(QuanLyNhomNguoiDungService)
                            .getUserGroups(
                                {},
                                { pageIndex: 0, pageSize: 10, length: 10 }
                            )
                            .subscribe(),
                },
                children: [
                    {
                        path: 'create',
                        component: DetailNhomNguoiDungComponent,
                        canDeactivate: [CanDeactiveNhomNguoiDung],
                    },
                    {
                        path: ':id',
                        component: DetailNhomNguoiDungComponent,
                        resolve: {
                            userGroup: NhomNguoiDungResolver,
                        },
                        canDeactivate: [CanDeactiveNhomNguoiDung],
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
export class QuanLyNhomNguoiDungRoutingModule {}
