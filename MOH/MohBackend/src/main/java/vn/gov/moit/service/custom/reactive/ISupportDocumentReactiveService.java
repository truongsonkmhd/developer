package vn.gov.moit.service.custom.reactive;

import java.util.List;
import java.util.UUID;
import reactor.core.publisher.Flux;
import vn.gov.moit.service.dto.custom.response.reactive.SupportDocumentPdfReactiveResDto;

public interface ISupportDocumentReactiveService {
    Flux<SupportDocumentPdfReactiveResDto> getAllPdfSupportDocumentPdfByDocumentIds(List<UUID> documentIds);
}
