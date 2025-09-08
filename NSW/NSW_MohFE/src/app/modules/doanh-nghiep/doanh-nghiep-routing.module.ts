import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { DoanhNghiepComponent } from './doanh-nghiep.component';
import { ListChuKyResolver, ListThuTucResolver } from './doanh-nghiep.resolver';
import { DonThutucComponent } from './don-thutuc/don-thutuc.component';
import { GiayPhepAttpComponent } from './giay-phep-attp/giay-phep-attp.component';
import { KetQuaComponent } from './ket-qua/ket-qua.component';
import { XuLyHoSoComponent } from './xu-ly-ho-so/xu-ly-ho-so.component';
import { CongBoSanPhamTrongNuocComponent } from './cong-bo-san-pham-trong-nuoc/cong-bo-san-pham-trong-nuoc.component';
import { CongBoSanPhamNuocNgoaiComponent } from './cong-bo-san-pham-nuoc-ngoai/cong-bo-san-pham-nuoc-ngoai.component';
import { DangKyQuangCaoComponent } from './dang-ky-quang-cao/dang-ky-quang-cao.component';
import { ThongTinDoanhNghiepComponent } from './thong-tin-doanh-nghiep/thong-tin-doanh-nghiep.component';
import { YeuCauBoSungComponent } from './yeu-cau-bo-sung/yeu-cau-bo-sung.component';
import { YeuCauKhacPhucComponent } from './yeu-cau-khac-phuc/yeu-cau-khac-phuc.component';

const routes: Routes = [
    {
        path: '',
        component: DoanhNghiepComponent,
        children: [
            {
                path: 'danh-sach-thu-tuc',
                resolve: {
                    hoSos: ListThuTucResolver,
                },
                component: DonThutucComponent,
            },
            {
                path: 'xu-ly',
                component: XuLyHoSoComponent,
                children: [
                    {
                        path: 'san-pham-trong-nuoc',
                        component: CongBoSanPhamTrongNuocComponent,
                    },
                    {
                        path: 'san-pham-nuoc-ngoai',
                        component: CongBoSanPhamNuocNgoaiComponent,
                    },
                    {
                        path: 'giay-phep-attp',
                        component: GiayPhepAttpComponent,
                    },
                    {
                        path: 'dang-ky-quang-cao',
                        component: DangKyQuangCaoComponent,
                    },
                    {
                        path: 'san-pham-trong-nuoc/:id',
                        component: CongBoSanPhamTrongNuocComponent,
                    },
                    {
                        path: 'san-pham-nuoc-ngoai/:id',
                        component: CongBoSanPhamNuocNgoaiComponent,
                    },
                    {
                        path: 'giay-phep-attp/:id',
                        component: GiayPhepAttpComponent,
                    },
                    {
                        path: 'dang-ky-quang-cao/:id',
                        component: DangKyQuangCaoComponent,
                    },
                ],
            },
            {
                path: 'ket-qua',
                component: KetQuaComponent,
            },
            {
                path: 'thong-tin-doanh-nghiep',
                resolve: {
                    chuKys: ListChuKyResolver
                },
                component: ThongTinDoanhNghiepComponent,
            },
            {
                path: 'yeu-cau-bo-sung',
                component: YeuCauBoSungComponent,
            },
            {
                path: 'yeu-cau-khac-phuc',
                component: YeuCauKhacPhucComponent,
            },
        ],
    },
];
@NgModule({
    imports: [RouterModule.forChild(routes)],
    exports: [RouterModule],
})
export class DoanhNghiepRoutingModule { }
