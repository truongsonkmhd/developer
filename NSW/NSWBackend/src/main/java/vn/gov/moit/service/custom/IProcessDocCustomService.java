package vn.gov.moit.service.custom;

import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.service.dto.ProcessDocDTO;

import java.util.UUID;

public interface IProcessDocCustomService {
    ProcessDocDTO getCurrentProcessDocByDocumentAndLoaiQuyTrinh(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinh);
}
