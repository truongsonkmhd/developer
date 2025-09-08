import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
// import { OnlyofficeEditorComponent } from './onlyoffice-editor.component';
import { OnlyofficeEditorService } from './onlyoffice-editor.service';

@NgModule({
  imports: [
    CommonModule,
    HttpClientModule
  ],
  providers: [
    OnlyofficeEditorService
  ],
})
export class OnlyofficeEditorModule { }