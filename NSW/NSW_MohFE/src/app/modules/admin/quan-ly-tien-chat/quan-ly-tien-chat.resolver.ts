import { Injectable } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    Router,
    RouterStateSnapshot,
    UrlTree,
} from '@angular/router';
import { Observable, catchError, throwError } from 'rxjs';
import { QuanLyTienChatService } from './quan-ly-tien-chat.service';
import { DetailTienChatComponent } from './detail-tien-chat/detail-tien-chat.component';

@Injectable({
    providedIn: 'root',
})
export class TienChatResolver {
    idTienChat: string;
    constructor(
        private _quanLyTienChatService: QuanLyTienChatService,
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
        this.idTienChat = route.paramMap.get('id');

        return this._quanLyTienChatService
            .getTienChatById(this.idTienChat)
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
export class CanDeactiveTienChat {
    canDeactivate(
        component: DetailTienChatComponent,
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
        if (!nextState.url.includes('/tien-chat')) {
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
