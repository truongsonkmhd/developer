package vn.gov.moit.service.custom.documentDetail;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.documentDetail.AbstractDocumentDetail;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.documentDetail.IAbstractDocumentDetailRepository;
import vn.gov.moit.service.dto.custom.response.documentDetail.DocumentDetailDto;
import vn.gov.moit.service.mapper.DocumentMapper;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Service
public class DocumentDetailCustomService implements IDocumentDetailCustomService {

    DocumentRepository documentRepository;
    DocumentMapper documentMapper;

    ApplicationContext applicationContext;

    // map lưu thông tin tên bean tương ứng với từng loại thủ tục
    Map<String, String> Map_DocumentType__BeanName = Map.ofEntries(
        Map.entry("1.001422", "document01Repository"),
        Map.entry("1.008435", "document04Repository"),
        Map.entry("1.006424", "document03Repository"),
        Map.entry("1.001411", "document09Repository")
    );

    // map lưu thông tin bean tương ứng với từng loại thủ tục (tránh phải tìm bean trong context mỗi lần gọi)
    @NonFinal
    Map<String, IAbstractDocumentDetailRepository> MAP_DocumentType__Bean = new HashMap<>(); // key: mã thủ tục | value: bean tương ứng

    /**
     * lấy thông tin chi tiết của 1 hồ sơ (Document và các bản ghi chi tiết tương ứng (VD Document01, Document04, ...))
     * @param documentTypeCode      : mã loại thủ tục (documentTypeCode)
     * @param documentId            : id hồ sơ (documentId)
     * @return                      : thông tin chi tiết của hồ sơ (bao gồm Document và bản ghi chi tiết tương ứng(VD Document01, Document04, ...))
     */
    @Override
    @Transactional(readOnly = true)
    public DocumentDetailDto getDetail(String documentTypeCode, UUID documentId) {
        log.debug("getDetail(documentTypeCode: {}, documentId: {}): ", documentTypeCode, documentId);

        Document document =
            this.documentRepository.findById(documentId).orElseThrow(
                    () -> new RuntimeException("Document " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        AbstractDocumentDetail documentDetail;
        try {
            IAbstractDocumentDetailRepository bean;
            if (this.MAP_DocumentType__Bean.containsKey(documentTypeCode)) { // nếu đã từng tìm thấy bean rồi -> lấy từ trong map MAP_DocumentType__Bean
                bean = this.MAP_DocumentType__Bean.get(documentTypeCode);
            } else { // nếu là lần đầu tìm bean -> tìm trong ApplicationContext
                bean = this.applicationContext.getBean(
                        this.Map_DocumentType__BeanName.get(documentTypeCode),
                        IAbstractDocumentDetailRepository.class
                    );
                this.MAP_DocumentType__Bean.put(documentTypeCode, bean);
            }
            documentDetail = (AbstractDocumentDetail) bean
                .findOneByDocument_Id(documentId)
                .orElseThrow(
                    () ->
                        new RuntimeException("DocumentDetail " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
            documentDetail.setDocument(new Document().id(documentId));
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }

        return DocumentDetailDto.builder().documentDTO(documentMapper.toDto(document)).detailData(documentDetail).build();
    }

    /**
     * lấy thông tin bản ghi chi tiết của hồ sơ (VD: Document01, Document04, ...)
     * @param documentTypeCode      : mã loại thủ tục (documentTypeCode)
     * @param documentId            : id của hồ sơ (documentId)
     * @return                      : thông tin bản ghi chi tiết của hồ sơ (VD: Document01, Document04, ...)
     */
    @Override
    @Transactional(readOnly = true)
    public AbstractDocumentDetail getDocumentDetail(String documentTypeCode, UUID documentId) {
        try {
            IAbstractDocumentDetailRepository bean;
            if (this.MAP_DocumentType__Bean.containsKey(documentTypeCode)) { // nếu đã từng tìm thấy bean rồi -> lấy từ trong map MAP_DocumentType__Bean
                bean = this.MAP_DocumentType__Bean.get(documentTypeCode);
            } else { // nếu là lần đầu tìm bean -> tìm trong ApplicationContext
                bean = this.applicationContext.getBean(
                        this.Map_DocumentType__BeanName.get(documentTypeCode),
                        IAbstractDocumentDetailRepository.class
                    );
                this.MAP_DocumentType__Bean.put(documentTypeCode, bean);
            }
            return (AbstractDocumentDetail) bean
                .findOneByDocument_Id(documentId)
                .orElseThrow(
                    () ->
                        new RuntimeException("DocumentDetail " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
    //    @Override
    //    @Transactional(readOnly = true)
    //    public DocumentDetailDto saveDocument(DocumentDetailDto documentDetailDto){
    //        try {
    //            IAbstractDocumentDetailRepository bean;
    //
    //        }
    //    }

}
