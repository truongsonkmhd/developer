import { NgModule, inject } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { QuanLyLoaiVanBanComponent } from './quan-ly-loai-van-ban.component';
import { DanhSachLoaiVanBanComponent } from './danh-sach-loai-van-ban/danh-sach-loai-van-ban.component';
import { QuanLyLoaiVanBanService } from './quan-ly-loai-van-ban.service';
import { ChinhSuaLoaiVanBanComponent } from './chinh-sua-loai-van-ban/chinh-sua-loai-van-ban.component';
import { QuanLyLoaiVanBanResolver } from './quan-ly-loai-van-ban.resolver';

const routes: Routes = [
    {
        path: '',
        component: QuanLyLoaiVanBanComponent,
        children: [
            {
                path: '',
                resolve: {
                    documentType: () =>
                        inject(QuanLyLoaiVanBanService)
                            .getAllDocumentType()
                            .subscribe(),
                },
                component: DanhSachLoaiVanBanComponent,
                children: [
                    {
                        path: 'create',
                        component: ChinhSuaLoaiVanBanComponent,
                    },
                    {
                        path: ':id',
                        component: ChinhSuaLoaiVanBanComponent,
                        resolve: {
                            documentType: QuanLyLoaiVanBanResolver,
                        },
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
export class QuanLyLoaiVanBanRoutingModule {}
