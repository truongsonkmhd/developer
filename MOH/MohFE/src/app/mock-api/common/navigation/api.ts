import { Injectable } from '@angular/core';
import { FuseNavigationItem } from '@fuse/components/navigation';
import { FuseMockApiService } from '@fuse/lib/mock-api';
import { UserService } from 'app/core/user/user.service';
import { User } from 'app/core/user/user.types';
import {
    compactNavigation,
    defaultNavigation,
    futuristicNavigation,
    horizontalNavigation,
} from 'app/mock-api/common/navigation/data';
import { cloneDeep, take } from 'lodash-es';

@Injectable({ providedIn: 'root' })
export class NavigationMockApi {
    user: User;
    private readonly _compactNavigation: FuseNavigationItem[] =
        compactNavigation;
    private readonly _defaultNavigation: FuseNavigationItem[] =
        defaultNavigation;
    private readonly _futuristicNavigation: FuseNavigationItem[] =
        futuristicNavigation;
    private readonly _horizontalNavigation: FuseNavigationItem[] =
        horizontalNavigation;
    /**
     * Constructor
     */
    constructor(
        private _fuseMockApiService: FuseMockApiService,
        private _userService: UserService
    ) {
        // Register Mock API handlers
        this._userService.user$.pipe().subscribe((user) => {
            // console.log('user refresh: ', user);
            this.user = user;
            this.registerHandlers();
        });
    }

    // -----------------------------------------------------------------------------------------------------
    // @ Public methods
    // -----------------------------------------------------------------------------------------------------

    /**
     * Register Mock API handlers
     */
    registerHandlers(): void {
        // -----------------------------------------------------------------------------------------------------
        // @ Navigation - GET
        // -----------------------------------------------------------------------------------------------------
        this._fuseMockApiService.onGet('api/common/navigation').reply(() => {
            // Fill compact navigation children using the default navigation
            let _defaultMenu = this._defaultNavigation.filter((ele) => {
                if (
                    ele.userRole.some((menuRole) =>
                        this.user.roles.some(
                            (userRole) => userRole === menuRole
                        )
                    )
                ) {
                    return ele;
                }
            });

            this._compactNavigation.forEach((compactNavItem) => {
                this._defaultNavigation.forEach((defaultNavItem) => {
                    if (
                        defaultNavItem.id === compactNavItem.id &&
                        compactNavItem.userRole.some((menuRole) =>
                            this.user.roles.some(
                                (userRole) => userRole === menuRole
                            )
                        )
                    ) {
                        compactNavItem.children = cloneDeep(
                            defaultNavItem.children
                        );
                    }
                });
            });

            // Fill futuristic navigation children using the default navigation
            this._futuristicNavigation.forEach((futuristicNavItem) => {
                this._defaultNavigation.forEach((defaultNavItem) => {
                    if (
                        defaultNavItem.id === futuristicNavItem.id &&
                        futuristicNavItem.userRole.some((menuRole) =>
                            this.user.roles.some(
                                (userRole) => userRole === menuRole
                            )
                        )
                    ) {
                        futuristicNavItem.children = cloneDeep(
                            defaultNavItem.children
                        );
                    }
                });
            });

            // Fill horizontal navigation children using the default navigation
            this._horizontalNavigation.forEach((horizontalNavItem) => {
                this._defaultNavigation.forEach((defaultNavItem) => {
                    if (
                        defaultNavItem.id === horizontalNavItem.id &&
                        horizontalNavItem.userRole.some((menuRole) =>
                            this.user.roles.some(
                                (userRole) => userRole === menuRole
                            )
                        )
                    ) {
                        horizontalNavItem.children = cloneDeep(
                            defaultNavItem.children
                        );
                    }
                });
            });

            // Return the response
            return [
                200,
                {
                    compact: cloneDeep(this._compactNavigation),
                    default: cloneDeep(_defaultMenu),
                    futuristic: cloneDeep(this._futuristicNavigation),
                    horizontal: cloneDeep(this._horizontalNavigation),
                },
            ];
        });
    }
}
