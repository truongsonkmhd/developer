import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
@Component({
    selector: 'app-root',
    templateUrl: './app.component.html',
    styleUrls: ['./app.component.scss'],
    standalone: true,
    imports: [RouterOutlet],
})
export class AppComponent {
    title = 'angular-unit-testing';
    /**
     * Constructor
     */
    constructor() {}
    getNumber(number): boolean {
        if (number == 0) return null;
        return number % 2 == 0;
    }
}
