package vn.gov.moit.service.dto.custom.request;

import vn.gov.moit.domain.enumeration.SyncActionType;

public class MessageQueue {
    private String nswCode;
    private SyncActionType syncActionType;

    public MessageQueue() {
    }

    public MessageQueue(String nswCode, SyncActionType syncActionType) {
        this.nswCode = nswCode;
        this.syncActionType = syncActionType;
    }

    public String getNswCode() {
        return nswCode;
    }

    public void setNswCode(String nswCode) {
        this.nswCode = nswCode;
    }

    public SyncActionType getSyncActionType() {
        return syncActionType;
    }

    public void setSyncActionType(SyncActionType syncActionType) {
        this.syncActionType = syncActionType;
    }
}
