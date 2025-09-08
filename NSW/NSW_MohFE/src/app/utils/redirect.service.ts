import { Injectable } from '@angular/core';
import { Router } from '@angular/router';

@Injectable({
    providedIn: 'root',
})
export class RedirectService {
    constructor(private router: Router) {}

    goToPage(root, $myParam: string = '', $id: string = ''): void {
        const navigationDetails: string[] = [root];
        if ($myParam.length) {
            navigationDetails.push($myParam);
        }
        if ($id.length) {
            navigationDetails.push($id);
        }
        this.router.navigate(navigationDetails);
    }
}
