import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    EventEmitter,
    Input,
    Output,
    SimpleChanges,
} from '@angular/core';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import {
    HinhThucValue,
    IDocumentModel,
    LoaiGiayToMuaBan,
} from 'app/models/Document.Model';
import { ILicenseModel } from 'app/models/Licenses.Model';

@Component({
    selector: 'app-phu-luc-cap-giay-phep',
    standalone: true,
    imports: [CommonModule, ShareModule, MatTooltipModule],
    templateUrl: './phu-luc-cap-giay-phep.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PhuLucCapGiayPhepComponent extends BaseComponent {
    hinhThucValue = HinhThucValue;
    loaiGiayTo = LoaiGiayToMuaBan;
    @Input() borderGates: any[] = [];
    @Input() drugPrecursors: any[] = [];
    @Input('vehicles') vehicles: any[];
    @Input('oldValueStringDocumentCustomFormality')
    oldValueStringDocumentCustomFormality: string = '';
    @Input('newValueStringDocumentCustomFormality')
    newValueStringDocumentCustomFormality: string = '';
    @Input() license: ILicenseModel | undefined;
    @Input() hightLightKey: any = {};
    @Input() _changeInfoLicense: any[] = [];
    @Input() changeAllFors: any[] = [];
    @Input() _changeInfoLicenseName: any[] = [];
    @Input() drugPrecursorChanges: any[] = [];
    @Input() document: IDocumentModel | undefined;
    @Input() isViewButtonXemGiayPhepGoc: boolean = false;
    @Input() isViewBorberGate: boolean = false;
    @Input() isViewVehicle: boolean = false;
    @Input() isViewCustomFormality: boolean = false;
    @Input('customFormalitys') customFormalitys: any[];
    @Output() saveDataEmit = new EventEmitter<any>();
    oldValueString = '';
    newValueString = '';
    oldValueStringVehicle = '';
    newValueStringVehicle = '';
    newDrugPrecursors: any[] = [];
    constructor() {
        super();
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {}
    blurAll() {
        this.saveDataEmit.emit(true);
    }
    ngOnChanges(changes: SimpleChanges) {
        if (changes.isViewButtonXemGiayPhepGoc) {
            this.changeDetectorRef.markForCheck();
        }

        if (this._changeInfoLicense && this._changeInfoLicense.length > 0) {
            this.splitDrugPrecursors();
        }
    }

    getFieldValue(fieldName: string): string {
        const changeInfo = this._changeInfoLicense.find(
            (change) => change.fieldName === fieldName
        );

        if (changeInfo) {
            return this.isViewButtonXemGiayPhepGoc
                ? changeInfo?.newValue
                : changeInfo?.oldValue;
        }

        return this.document?.[fieldName];
    }
    getFieldValueLicense(fieldName: string): string {
        const changeInfo = this._changeInfoLicense.find(
            (change) => change.fieldName === fieldName
        );

        if (changeInfo) {
            return this.isViewButtonXemGiayPhepGoc
                ? changeInfo?.newValue
                : changeInfo?.oldValue;
        }

        return this.license?.[fieldName];
    }

    getFieldValueDrugPrecursors(fieldName: string, element: any): string {
        const isInNewDrugPrecursors = this.newDrugPrecursors.some(
            (drugPrecursor) => drugPrecursor === element
        );

        if (isInNewDrugPrecursors) {
            const changeInfo = this._changeInfoLicense.find(
                (change) => change.fieldName === fieldName
            );

            if (changeInfo) {
                return this.isViewButtonXemGiayPhepGoc
                    ? changeInfo?.newValue
                    : changeInfo?.oldValue;
            }
        }

        return element?.[fieldName];
    }

    splitDrugPrecursors() {
        this.newDrugPrecursors = this.drugPrecursorChanges.map(item => {
            const filteredItem = {};
            for (const key in item) {
                if (key != 'isEdit' && item[key].newValue !== '') {
                    filteredItem[key] = item[key].newValue;
                }
            }
            return filteredItem;
        }).filter(item => Object.keys(item).length > 0);

        if (this.newDrugPrecursors.length === 0) {
            this.newDrugPrecursors = this.drugPrecursors;
        }
    }    

    getFieldValueDocumentCustomFormality(): string {
        if (
            this._changeInfoLicenseName.includes(
                'documentCustomFormalityDTOList'
            )
        ) {
            return this.isViewButtonXemGiayPhepGoc
                ? this.newValueStringDocumentCustomFormality
                : this.oldValueStringDocumentCustomFormality;
        }
        return this.customFormalitys?.map((item) => item.name).join(', ');
    }

    shouldHighlightCustomFormality(): boolean {
        return this._changeInfoLicenseName?.includes(
            'documentCustomFormalityDTOList'
        );
    }

    isFieldChanged(fieldName: string, element: any): boolean {
        const value = element[fieldName];
        const casCode = element['casCode'];

        const matchingChange = this.drugPrecursorChanges.find((change: any) => {
            const isCasCodeMatch = change.casCode?.oldValue === casCode;

            return isCasCodeMatch;
        });

        if (!matchingChange) {
            return false;
        }
        const fieldChange = matchingChange[fieldName];
        if (fieldChange) {
            const comparisonValue = this.isViewButtonXemGiayPhepGoc
                ? fieldChange.newValue
                : fieldChange.oldValue;
            const isFieldChanged =
                value === comparisonValue &&
                fieldChange.oldValue !== fieldChange.newValue;
            return isFieldChanged;
        } else {
            return false;
        }
    }

    // isFieldChanged(fieldName: string, element: any): boolean {
        
    //     const value = element[fieldName];
    //     const casCode = element['casCode'];
    
    //     const matchingChange = this.drugPrecursorChanges.find((change: any) => {
    //         const isCasCodeMatch = change.casCode?.oldValue === casCode;

    //         return isCasCodeMatch;
    //     });
    
    //     if (!matchingChange) {
    //         return false;
    //     }
    //     const fieldChange = matchingChange[fieldName];
    //     console.log(fieldChange);
        
    //     if (fieldChange) {
    //         const isFieldChanged = fieldChange.oldValue === value && fieldChange.oldValue !== fieldChange.newValue;
    //         return isFieldChanged;
    //     } else {
    //         return false;
    //     }
    // }

    isFieldHighlighted(fieldName: string): boolean {
        return this._changeInfoLicenseName.includes(fieldName);
    }
    getFieldValueBordergate(): string {
        this.oldValueString = '';
        this.newValueString = '';
        this.changeAllFors.forEach((change) => {
            if (change.fieldName === 'borderGateLists_name') {
                if (change.oldValue) {
                    this.oldValueString += change.oldValue + ', ';
                }
                if (change.newValue) {
                    this.newValueString += change.newValue + ', ';
                }
            }
        });

        this.oldValueString = this.oldValueString.trim();
        if (this.oldValueString.endsWith(',')) {
            this.oldValueString = this.oldValueString.slice(0, -1);
        }

        this.newValueString = this.newValueString.trim();
        if (this.newValueString.endsWith(',')) {
            this.newValueString = this.newValueString.slice(0, -1);
        }
        if (
            this._changeInfoLicenseName.includes('borderGateLists') &&
            this.isViewBorberGate
        ) {
            return this.isViewButtonXemGiayPhepGoc
                ? this.newValueString || ''
                : this.oldValueString || '';
        } else {
            return this.borderGates.map((item) => item?.name).join(', ') || '';
        }
    }

    getFieldValueVehicle(): string {
        this.oldValueStringVehicle = '';
        this.newValueStringVehicle = '';
        this.changeAllFors.forEach((change) => {
            if (change.fieldName === 'documentVehicleDTOList_name') {
                if (change.oldValue) {
                    this.oldValueStringVehicle += change.oldValue + ', ';
                }
                if (change.newValue) {
                    this.newValueStringVehicle += change.newValue + ', ';
                }
            }
        });

        this.oldValueStringVehicle = this.oldValueStringVehicle.trim();
        if (this.oldValueStringVehicle.endsWith(',')) {
            this.oldValueStringVehicle = this.oldValueStringVehicle.slice(
                0,
                -1
            );
        }

        this.newValueStringVehicle = this.newValueStringVehicle.trim();
        if (this.newValueStringVehicle.endsWith(',')) {
            this.newValueStringVehicle = this.newValueStringVehicle.slice(
                0,
                -1
            );
        }
        if (
            this._changeInfoLicenseName.includes('documentVehicleDTOList') &&
            this.isViewVehicle
        ) {
            return this.isViewButtonXemGiayPhepGoc
                ? this.newValueStringVehicle || ''
                : this.oldValueStringVehicle || '';
        } else {
            return this.vehicles.map((item) => item?.name).join(', ');
        }
    }
}
