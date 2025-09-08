package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.UserDocumentSharedDTO;

import java.util.List;
import java.util.UUID;

public interface IUserDocumentSharedCustomService {

    List<UserDocumentSharedDTO> getAllByDocument(UUID documentId);
}
