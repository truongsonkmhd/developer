package vn.gov.moit.domain;

import java.util.List;

public interface HasDetailAttachment {
    default void addDetailAttachment(DocumentDetailAttachments attachment) {
        attachment.setOwnerId(getId());
        attachment.setOwnerType(getDocumentType());
    }

    default void addDetailAttachment(List<DocumentDetailAttachments> attachments) {
        if (attachments != null) {
            for (var att : attachments) {
                addDetailAttachment(att);
            }
        }
    }

    Long getId();
    String getDocumentType();
}
