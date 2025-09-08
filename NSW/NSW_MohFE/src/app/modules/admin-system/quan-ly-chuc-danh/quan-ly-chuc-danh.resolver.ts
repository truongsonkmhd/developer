import { Injectable } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    Router,
    RouterStateSnapshot,
    UrlTree,
} from '@angular/router';
import { Observable, catchError, throwError } from 'rxjs';
import { QuanLyChucDanhService } from './quan-ly-chuc-danh.service';
import { DetailChucDanhComponent } from './detail-chuc-danh/detail-chuc-danh.component';

@Injectable({
    providedIn: 'root',
})
export class ChucDanhResolver {
    idRank: string;
    constructor(
        private _quanLyChucDanhService: QuanLyChucDanhService,
        private _router: Router
    ) {}
    /**
     * Resolver
     *
     * @param route
     * @param state
     */
    resolve(
        route: ActivatedRouteSnapshot,
        state: RouterStateSnapshot
    ): Observable<any> {
        this.idRank = route.paramMap.get('id');

        return this._quanLyChucDanhService.getRankById(this.idRank).pipe(
            catchError((err) => {
                console.error(err);

                // Get the parent url
                const parentUrl = state.url.split('/').slice(0, -1).join('/');

                // Navigate to there
                this._router.navigateByUrl(parentUrl);

                // Throw an error
                return throwError(err);
            })
        );
    }
}
@Injectable({
    providedIn: 'root',
})
export class CanDeactiveChucDanh {
    canDeactivate(
        component: DetailChucDanhComponent,
        currentRoute: ActivatedRouteSnapshot,
        currentState: RouterStateSnapshot,
        nextState: RouterStateSnapshot
    ):
        | Observable<boolean | UrlTree>
        | Promise<boolean | UrlTree>
        | boolean
        | UrlTree {
        let nextRoute: ActivatedRouteSnapshot = nextState.root;
        while (nextRoute.firstChild) {
            nextRoute = nextRoute.firstChild;
        }
        if (!nextState.url.includes('/chuc-danh')) {
            // Let it navigate
            return true;
        }

        // If we are navigating to another contact...
        if (nextRoute.paramMap.get('id')) {
            // Just navigate
            return true;
        }
        // Otherwise...
        else {
            // Close the drawer first, and then navigate
            return component.closeDrawer().then(() => true);
        }
    }
}
