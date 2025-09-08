import { Route } from '@angular/router';
import { appCanActivate, initialDataResolver } from 'app/app.resolvers';
import { AuthGuard } from 'app/core/auth/guards/auth.guard';
import { NoAuthGuard } from 'app/core/auth/guards/noAuth.guard';
import { LayoutComponent } from 'app/layout/layout.component';

// @formatter:off
/* eslint-disable max-len */
/* eslint-disable @typescript-eslint/explicit-function-return-type */
export const appRoutes: Route[] = [
    // Redirect empty path to '/dashboards/project'
    { path: '', pathMatch: 'full', redirectTo: 'home' },

    // Redirect signed-in user to the '/dashboards/home'
    //
    // After the user signs in, the sign-in page will redirect the user to the 'signed-in-redirect'
    // path. Below is another redirection for that path to redirect the user to the desired
    // location. This is a small convenience to keep all main routes together here on this file.
    {
        path: 'signed-in-redirect',
        pathMatch: 'full',
        redirectTo: 'home',
    },

    // Auth routes for guests
    {
        path: '',
        canActivate: [NoAuthGuard],
        canActivateChild: [NoAuthGuard],
        component: LayoutComponent,
        data: {
            layout: 'empty',
        },
        children: [
            {
                path: 'confirmation-required',
                loadChildren: () =>
                    import(
                        'app/modules/auth/confirmation-required/confirmation-required.routes'
                    ),
            },
            {
                path: 'forgot-password',
                loadChildren: () =>
                    import(
                        'app/modules/auth/forgot-password/forgot-password.routes'
                    ),
            },
            {
                path: 'reset-password',
                loadChildren: () =>
                    import(
                        'app/modules/auth/reset-password/reset-password.routes'
                    ),
            },
            {
                path: 'sign-in',
                loadChildren: () =>
                    import('app/modules/auth/sign-in/sign-in.routes'),
            },
            {
                path: 'sign-up',
                loadChildren: () =>
                    import('app/modules/auth/sign-up/sign-up.routes'),
            },
        ],
    },

    // Auth routes for authenticated users
    {
        path: '',
        canActivate: [AuthGuard],
        canActivateChild: [AuthGuard],
        component: LayoutComponent,
        data: {
            layout: 'empty',
        },
        children: [
            {
                path: 'sign-out',
                loadChildren: () =>
                    import('app/modules/auth/sign-out/sign-out.routes'),
            },
            {
                path: 'unlock-session',
                loadChildren: () =>
                    import(
                        'app/modules/auth/unlock-session/unlock-session.routes'
                    ),
            },
        ],
    },

    // Landing routes
    {
        path: '',
        component: LayoutComponent,
        data: {
            layout: 'empty',
        },
        children: [
            {
                path: 'landingHome',
                loadChildren: () =>
                    import('app/modules/landing/home/home.routes'),
            },
        ],
    },

    // Admin routes
    {
        path: '',
        canActivate: [AuthGuard],
        canActivateChild: [AuthGuard],
        component: LayoutComponent,
        resolve: {
            initialData: initialDataResolver,
        },
        children: [
            // Dashboards
            {
                path: '',
                children: [
                    {
                        path: 'home',
                        canActivate: [appCanActivate],
                        // canActivate: [appCanactive],
                        loadChildren: () =>
                            import(
                                'app/modules/dashboard/dashboard.module'
                            ).then((m) => m.DashboardModule),
                    },

                    {
                        path: 'quy-trinh',
                        loadChildren: () =>
                            import(
                                `app/modules/admin/quan-ly-quy-trinh/quan-ly-quy-trinh.module`
                            ).then((m) => m.QuanLyQuyTrinhModule),
                    },
                    {
                        path: 'ho-so',
                        loadChildren: () =>
                            import(
                                `app/modules/quan-ly-ho-so/quan-ly-ho-so.module`
                            ).then((m) => m.QuanLyHoSoModule),
                    },
                    {
                        path: 'loai-van-ban',
                        loadChildren: () =>
                            import(
                                `app/modules/admin/quan-ly-loai-van-ban/quan-ly-loai-van-ban.module`
                            ).then((m) => m.QuanLyLoaiVanBanModule),
                    },
                    {
                        path: 'nguoi-dung',
                        loadChildren: () =>
                            import(
                                `app/modules/admin-system/quan-ly-nguoi-dung/quan-ly-nguoi-dung.module`
                            ).then((m) => m.QuanLyNguoiDungModule),
                    },
                    {
                        path: 'nhom-nguoi-dung',
                        loadChildren: () =>
                            import(
                                `app/modules/admin-system/quan-ly-nhom-nguoi-dung/quan-ly-nhom-nguoi-dung.module`
                            ).then((m) => m.QuanLyNhomNguoiDungModule),
                    },
                    {
                        path: 'chuc-danh',
                        loadChildren: () =>
                            import(
                                `app/modules/admin-system/quan-ly-chuc-danh/quan-ly-chuc-danh.module`
                            ).then((m) => m.QuanLyChucDanhModule),
                    },
                    {
                        path: 'trang-thai',
                        loadChildren: () =>
                            import(
                                `app/modules/admin/quan-ly-trang-thai/quan-ly-trang-thai.module`
                            ).then((m) => m.QuanLyTrangThaiModule),
                    },
                    {
                        path: 'dieu-khoan',
                        loadChildren: () =>
                            import(
                                `app/modules/admin/quan-ly-dieu-khoan/quan-ly-dieu-khoan.module`
                            ).then((m) => m.QuanLyDieuKhoanModule),
                    },
                    {
                        path: 'tien-chat',
                        loadChildren: () =>
                            import(
                                `app/modules/admin/quan-ly-tien-chat/quan-ly-tien-chat.module`
                            ).then((m) => m.QuanLyTienChatModule),
                    },
                ],
            },

            // 404 & Catch all
            {
                path: '404-not-found',
                pathMatch: 'full',
                loadChildren: () =>
                    import('app/modules/pages/err-404/error-404.module').then(
                        (m) => m.Error404Module
                    ),
            },
            { path: '**', redirectTo: '404-not-found' },
        ],
    },
];
