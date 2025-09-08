package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.StepInProcessDTO;

import java.util.List;
import java.util.UUID;

public interface IStepInProcessCustomService {
    public List<StepInProcessDTO> getAllByProcess(UUID processId);
}
