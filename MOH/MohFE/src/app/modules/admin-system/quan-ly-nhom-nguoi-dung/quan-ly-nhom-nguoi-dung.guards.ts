import { Observable } from 'rxjs';
import { DetailNhomNguoiDungComponent } from './detail-nhom-nguoi-dung/detail-nhom-nguoi-dung.component';
import {
    ActivatedRouteSnapshot,
    RouterStateSnapshot,
    UrlTree,
} from '@angular/router';
import { Injectable } from '@angular/core';

@Injectable({
    providedIn: 'root',
})
export class CanDeactiveNhomNguoiDung {
    canDeactivate(
        component: DetailNhomNguoiDungComponent,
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
        if (!nextState.url.includes('/nhom-nguoi-dung')) {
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
