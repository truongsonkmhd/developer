import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    Inject,
    type OnInit,
} from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import {
    IDocumentModel,
    LoaiGiayToMuaBan,
    LoaiHinhENUM,
} from 'app/models/Document.Model';
import { LoaiQuyTrinh } from 'app/models/Processes.Model';
import { TempCongVanBcaComponent } from '../../temp-cong-van-bca/temp-cong-van-bca.component';
import { css_cv } from 'app/models/Common.Model';
@Component({
    selector: 'app-cong-van-cho-bca',
    standalone: true,
    imports: [CommonModule, ShareModule, TempCongVanBcaComponent],
    templateUrl: './cong-van-cho-bca.component.html',
    styleUrls: ['./cong-van-cho-bca.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CongVanChoBcaComponent extends BaseComponent implements OnInit {
    borderGates: any[] = [];
    customFormalitys: any[] = [];
    css_cv = css_cv;
    dataSource: any[] = [];
    document: IDocumentModel;
    deligateName: string = '';
    loaiHinh = LoaiHinhENUM;
    loaiQuyTrinh = LoaiQuyTrinh;
    loaiGiayTo = LoaiGiayToMuaBan;
    signName: string = '';
    nowDate = new Date();
    vehicles: any[] = [];
    statusSendCVC04 = ['ChuaGui', 'DaGui', 'TuChoi', 'DongY'];
    rankName: string = '';
    constructor(
        private dialogRef: MatDialogRef<CongVanChoBcaComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();
        this.document = this.data.document;
        this.borderGates = this.data.borderGates;
        this.customFormalitys = this.data.customFormalitys;
        this.dataSource = this.data.dataSource;
        this.vehicles = this.data.vehicles;
        this.signName = this.data?.signName;
        this.deligateName = this.data?.deligateName;
        this.rankName = this.data?.rankName;
    }
    ngOnInit(): void {}
    btnExportCv() {
        let mywindow = window.open('', '', 'height=850,width=1100');
        let title = '<html><head><title>Công văn</title>';
        let css = `<style>${css_cv}</style>`;
        let content =
            '</head><body>' +
            document.getElementById('contentPrint').innerHTML +
            '</body></html>';
        let divContent = title + css + content;
        mywindow.document.write(divContent);

        mywindow.document.close(); // necessary for IE >= 10

        mywindow.print();
    }
    closePopup(result: any = false) {
        this.dialogRef.close(result);
    }
}
