import { SelectionModel } from '@angular/cdk/collections';
import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    EventEmitter,
    Input,
    Output,
    SimpleChanges,
} from '@angular/core';
import {
    UntypedFormGroup,
    FormBuilder,
    FormControl,
    FormsModule,
} from '@angular/forms';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDocumentModel, LoaiGiayToMuaBan } from 'app/models/Document.Model';
import { IDrugPrecursorModel } from 'app/models/DrugPrecursor.Model';
import { ILicenseModel } from 'app/models/Licenses.Model';
import { BlurFormatDateService } from 'app/services/blurFormatDate.service';
import { QuanLyHoSoService } from '../../quan-ly-ho-so.service';
import { MatSelectModule } from '@angular/material/select';
import { MatTooltipModule } from '@angular/material/tooltip';
import {
    MatCheckboxChange,
    MatCheckboxModule,
} from '@angular/material/checkbox';
import { PopupNhapMoTaComponent } from '../popup-nhap-mo-ta/popup-nhap-mo-ta.component';
import { MatDialog } from '@angular/material/dialog';

@Component({
    selector: 'app-giay-phep-xuat-khau',
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatDatepickerModule,
        MatNativeDateModule,
        MatSelectModule,
        MatTooltipModule,
        FormsModule,
        MatCheckboxModule,
    ],
    templateUrl: './giay-phep-xuat-khau.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class GiayPhepXuatKhauComponent extends BaseComponent {
    arrChangeFormat: any[] = [];
    giayPhepForm: UntypedFormGroup | undefined;
    drugPrecursorsList: IDrugPrecursorModel[] = [];
    selection = new SelectionModel<String>(true, []);
    @Input() borderGates: any[] = [];
    @Input('drugPrecursors') drugPrecursors: IDrugPrecursorModel[];
    @Input('vehicles') vehicles: any[];
    @Input('customFormalitys') customFormalitys: any[];
    @Input('license') license: ILicenseModel | undefined;
    @Input() document: IDocumentModel | undefined;
    @Input() title: string;
    @Output() saveDataEmit = new EventEmitter<any>();
    allVehicles: any[] = [];
    allBorderGates: any[] = [];
    allQuantityUnits: any[] = [];
    allCustomFormalitys: any[] = [];
    customFormalityStr: string = '';
    companyNameCtrl = '';
    constructor(
        private _formBuilder: FormBuilder,
        private _blurFormatDateService: BlurFormatDateService,
        private _quanLyHoSoService: QuanLyHoSoService,
        private _dialog: MatDialog
    ) {
        super();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {
        this.getAllVehicles();
        this.getAllBoderGates();
        this.getAllQuantityUnits();
        this.getAllCustomFormalitys();
        this.setValueForm();
    }
    setValueForm() {
        this.giayPhepForm = this._formBuilder.group({
            expiryDate: [this.license?.expiryDate],

            address: [this.document?.address],
            companyPhoneNumber: [this.document?.companyPhoneNumber],
            companyFax: [this.document?.companyFax],
            certBussinessRegistryNumber: [
                this.document?.certBussinessRegistryNumber,
            ],
            certBussinessRegistryIssuedBy: [
                this.document?.certBussinessRegistryIssuedBy,
            ],
            certBussinessRegistryIssuedDateDay: [
                this.document?.certBussinessRegistryIssuedDate
                    ? new Date(
                          this.document?.certBussinessRegistryIssuedDate
                      ).getDate()
                    : '',
            ],
            certBussinessRegistryIssuedDateMonth: [
                this.document?.certBussinessRegistryIssuedDate
                    ? new Date(
                          this.document?.certBussinessRegistryIssuedDate
                      ).getMonth() + 1
                    : '',
            ],
            certBussinessRegistryIssuedDateYear: [
                this.document?.certBussinessRegistryIssuedDate
                    ? new Date(
                          this.document?.certBussinessRegistryIssuedDate
                      ).getFullYear()
                    : '',
            ],
            contractNumber: [this.document?.contractNumber],
            purpose: [this.license?.purpose ?? this.document.purpose],
            imExportStartDate: [this.license?.imExportStartDate],
            imExportEndDate: [this.license?.imExportEndDate],
            transportationInfo: [this.license?.transportationInfo],
            imExportNumberOfTimes: [
                this.license?.imExportNumberOfTimes ??
                    this.document?.imExportNumberOfTimes,
            ],
            contractSignedDate: [null],
            vehicles: [
                this.vehicles
                    ? this.vehicles.map((vehicle) => vehicle.code)
                    : [],
            ],
            customFormalitys: [
                this.customFormalitys
                    ? this.customFormalitys.map(
                          (customFormality) => customFormality.code
                      )
                    : [],
            ],
            borderGates: [
                this.borderGates
                    ? this.borderGates.map((borderGate) => borderGate.code)
                    : [],
            ],
        });
        this.companyNameCtrl = this.document?.companyName;
        this.customFormalityStr = this.customFormalitys
            .map((item) => item.name)
            .join(', ');
    }
    getAllVehicles() {
        this._quanLyHoSoService.getAllVehicles().subscribe((response) => {
            if (response.status) {
                this.allVehicles = response.data;
            }
            this.changeDetectorRef.markForCheck();
        });
    }
    getAllBoderGates() {
        this._quanLyHoSoService.getAllBoderGates().subscribe((response) => {
            if (response.status) {
                this.allBorderGates = response.data;
            }
            this.changeDetectorRef.markForCheck();
        });
    }
    getAllQuantityUnits() {
        this._quanLyHoSoService.getAllQuantityUnits().subscribe((response) => {
            if (response.status) {
                this.allQuantityUnits = response.data;
            }
            this.changeDetectorRef.markForCheck();
        });
    }
    getAllCustomFormalitys() {
        this._quanLyHoSoService
            .getAllCustomFormalitys()
            .subscribe((response) => {
                if (response.status) {
                    this.allCustomFormalitys = response.data;
                }
                this.changeDetectorRef.markForCheck();
            });
    }

    ngOnChanges(changes: SimpleChanges) {
        this.toggleDrugPrecursors();
        if (
            !this.license ||
            (changes['license'] && changes['license']?.firstChange)
        ) {
            this.license = changes['license']?.currentValue;
            this.setValueForm();
        } else {
            this.setValueForm();
        }
    }

    toggleDrugPrecursors() {
        this.selection.clear();
        this.drugPrecursors.forEach((ele) => {
            this.selection.toggle(ele.id);
        });

        this.changeDetectorRef.markForCheck();
    }
    blurDate(event, formGroup, formCtrlName, arrStringFormat) {
        this._blurFormatDateService.blurFormatDate(
            event,
            this[formGroup],
            formCtrlName,
            this[arrStringFormat]
        );
        this.blurAll();
    }
    blurAll() {
        const selectedBorderGateValues =
            this.giayPhepForm.get('borderGates')?.value;

        let selectedBorderGates = [];
        if (Array.isArray(selectedBorderGateValues)) {
            selectedBorderGates = this.allBorderGates.filter((gate) =>
                selectedBorderGateValues.includes(gate.code)
            );
        }

        const selectedVehicleValues = this.giayPhepForm.get('vehicles')?.value;

        let selectedVehicles = [];
        if (Array.isArray(selectedVehicleValues)) {
            selectedVehicles = this.allVehicles.filter((vehicle) =>
                selectedVehicleValues.includes(vehicle.code)
            );
        }

        const selectedCustomFormalityss =
            this.giayPhepForm.get('customFormalitys')?.value;

        let selecteCustomFormalitys = [];
        if (Array.isArray(selectedCustomFormalityss)) {
            selecteCustomFormalitys = this.allCustomFormalitys.filter(
                (customFormality) =>
                    selectedCustomFormalityss.includes(customFormality.code)
            );
        }

        this.customFormalityStr = selecteCustomFormalitys
            .map((item) => item.name)
            .join(', ');

        const selectedDrugs = this.saveSelectedDrugPrecursors();

        let _obj = {
            expiryDate:
                this.giayPhepForm.get('expiryDate')?.value ||
                this.license?.expiryDate,
            soKyHieu: this.license?.licenseNumber,
            companyName: this.companyNameCtrl,
            address: this.giayPhepForm.get('address')?.value,
            companyPhoneNumber:
                this.giayPhepForm.get('companyPhoneNumber')?.value,
            companyFax: this.giayPhepForm.get('companyFax')?.value,
            certBussinessRegistryNumber: this.giayPhepForm.get(
                'certBussinessRegistryNumber'
            )?.value,
            certBussinessRegistryIssuedBy: this.giayPhepForm.get(
                'certBussinessRegistryIssuedBy'
            )?.value,
            certBussinessRegistryIssuedDateDay: this.giayPhepForm.get(
                'certBussinessRegistryIssuedDateDay'
            )?.value,
            certBussinessRegistryIssuedDateMonth: this.giayPhepForm.get(
                'certBussinessRegistryIssuedDateMonth'
            )?.value,
            certBussinessRegistryIssuedDateYear: this.giayPhepForm.get(
                'certBussinessRegistryIssuedDateYear'
            )?.value,
            contractNumber: this.giayPhepForm.get('contractNumber')?.value,
            contractSignedDate:
                this.giayPhepForm.get('contractSignedDate')?.value,
            purpose:
                this.giayPhepForm.get('purpose')?.value ||
                this.license?.purpose,
            imExportStartDate:
                this.giayPhepForm.get('imExportStartDate')?.value ||
                this.license?.imExportStartDate,
            imExportEndDate:
                this.giayPhepForm.get('imExportEndDate')?.value ||
                this.license?.imExportEndDate,
            imExportNumberOfTimes:
                this.giayPhepForm.get('imExportNumberOfTimes')?.value ||
                this.license?.imExportNumberOfTimes,
            vehicles: selectedVehicles,
            transportationInfo:
                this.giayPhepForm.get('transportationInfo')?.value,
            borderGates: selectedBorderGates,
            customFormalitys: selecteCustomFormalitys,
            drugPrecursorsList: selectedDrugs.map((drug) => ({
                id: drug.id,
                traceName: drug.traceName,
                englishName: drug.englishName,
                casCode: drug.casCode,
                formulaChemical: drug.formulaChemical,
                concentration: drug.concentration,
                concentrationMax: drug.concentrationMax,
                concentrationMin: drug.concentrationMin,
                quantityUnitName: drug.quantityUnitName,
                quantity: drug.quantity,
                customQuantity: drug.customQuantity,
                describe: drug.describe,
                hsCode: drug.hsCode,
                hsCodeMix: drug.hsCodeMix,
                iupacName: drug.iupacName,
                loaiGiayToMuaBan: drug.loaiGiayToMuaBan,
                originCountryCode: drug.originCountryCode,
                originCountryName: drug.originCountryName,
                quantityUnitCode: this.getCodeDrugPrecursorsByName(
                    drug.quantityUnitName
                ),
                remainingQuantity: drug.remainingQuantity,
                soHuuLoaiGiayToMuaBan: drug.soHuuLoaiGiayToMuaBan,
                stastus: drug.stastus,
                stt: drug.stt,
                vietNameseName: drug.vietNameseName,
                code: drug.code,
                contractCompanyName: drug.contractCompanyName,
                contractNumber: drug.contractNumber,
                contractSignedDate: drug.contractSignedDate,
                document: drug.document,
                name: drug.name,
                originCountry: drug.originCountry,
                quantityUnit: drug.quantityUnit,
            })),
        };
        this.saveDataEmit.emit(_obj);
    }

    onQuantityUnitChange(element: any, value: string) {
        element.quantityUnitName = value;
        this.blurAll();
    }
    preventNegative(event: KeyboardEvent): void {
        const currentValue = (event.target as HTMLInputElement).value;

        if (
            (event.key < '0' || event.key > '9') &&
            event.key !== 'Backspace' &&
            event.key !== 'Delete' &&
            event.key !== 'Tab' &&
            event.key !== 'ArrowLeft' &&
            event.key !== 'ArrowRight' &&
            event.key !== '.'
        ) {
            let valuesArr = currentValue.split(";");
            let valueCheck = valuesArr[valuesArr.length - 1];
            if (event.key === '-') {
                if (
                    valueCheck.includes('-') ||
                    valueCheck.length === 0 ||
                    valueCheck[valueCheck.length - 1] === '-'
                ) {
                    event.preventDefault();
                }
            } else if (event.key === ';'){
                if (
                    valueCheck.includes(';') ||
                    valueCheck.length === 0 ||
                    valueCheck[valueCheck.length - 1] === ';'
                ) {
                    event.preventDefault();
                }
            } else {
                event.preventDefault();
            }
        }
    }

    preventNegativeQuantity(event: KeyboardEvent): void {
        const currentValue = (event.target as HTMLInputElement).value;

        if (
            (event.key < '0' || event.key > '9') &&
            event.key !== 'Backspace' &&
            event.key !== 'Delete' &&
            event.key !== 'Tab' &&
            event.key !== 'ArrowLeft' &&
            event.key !== 'ArrowRight' &&
            event.key !== '.'
        ) {
            event.preventDefault();
        }
    }

    getCodeDrugPrecursorsByName(name: string): string | undefined {
        const unit = this.allQuantityUnits.find((unit) => unit.name === name);
        return unit ? unit.code : undefined;
    }

    handleToggleSelection(event: MouseEvent, element: any): void {
        const isCurrentlySelected = this.selection.isSelected(element.id);

        if (isCurrentlySelected && this.selection.selected.length === 1) {
            this._toast.error('Phải có ít nhất 1 tiền chất');
            event.preventDefault();
            return;
        }

        this.selection.toggle(element.id);
        this.blurAll();
    }

    saveSelectedDrugPrecursors(): any[] {
        return this.drugPrecursors.filter((drug) =>
            this.selection.isSelected(drug.id)
        );
    }
    clickToEditDescribe(index: number, value) {
        const dialogRef = this._dialog.open(PopupNhapMoTaComponent, {
            width: '40vw',
            data: value,
        });
        dialogRef.afterClosed().subscribe((result) => {
            if (result) {
                this.drugPrecursors[index].describe = result;
                this.blurAll();
            }
        });
    }
}
