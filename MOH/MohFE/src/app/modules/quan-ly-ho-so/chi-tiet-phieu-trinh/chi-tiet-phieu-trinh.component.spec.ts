import { TestBed } from '@angular/core/testing';
import { ChiTietPhieuTrinhComponent } from './chi-tiet-phieu-trinh.component';
import { provideRouter } from '@angular/router';
import { QuanLyHoSoService } from '../quan-ly-ho-so.service';

describe('Unit test ChiTietPhieuTrinhComponent', () => {
    let service: QuanLyHoSoService;
    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ChiTietPhieuTrinhComponent],
            providers: [provideRouter([])],
        }).compileComponents();

        service = TestBed.inject(QuanLyHoSoService);
    });

    it('should create the app', () => {
        const fixture = TestBed.createComponent(ChiTietPhieuTrinhComponent);
        const app = fixture.componentInstance;
        expect(app).toBeTruthy();
    });
    // it('check service get bordergate', () => {
    //     let mockData = {
    //         data: [],
    //         status: true,
    //     };
    //     service
    //         .getHoSoCoTheThuHoiGiayPhep(
    //             {},
    //             { pageIndex: 0, pageSize: 10, length: 10 }
    //         )
    //         .subscribe((data) => {
    //             expect(data).toEqual(mockData);
    //         });
    // });
    // it(`should have the 'angular-unit-testing' title`, () => {
    //     const fixture = TestBed.createComponent(ChiTietPhieuTrinhComponent);
    //     const app = fixture.componentInstance;

    //     // expect(app.title).toEqual('angular-unit-testing');
    // });
    // it(`phai so chan`, () => {
    //     const fixture = TestBed.createComponent(ChiTietPhieuTrinhComponent);
    //     const app = fixture.componentInstance;
    //     // expect(app.getNumber(1)).toEqual(false);
    //     // expect(app.getNumber(2)).toEqual(true);
    //     // expect(app.getNumber(0)).toEqual(null);
    // });

    // it('should render title', () => {
    //     const fixture = TestBed.createComponent(ChiTietPhieuTrinhComponent);
    //     fixture.detectChanges();
    //     const compiled = fixture.nativeElement as HTMLElement;
    //     // expect(compiled.querySelector('h1')?.textContent).toContain(
    //     //     'Hello, angular-unit-testing'
    //     // );
    // });
});
