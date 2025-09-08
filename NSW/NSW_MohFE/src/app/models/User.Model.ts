import { IChucDanhModel } from './ChucDanh.Model';
import { IStepInProcessModel } from './StepInProcess.Model';
import { IUserGroupModel } from './UserGroup.Model';

export interface IUserModel {
    id?: string;
    userName?: string;
    password?: string;
    fullName?: string;
    email?: string;
    phoneNumber?: string;
    avatar?: any;
    organizationName?: any;
    organizationCode?: any;
    createdDate?: any;
    createdName?: any;
    modifiedDate?: any;
    modifiedName?: any;
    isDeleted?: boolean;
    deletedDate?: any;
    deletedName?: any;
    isActivated?: boolean;
    refreshToken?: string;
    refreshTokenExpirationTime?: string;
    role?: any;
    organization?: any;
    userGroups?: IUserGroupModel[];
    steps?: any[];
    stepInProcesses?: IStepInProcessModel[];
    stepDocs?: any[];
    roles?: any[];
    rank?: IChucDanhModel;
}

export const RoleUser = {
    USER: 'NORMAL_USER',
    ADMIN_PROCESS: 'ADMIN_PROCESS',
    ADMIN_SYSTEM: 'ADMIN_SYSTEM',
    SHARE_DATA: 'SHARE_DATA',
};
