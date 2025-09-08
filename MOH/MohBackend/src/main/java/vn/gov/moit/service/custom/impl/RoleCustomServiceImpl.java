package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.Role;
import vn.gov.moit.repository.RoleRepository;
import vn.gov.moit.service.custom.IRoleCustomService;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.dto.RoleDTO;
import vn.gov.moit.service.dto.custom.request.search.RoleSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.mapper.RoleMapper;

import java.util.List;
import java.util.concurrent.ExecutionException;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class RoleCustomServiceImpl implements IRoleCustomService {

    RoleRepository roleRepository;
    RoleMapper roleMapper;

    ISearchCustomService searchCustomService;

    @Override
    @Transactional(readOnly = true)
    public List<RoleDTO> getAll() {
        log.debug("getAll(): ");
        return this.roleMapper.toDto(this.roleRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(RoleSearchDto roleSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(roleSearchDto: {}, pageable: {}, explainFields: {}): ", roleSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(Role.class, roleSearchDto,
            false, null, RoleDTO.class, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAll(RoleSearchDto roleSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("searchAll(roleSearchDto: {}, pageable: {}, explainFields: {}): ", roleSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(Role.class, roleSearchDto,
            true, null, RoleDTO.class, pageable, explainFields);
    }
}
