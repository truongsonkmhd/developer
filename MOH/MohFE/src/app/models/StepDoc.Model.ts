import { IUserModel } from './User.Model';
import { IUserGroupModel } from './UserGroup.Model';

export interface IStepDocModel {
    id: string;
    name: string;
    code: string;
    sttInProcess: number;
    isRefuseNswDoc: boolean;
    isRequestEditNswDoc: boolean;
    isReceiveNswDoc: boolean;
    isLicensingNswDoc: boolean;
    isEditLicenseNswDoc: boolean;
    isRetrieveLicenseNswDoc: boolean;
    isRefuseDoc: boolean;
    isGiveBackDoc: boolean;
    isAcceptDoc: boolean;
    isApproveDoc: boolean;
    isAssignmentDoc: boolean;
    isSignatureDoc: boolean;
    isConsultDoc: boolean;
    isPrepareLicenseDoc: any;
    isViewLicenseDoc: any;
    isHandleNswRequestEdit: any;
    signNameExportCVC04?: string;
    signDeligateExportCVC04?: string;
    signRankExportCVC04?: string;
    signUserIdExportCVC04?: string;
    statusRefuseNswDoc: string;
    statusRequestEditNswDoc: string;
    statusReceiveNswDoc: string;
    statusLicensingNswDoc: string;
    statusEditLicenseNswDoc: string;
    statusRetrieveLicenseNswDoc: string;
    statusRefuseDoc: string;
    statusGiveBackDoc: string;
    statusAcceptDoc: string;
    statusApproveDoc: string;
    statusAssignmentDoc: string;
    statusSignatureDoc: string;
    statusConsultDoc: string;
    statusPrepareLicenseDoc: string;
    statusViewLicenseDoc: string;
    deadlineTime: number;
    isProcessing: boolean;
    activeTime: any;
    completedTime: any;
    defaultUser: IUserModel;
    userGroup: IUserGroupModel;
    processDoc: any;
    userInStepDocs: any[];
    isRemedyRequestNswDoc: boolean,
    statusRemedyRequestNswDoc: string,
    statusIdRemedyRequestNswDoc: string,
    statusEditAsRemedyNswDoc: string,
    statusIdEditAsRemedyNswDoc: string
}
