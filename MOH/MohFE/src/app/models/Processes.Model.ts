import { IUserGroupModel } from './UserGroup.Model';

export interface IProcessesModel {
    id?: string;
    name?: string;
    code?: string;
    createdDate?: string;
    createdName?: string;
    modifiedDate?: string;
    modifiedName?: string;
    isDeleted?: boolean;
    loaiQuyTrinh?: string;
    deletedDate?: any;
    deletedName?: any;
    isActivated?: boolean;
    created?: any;
    modified?: any;
    deleted?: any;
    initStepStatus?: any;
    initNSWWithDrawStatus?: any;
    approveNSWWithDrawStatus?: any;
    initNSWEditStatus?: any;
    approveNSWEditStatus?: any;
    userGroupList?: IUserGroupModel[];
    recievePaidInfoNswStatus?: any;
}

export const LoaiQuyTrinh = {
    XULY: 'QuyTrinhXuLyHoSo',
    DIEUCHINH: 'QuyTrinhDieuChinhGiayPhep',
    THUHOI: 'QuyTrinhThuHoiGiayPhep',
};
