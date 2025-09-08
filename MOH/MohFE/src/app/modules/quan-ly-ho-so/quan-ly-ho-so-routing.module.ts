import { NgModule, inject } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    RouterModule,
    RouterStateSnapshot,
    Routes,
} from '@angular/router';
import { QuanLyHoSoComponent } from './quan-ly-ho-so.component';
import { HoSoCanXuLyComponent } from './ho-so-can-xu-ly/ho-so-can-xu-ly.component';
import { QuanLyHoSoService } from './quan-ly-ho-so.service';
import { DanhSachHoSoComponent } from './ho-so-can-xu-ly/danh-sach-ho-so/danh-sach-ho-so.component';
import { XuLyHoSoComponent } from './ho-so-can-xu-ly/xu-ly-ho-so/xu-ly-ho-so.component';
import { HoSoDaCapPhepComponent } from './ho-so-da-cap-phep/ho-so-da-cap-phep.component';
import { DanhSachHoSoCapPhepComponent } from './ho-so-da-cap-phep/danh-sach-ho-so-cap-phep/danh-sach-ho-so-cap-phep.component';
import { XuLyHoSoDangThuHoiComponent } from './xu-ly-ho-so-dang-thu-hoi/xu-ly-ho-so-dang-thu-hoi.component';
import { DanhSachHoSoDangThuHoiComponent } from './xu-ly-ho-so-dang-thu-hoi/danh-sach-ho-so-dang-thu-hoi/danh-sach-ho-so-dang-thu-hoi.component';
import { XuLyHoSoDangDieuChinhComponent } from './xu-ly-ho-so-dang-dieu-chinh/xu-ly-ho-so-dang-dieu-chinh.component';
import { DanhSachHoSoDangDieuChinhComponent } from './xu-ly-ho-so-dang-dieu-chinh/danh-sach-ho-so-dang-dieu-chinh/danh-sach-ho-so-dang-dieu-chinh.component';
import { ChiTietHoSoComponent } from './chi-tiet-ho-so/chi-tiet-ho-so.component';
import { TraCuHoSoComponent } from './tra-cu-ho-so/tra-cu-ho-so.component';
import path from 'app/utils/path';
import { TheoDoiHoSoComponent } from './theo-doi-ho-so/theo-doi-ho-so.component';
import { DanhSachTheoDoiHoSoComponent } from './theo-doi-ho-so/danh-sach-theo-doi-ho-so/danh-sach-theo-doi-ho-so.component';
import { DanhSachPhieuTrinhComponent } from './ho-so-can-xu-ly/danh-sach-phieu-trinh/danh-sach-phieu-trinh.component';
import { PageEvent } from '@angular/material/paginator';
import { HinhThucValue } from 'app/models/Document.Model';
import { DanhSachVanBanComponent } from './ho-so-can-xu-ly/danh-sach-van-ban/danh-sach-van-ban.component';
import { ChiTietPhieuTrinhComponent } from './chi-tiet-phieu-trinh/chi-tiet-phieu-trinh.component';
import { ChiTietVanBanComponent } from './chi-tiet-van-ban/chi-tiet-van-ban.component';
import { LichSuXyLyComponent } from './ho-so-can-xu-ly/lich-su-xu-ly/lich-su-xu-ly.component';
import { DanhSachHoSoDuocChiaSeComponent } from './ho-so-duoc-chia-se/danh-sach-ho-so-duoc-chia-se/danh-sach-ho-so-duoc-chia-se.component';
import { HoSoDuocChiaSeComponent } from './ho-so-duoc-chia-se/ho-so-duoc-chia-se.component';

const hinhThuc = HinhThucValue;

const getHoSoById = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const idHoSo = route.paramMap.get('id');
    const _quanLyHoSoService = inject(QuanLyHoSoService);
    if (idHoSo) {
        _quanLyHoSoService.getHoSoById(idHoSo).subscribe({
            error: () => {
                _quanLyHoSoService.document.next(null);
            },
        });
    }
};
const getDetailHoSo = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const idHoSo = route.queryParamMap.get('id');
    const _quanLyHoSoService = inject(QuanLyHoSoService);
    if (idHoSo) {
        _quanLyHoSoService.getHoSoById(idHoSo).subscribe({
            error: () => {
                _quanLyHoSoService.document.next(null);
            },
        });
    }
};

const getDetailChiaSeHoSo = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const idHoSo = route.queryParamMap.get('id');
    const _quanLyHoSoService = inject(QuanLyHoSoService);
    if (idHoSo) {
        _quanLyHoSoService.getHoSoChiaSeById(idHoSo).subscribe({
            error: () => {
                _quanLyHoSoService.document.next(null);
            },
        });
    }
};
const getHoSoCanXuLy = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const pageIndex = route.queryParamMap.get('pageIndex')
        ? parseInt(route.queryParamMap.get('pageIndex'))
        : 0;

    let type = route.queryParamMap.get('hinhThuc') ?? hinhThuc.NHAPKHAU;

    let searchObj: any = {
        // hinhThuc: type,
    };

    const _quanLyHoSoService = inject(QuanLyHoSoService);

    _quanLyHoSoService
        .getHoSoCanXuLy(searchObj, {
            pageIndex: pageIndex,
            pageSize: 10,
            length: 10,
        })
        .subscribe({
            error: (err) => {
                console.log('zo err');

                _quanLyHoSoService.hoSoXuLys.next([]);
            },
        });
};
const getAllHoSo = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const pageIndex = route.queryParamMap.get('pageIndex')
        ? parseInt(route.queryParamMap.get('pageIndex'))
        : 0;

    let type = route.queryParamMap.get('hinhThuc') ?? hinhThuc.NHAPKHAU;

    let searchObj: any = {
        // hinhThuc: type,
    };
    const _quanLyHoSoService = inject(QuanLyHoSoService);
    _quanLyHoSoService
        .searchAllHoSo(searchObj, {
            pageIndex: pageIndex,
            pageSize: 10,
            length: 10,
        })
        .subscribe({
            error: (err) => {
                console.log('zo err');

                _quanLyHoSoService.hoSos.next([]);
            },
        });
};
const getAllHoSoChiaSe = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const pageIndex = route.queryParamMap.get('pageIndex')
        ? parseInt(route.queryParamMap.get('pageIndex'))
        : 0;

    let type = route.queryParamMap.get('hinhThuc') ?? hinhThuc.NHAPKHAU;

    let searchObj: any = {
        // hinhThuc: type,
    };
    const _quanLyHoSoService = inject(QuanLyHoSoService);
    _quanLyHoSoService
        .searchAllHoSoChiaSe(searchObj, {
            pageIndex: pageIndex,
            pageSize: 10,
            length: 10,
        })
        .subscribe({
            error: (err) => {
                console.log('zo err');

                _quanLyHoSoService.hoSos.next([]);
            },
        });
};
const getHoSoDaCapGiayPhepGiayPhep = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const pageIndex = route.queryParamMap.get('pageIndex')
        ? parseInt(route.queryParamMap.get('pageIndex'))
        : 0;

    let type = route.queryParamMap.get('hinhThuc') ?? hinhThuc.NHAPKHAU;
    let isHoSoDeXuat =
        route.queryParamMap.get('isHoSoDeXuat') == 'true' ? true : false;
    let searchObj: any = {
        // hinhThuc: type,
    };
    const _quanLyHoSoService = inject(QuanLyHoSoService);
    if (!isHoSoDeXuat) {
        _quanLyHoSoService
            .getHoSoDaCapGiayPhep(searchObj, {
                pageIndex: pageIndex,
                pageSize: 10,
                length: 10,
            })
            .subscribe({
                error: (err) => {
                    console.log('zo err');

                    _quanLyHoSoService.hoSoDaCapPheps.next([]);
                },
            });
    }
};
const getHoSoDangThuHoi = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const pageIndex = route.queryParamMap.get('pageIndex')
        ? parseInt(route.queryParamMap.get('pageIndex'))
        : 0;
    const _quanLyHoSoService = inject(QuanLyHoSoService);

    _quanLyHoSoService
        .getHoSoDangThuHoiGiayPhep(
            {},
            { pageIndex: pageIndex, pageSize: 10, length: 10 }
        )
        .subscribe({
            error: (err) => {
                console.log('zo err');

                _quanLyHoSoService.hoSoDangThuHois.next([]);
            },
        });
};
const getHoSoDangDieuChinh = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const pageIndex = route.queryParamMap.get('pageIndex')
        ? parseInt(route.queryParamMap.get('pageIndex'))
        : 0;

    let type = route.queryParamMap.get('hinhThuc') ?? hinhThuc.NHAPKHAU;

    let searchObj: any = {
        // hinhThuc: type,
    };
    const _quanLyHoSoService = inject(QuanLyHoSoService);

    _quanLyHoSoService
        .getHoSoDangDieuChinhGiayPhep(searchObj, {
            pageIndex: pageIndex,
            pageSize: 10,
            length: 10,
        })
        .subscribe({
            error: (err) => {
                console.log('zo err');

                _quanLyHoSoService.hoSoDangDieuChinhs.next([]);
            },
        });
};
const getHoSoTheoDoi = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const pageIndex = route.queryParamMap.get('pageIndex')
        ? parseInt(route.queryParamMap.get('pageIndex'))
        : 0;
    const _quanLyHoSoService = inject(QuanLyHoSoService);

    let type = route.queryParamMap.get('hinhThuc') ?? hinhThuc.NHAPKHAU;

    let searchObj: any = {
        // hinhThuc: type,
    };

    _quanLyHoSoService
        .searchHoSoTheoDoi(searchObj, {
            pageIndex: pageIndex,
            pageSize: 10,
            length: 10,
        })
        .subscribe({
            error: (err) => {
                _quanLyHoSoService.hoSoTheoDois.next([]);
            },
        });
};
const getHoSoDuocChiaSe = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const pageIndex = route.queryParamMap.get('pageIndex')
        ? parseInt(route.queryParamMap.get('pageIndex'))
        : 0;
    const _quanLyHoSoService = inject(QuanLyHoSoService);

    let type = route.queryParamMap.get('hinhThuc') ?? hinhThuc.NHAPKHAU;

    let searchObj: any = {
        // hinhThuc: type,
    };

    _quanLyHoSoService
        .searchHoSoDuocChiaSe(searchObj, {
            pageIndex: pageIndex,
            pageSize: 10,
            length: 10,
        })
        .subscribe({
            error: (err) => {
                _quanLyHoSoService.hoSoTheoDois.next([]);
            },
        });
};
const phieuTrinh = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const pageIndex = route.queryParamMap.get('pageIndex')
        ? parseInt(route.queryParamMap.get('pageIndex'))
        : 0;
    const idHoSo = route.paramMap.get('id');
    const _quanLyHoSoService = inject(QuanLyHoSoService);
    if (idHoSo) {
        _quanLyHoSoService
            .allGiveBackByDocument(idHoSo, {
                pageIndex: pageIndex,
                pageSize: 10,
                length: 10,
            })
            .subscribe();
    }
};
const routes: Routes = [
    {
        path: '',
        component: QuanLyHoSoComponent,
        children: [
            {
                path: 'can-xu-ly',
                component: HoSoCanXuLyComponent,
                data: {
                    breadcrumb: 'can-xu-ly',
                },
                children: [
                    {
                        path: '',
                        component: DanhSachHoSoComponent,
                        data: {
                            breadcrumb: '',
                        },
                        resolve: {
                            hoSos: getHoSoCanXuLy,
                        },
                    },
                    {
                        path: 'detail',
                        component: ChiTietHoSoComponent,
                        resolve: {
                            hoSoDetail: getDetailHoSo,
                        },
                    },
                    {
                        path: ':id',
                        component: XuLyHoSoComponent,
                        resolve: {
                            hoSo: getHoSoById,
                        },
                    },
                    {
                        path: 'phieu-trinh',
                        children: [
                            {
                                path: ':id',
                                component: DanhSachPhieuTrinhComponent,
                                resolve: {
                                    hoSos: phieuTrinh,
                                },
                            },
                            {
                                path: 'detail/:id',
                                component: ChiTietPhieuTrinhComponent,
                                resolve: {
                                    hoSos: phieuTrinh,
                                },
                            },
                        ],
                    },
                    {
                        path: 'van-ban',
                        children: [
                            {
                                path: ':id',
                                component: DanhSachVanBanComponent,
                            },
                            {
                                path: 'detail/:id',
                                component: ChiTietVanBanComponent,
                            },
                        ],
                    },
                    {
                        path: 'lich-su',
                        children: [
                            {
                                path: ':id',
                                component: LichSuXyLyComponent,
                            },
                        ],
                    },
                ],
            },
            {
                path: 'da-cap-giay-phep',
                component: HoSoDaCapPhepComponent,
                children: [
                    {
                        path: '',
                        component: DanhSachHoSoCapPhepComponent,
                        resolve: {
                            hoSos: getHoSoDaCapGiayPhepGiayPhep,
                        },
                    },
                    {
                        path: 'detail',
                        component: ChiTietHoSoComponent,
                        resolve: {
                            hoSoDetail: getDetailHoSo,
                        },
                    },
                    {
                        path: ':id',
                        component: XuLyHoSoComponent,
                        resolve: {
                            hoSo: getHoSoById,
                        },
                    },
                    {
                        path: 'phieu-trinh',
                        children: [
                            {
                                path: ':id',
                                component: DanhSachPhieuTrinhComponent,
                                resolve: {
                                    hoSos: phieuTrinh,
                                },
                            },
                            {
                                path: 'detail/:id',
                                component: ChiTietPhieuTrinhComponent,
                                resolve: {
                                    hoSos: phieuTrinh,
                                },
                            },
                        ],
                    },
                    {
                        path: 'van-ban',
                        children: [
                            {
                                path: ':id',
                                component: DanhSachVanBanComponent,
                            },
                            {
                                path: 'detail/:id',
                                component: ChiTietVanBanComponent,
                            },
                        ],
                    },
                    {
                        path: 'lich-su',
                        children: [
                            {
                                path: ':id',
                                component: LichSuXyLyComponent,
                            },
                        ],
                    },
                ],
            },
            {
                path: 'dang-thu-hoi',
                component: XuLyHoSoDangThuHoiComponent,
                children: [
                    {
                        path: '',
                        component: DanhSachHoSoDangThuHoiComponent,
                        resolve: {
                            hoSos: getHoSoDangThuHoi,
                        },
                    },
                    {
                        path: 'detail',
                        component: ChiTietHoSoComponent,
                        resolve: {
                            hoSoDetail: getDetailHoSo,
                        },
                    },
                    {
                        path: ':id',
                        component: XuLyHoSoComponent,
                        resolve: {
                            hoSo: getHoSoById,
                        },
                    },
                    {
                        path: 'phieu-trinh',
                        children: [
                            {
                                path: ':id',
                                component: DanhSachPhieuTrinhComponent,
                                resolve: {
                                    hoSos: phieuTrinh,
                                },
                            },
                            {
                                path: 'detail/:id',
                                component: ChiTietPhieuTrinhComponent,
                                resolve: {
                                    hoSos: phieuTrinh,
                                },
                            },
                        ],
                    },
                    {
                        path: 'van-ban',
                        children: [
                            {
                                path: ':id',
                                component: DanhSachVanBanComponent,
                            },
                            {
                                path: 'detail/:id',
                                component: ChiTietVanBanComponent,
                            },
                        ],
                    },
                    {
                        path: 'lich-su',
                        children: [
                            {
                                path: ':id',
                                component: LichSuXyLyComponent,
                            },
                        ],
                    },
                ],
            },
            {
                path: 'dang-dieu-chinh',
                component: XuLyHoSoDangDieuChinhComponent,
                children: [
                    {
                        path: '',
                        component: DanhSachHoSoDangDieuChinhComponent,
                        resolve: {
                            hoSos: getHoSoDangDieuChinh,
                        },
                    },
                    {
                        path: 'detail',
                        component: ChiTietHoSoComponent,
                        resolve: {
                            hoSoDetail: getDetailHoSo,
                        },
                    },
                    {
                        path: ':id',
                        component: XuLyHoSoComponent,
                        resolve: {
                            hoSo: getHoSoById,
                        },
                    },
                    {
                        path: 'phieu-trinh',
                        children: [
                            {
                                path: ':id',
                                component: DanhSachPhieuTrinhComponent,
                                resolve: {
                                    hoSos: phieuTrinh,
                                },
                            },
                            {
                                path: 'detail/:id',
                                component: ChiTietPhieuTrinhComponent,
                                resolve: {
                                    hoSos: phieuTrinh,
                                },
                            },
                        ],
                    },
                    {
                        path: 'van-ban',
                        children: [
                            {
                                path: ':id',
                                component: DanhSachVanBanComponent,
                            },
                            {
                                path: 'detail/:id',
                                component: ChiTietVanBanComponent,
                            },
                        ],
                    },
                    {
                        path: 'lich-su',
                        children: [
                            {
                                path: ':id',
                                component: LichSuXyLyComponent,
                            },
                        ],
                    },
                ],
            },
            {
                path: 'theo-doi',
                component: TheoDoiHoSoComponent,
                children: [
                    {
                        path: '',
                        component: DanhSachTheoDoiHoSoComponent,
                        resolve: {
                            hoSos: getHoSoTheoDoi,
                        },
                    },
                    {
                        path: 'detail',
                        component: ChiTietHoSoComponent,
                        resolve: {
                            hoSoDetail: getDetailHoSo,
                        },
                    },
                    {
                        path: ':id',
                        component: XuLyHoSoComponent,
                        resolve: {
                            hoSo: getHoSoById,
                        },
                    },
                    {
                        path: 'phieu-trinh',
                        children: [
                            {
                                path: ':id',
                                component: DanhSachPhieuTrinhComponent,
                                resolve: {
                                    hoSos: phieuTrinh,
                                },
                            },
                            {
                                path: 'detail/:id',
                                component: ChiTietPhieuTrinhComponent,
                                resolve: {
                                    hoSos: phieuTrinh,
                                },
                            },
                        ],
                    },
                    {
                        path: 'van-ban',
                        children: [
                            {
                                path: ':id',
                                component: DanhSachVanBanComponent,
                            },
                            {
                                path: 'detail/:id',
                                component: ChiTietVanBanComponent,
                            },
                        ],
                    },
                    {
                        path: 'lich-su',
                        children: [
                            {
                                path: ':id',
                                component: LichSuXyLyComponent,
                            },
                        ],
                    },
                ],
            },
            {
                path: 'duoc-chia-se',
                component: HoSoDuocChiaSeComponent,
                children: [
                    {
                        path: '',
                        component: DanhSachHoSoDuocChiaSeComponent,
                        resolve: {
                            hoSos: getHoSoDuocChiaSe,
                        },
                    },
                                {
                                    path: 'detail',
                                    component: ChiTietHoSoComponent,
                                    resolve: {
                                        hoSoDetail: getDetailHoSo,
                                    },
                                },
                                {
                                    path: ':id',
                                    component: XuLyHoSoComponent,
                                    resolve: {
                                        hoSo: getHoSoById,
                                    },
                                },
                                {
                                    path: 'phieu-trinh',
                                    children: [
                                        {
                                            path: ':id',
                                            component: DanhSachPhieuTrinhComponent,
                                            resolve: {
                                                hoSos: phieuTrinh,
                                            },
                                        },
                                        {
                                            path: 'detail/:id',
                                            component: ChiTietPhieuTrinhComponent,
                                            resolve: {
                                                hoSos: phieuTrinh,
                                            },
                                        },
                                    ],
                                }
                            ],
                        },
                        {
                            path: 'tra-cuu',
                            children: [
                                {
                                    path: '',
                                    component: TraCuHoSoComponent,
                                    resolve: {
                                        hoSos: getAllHoSo,
                                    },
                                },
                                {
                                    path: 'detail',
                                    component: ChiTietHoSoComponent,
                                    resolve: {
                                        hoSoDetail: getDetailHoSo,
                                    },
                                },
                            ],
                        },
                        {
                            path: 'chia-se',
                            children: [
                                {
                                    path: '',
                                    component: TraCuHoSoComponent,
                                    resolve: {
                                        hoSos: getAllHoSoChiaSe,
                                    },
                                },
                                {
                                    path: 'detail',
                                    component: ChiTietHoSoComponent,
                                    resolve: {
                                        hoSoDetail: getDetailChiaSeHoSo,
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
export class QuanLyHoSoRoutingModule { }
