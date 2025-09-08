package vn.gov.moit.service.custom.search;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface ISearchCustomService {

    <T, E> PageResponseMessage simpleSearch(Class<T> tclass, Object objectSearch, boolean isSearchAll, List<String> fieldsSearchAnd, Class<E> eclass , Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
}
