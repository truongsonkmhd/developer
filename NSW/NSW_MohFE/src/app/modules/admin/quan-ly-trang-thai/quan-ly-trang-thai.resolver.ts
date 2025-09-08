import { Injectable } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    Router,
    RouterStateSnapshot,
    UrlTree,
} from '@angular/router';
import { Observable, catchError, throwError } from 'rxjs';
import { QuanLyTrangThaiService } from './quan-ly-trang-thai.service';
import { DetailTrangThaiComponent } from './detail-trang-thai/detail-trang-thai.component';

@Injectable({
    providedIn: 'root',
})
export class TrangThaiResolver {
    idTrangThai: string;
    constructor(
        private _quanLyTrangThaiService: QuanLyTrangThaiService,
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
        this.idTrangThai = route.paramMap.get('id');

        return this._quanLyTrangThaiService
            .getStepStatusById(this.idTrangThai)
            .pipe(
                catchError((err) => {
                    console.error(err);

                    // Get the parent url
                    const parentUrl = state.url
                        .split('/')
                        .slice(0, -1)
                        .join('/');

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
export class CanDeactiveTrangThai {
    canDeactivate(
        component: DetailTrangThaiComponent,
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
        if (!nextState.url.includes('/trang-thai')) {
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
