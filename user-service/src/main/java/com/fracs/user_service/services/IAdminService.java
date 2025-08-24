package com.fracs.user_service.services;

import java.util.UUID;

import vn.edu.fpt.model.requests.RegisterSalerRequest;
import vn.edu.fpt.model.responses.BaseResponse;

public interface IAdminService {
    BaseResponse registerSaler(RegisterSalerRequest registerSalerRequest);

    BaseResponse deactivateUser(UUID userId);

    BaseResponse activateUser(UUID userId);
}
