import { inject, NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { QuanLyKhoLuuTruComponent } from './quan-ly-kho-luu-tru.component';
import { ListKhoLuuTruComponent } from './list-kho-luu-tru/list-kho-luu-tru.component';
import { QuanLyKhoLuuTruService } from './quan-ly-kho-luu-tru.service';

const storageResolver = () => {
	const storageService = inject(QuanLyKhoLuuTruService);
	return storageService.searchStorage({ pageIndex: 0, pageSize: 10, length: 10 }, "")
}
const routes: Routes = [
	{
		path: '',
		component: QuanLyKhoLuuTruComponent,
		children: [
			{
				path: '',
				resolve: { storage: storageResolver },
				component: ListKhoLuuTruComponent
			}
		]
	}
];

@NgModule({
	imports: [RouterModule.forChild(routes)],
	exports: [RouterModule]
})
export class QuanLyKhoLuuTruRoutingModule { }
