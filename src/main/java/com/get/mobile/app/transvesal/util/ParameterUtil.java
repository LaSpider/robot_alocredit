package com.get.mobile.app.transvesal.util;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.GetParameterRequest;
import software.amazon.awssdk.services.ssm.model.GetParameterResponse;


@Component
@Log4j2
@AllArgsConstructor
public class ParameterUtil {


    private  final SsmClient ssmClient;

    public String getParameter(final String parameterName) {
        try {
            final GetParameterRequest request = GetParameterRequest.builder()
                    .name(parameterName)
                    .withDecryption(true)
                    .build();
            final GetParameterResponse response = ssmClient.getParameter(request);
            return response.parameter().value();
        } catch (Exception ex) {
            //log.error(format(ERROR_GENERAL_MSG, "ParameterUtil", "getParameter", ex.getMessage()), ex);
            throw new RuntimeException(ex.getMessage(), ex);
        }
    }
}