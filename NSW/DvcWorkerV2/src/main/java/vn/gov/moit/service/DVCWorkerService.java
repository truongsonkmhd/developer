package vn.gov.moit.service;

import vn.gov.moit.constant.SyncActionType;
import vn.gov.moit.evenlop.common.response.Result;
import vn.gov.moit.service.dto.custom.response.DocumentSyncDvcDto;

public interface DVCWorkerService {

    Result syncToDvc(DocumentSyncDvcDto documentSyncDvcDto, SyncActionType syncActionType);

}
