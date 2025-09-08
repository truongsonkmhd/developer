import { inject, NgModule } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    RouterModule,
    RouterStateSnapshot,
    Routes,
} from '@angular/router';
import { DashboardComponent } from './dashboard.component';
import { DetailDoanhNghiepComponent } from './danh-sach-doanh-nghiep/detail-doanh-nghiep/detail-doanh-nghiep.component';
import { DanhSachDoanhNghiepService } from './danh-sach-doanh-nghiep/danh-sach-doanh-nghiep.service';
import { DetailTienChatComponent } from './danh-sach-tien-chat/detail-tien-chat/detail-tien-chat.component';
import { DanhSachTienChatService } from './danh-sach-tien-chat/danh-sach-tien-chat.service';
const detailDoanhNghiepResolver = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const idCompany = route.paramMap.get('id');
    const _danhSachDoanhNghiepService = inject(DanhSachDoanhNghiepService);
    return _danhSachDoanhNghiepService
        .getCompanyInfoById({}, idCompany)
        .subscribe({
            error: (err) => {
                _danhSachDoanhNghiepService.doanhNghiep.next(null);
            },
        });
};
const detailTienChatResolver = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const idTienChat = route.paramMap.get('id');
    const _danhSachTienChatService = inject(DanhSachTienChatService);
    return _danhSachTienChatService.getTienChatById({}, idTienChat).subscribe({
        error: (err) => {
            _danhSachTienChatService.tienChat.next(null);
        },
    });
};
const routes: Routes = [
    {
        path: '',

        children: [
            {
                path: '',
                component: DashboardComponent,
            },
            {
                path: 'company/:id',
                component: DetailDoanhNghiepComponent,
                resolve: {
                    companyInfo: detailDoanhNghiepResolver,
                },
            },
            {
                path: 'tienchat/:id',
                component: DetailTienChatComponent,
                resolve: {
                    tienChatInfo: detailTienChatResolver,
                },
            },
        ],
    },
];

@NgModule({
    imports: [RouterModule.forChild(routes)],
    exports: [RouterModule],
})
export class DashboardRoutingModule {}
