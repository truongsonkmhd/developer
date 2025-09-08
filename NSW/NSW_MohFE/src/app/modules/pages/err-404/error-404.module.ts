import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { error404Routes } from './error-404.routing';

@NgModule({
    declarations: [],
    imports: [RouterModule.forChild(error404Routes)],
})
export class Error404Module {}
