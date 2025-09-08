package vn.gov.moit.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.GenerateNumberSendBCA;
import vn.gov.moit.repository.GenerateNumberSendBCARepository;

import java.time.Year;
import java.util.Optional;

@Component
public class GenerateNumberSendBCAUtil {

    private final GenerateNumberSendBCARepository generateNumberSendBCARepository;

    @Autowired
    public GenerateNumberSendBCAUtil(GenerateNumberSendBCARepository generateNumberSendBCARepository) {
        this.generateNumberSendBCARepository = generateNumberSendBCARepository;
    }

    @Transactional
    public synchronized String getNextNumber(String documentTypeCode) {
        int currentYear = Year.now().getValue(); // Năm hiện tại

        // Tìm bản ghi trong database dựa trên năm và mã loại tài liệu
        Optional<GenerateNumberSendBCA> generateNumberSendBCAOptional =
                generateNumberSendBCARepository.findByYearAndDocumentTypeCode(currentYear, documentTypeCode);

        GenerateNumberSendBCA generateNumberSendBCA;

        if (generateNumberSendBCAOptional.isPresent()) {
            generateNumberSendBCA = generateNumberSendBCAOptional.orElseThrow();
            generateNumberSendBCA.setCurrentNumber(generateNumberSendBCA.getCurrentNumber() + 1);
        } else {
            generateNumberSendBCA = new GenerateNumberSendBCA();
            generateNumberSendBCA.setYear(currentYear);
            generateNumberSendBCA.setDocumentTypeCode(documentTypeCode);
            generateNumberSendBCA.setCurrentNumber(1L);
        }

        generateNumberSendBCARepository.save(generateNumberSendBCA);

        return String.format("%03d", generateNumberSendBCA.getCurrentNumber());
    }
}
