package com.get.mobile.app.infraestructura.service;


import com.get.mobile.app.domain.request.ClienteValidacionRequest;
import com.get.mobile.app.domain.response.ValidacionResponse;

public interface ClienteValidarService {
    ValidacionResponse validar(ClienteValidacionRequest data);
}
