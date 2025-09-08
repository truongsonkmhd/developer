import { IProcessesModel } from './Processes.Model';

export interface IDocumentTypeModel {
    id?: string;
    name?: string;
    code?: string;
    processName?: string;
    processCode?: string;
    createdDate?: any;
    createdName?: any;
    modifiedDate?: any;
    modifiedName?: any;
    isDeleted?: any;
    deletedDate?: any;
    deletedName?: any;
    isActivated?: boolean;
    created?: any;
    documentProcessingTime?: string;
    modified?: any;
    deleted?: any;
    process?: IProcessesModel;
    retrieveLicenseProcess?: IProcessesModel;
    editLicenseProcess?: IProcessesModel;
}
