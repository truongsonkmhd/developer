import { inject, NgModule } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    RouterModule,
    RouterStateSnapshot,
    Routes,
} from '@angular/router';
import { QuanLyTienChatComponent } from './quan-ly-tien-chat.component';
import {
    CanDeactiveTienChat,
    TienChatResolver,
} from './quan-ly-tien-chat.resolver';
import { QuanLyTienChatService } from './quan-ly-tien-chat.service';
import { DetailTienChatComponent } from './detail-tien-chat/detail-tien-chat.component';

const tienChatResolver = (
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
) => {
    const _quanLyTienChatSerivce = inject(QuanLyTienChatService);
    _quanLyTienChatSerivce
        .searchAllTienChat(
            {
                isDeleted: false,
            },
            { pageIndex: 0, pageSize: 10, length: 10 }
        )
        .subscribe({
            error: () => {
                _quanLyTienChatSerivce.tienChats.next([]);
            },
        });
};
const routes: Routes = [
    {
        path: '',
        component: QuanLyTienChatComponent,
        resolve: {
            tienchats: tienChatResolver,
        },
        children: [
            {
                path: 'create',
                component: DetailTienChatComponent,
                canDeactivate: [CanDeactiveTienChat],
            },
            {
                path: ':id',
                component: DetailTienChatComponent,
                resolve: {
                    tienchat: TienChatResolver,
                },
                canDeactivate: [CanDeactiveTienChat],
            },
        ],
    },
];

@NgModule({
    imports: [RouterModule.forChild(routes)],
    exports: [RouterModule],
})
export class QuanLyTienChatRoutingModule {}
