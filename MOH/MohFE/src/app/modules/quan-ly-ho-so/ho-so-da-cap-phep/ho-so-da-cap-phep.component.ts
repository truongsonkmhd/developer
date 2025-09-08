import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';

@Component({
    selector: 'app-ho-so-da-cap-phep',
    standalone: true,
    imports: [
        CommonModule, RouterOutlet
    ],
    templateUrl: './ho-so-da-cap-phep.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HoSoDaCapPhepComponent extends BaseComponent{
    constructor(){
        super()
    }
    ngOnDestroy(): void {
        super.ngOnDestroy()
    }
    ngOnInit(): void {

    }
 }
