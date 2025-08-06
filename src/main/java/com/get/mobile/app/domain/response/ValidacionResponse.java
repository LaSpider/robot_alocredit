package com.get.mobile.app.domain.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class ValidacionResponse {
    private boolean validacion;
    private String error;
    private String message;
}
