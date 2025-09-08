import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';

@Component({
    selector: 'app-quan-ly-nguoi-dung',
    templateUrl: './quan-ly-nguoi-dung.component.html',
    standalone: true,
    imports: [CommonModule, RouterOutlet],
})
export class QuanLyNguoiDungComponent {}
