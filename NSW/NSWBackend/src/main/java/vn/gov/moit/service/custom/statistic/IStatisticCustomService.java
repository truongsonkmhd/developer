package vn.gov.moit.service.custom.statistic;

import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.gov.moit.service.dto.custom.request.search.DocumentStatisticDTO;
import vn.gov.moit.service.dto.custom.request.statistic.DrugPrecursorStatisticSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;

import java.io.IOException;
import java.util.concurrent.ExecutionException;

@Service
public interface IStatisticCustomService {

    IResponseMessage statistic(DocumentStatisticDTO documentStatisticDTO, Pageable pageable);

    // export file báo cáo \\
    FileCustomDto exportFileStatisticTienChatCongNghiep(DrugPrecursorStatisticSearchDto drugPrecursorStatisticSearchDto) throws IOException, ExecutionException, InterruptedException;
}
