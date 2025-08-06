package com.get.mobile.app.infraestructura.api;

import com.get.mobile.app.domain.request.ClienteValidacionRequest;
import com.get.mobile.app.domain.response.ValidacionResponse;
import com.get.mobile.app.infraestructura.service.ClienteValidarService;
import com.get.mobile.app.transvesal.util.ParameterUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.util.MimeTypeUtils.APPLICATION_JSON_VALUE;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/gets/creditos")
public class ClienteValidacionController {
    private ParameterUtil parameterUtil;
    private final ClienteValidarService clienteValidarService;

    @PostMapping(value = "/validar",produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<ValidacionResponse>
            consultarEstadoCliente(@RequestBody ClienteValidacionRequest request){
        ValidacionResponse validar = clienteValidarService.validar(request);
        return  ResponseEntity.ok(validar);
    }
    @GetMapping(value = "/test",produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String,Object>> test(){
        Map<String,Object> map = new HashMap<>();
        map.put("mensaje","test");
        String value = parameterUtil.getParameter("/dev/constituciones/URL_DB");
        map.put("mensaje",value);
        return ResponseEntity.ok(map);
    }
}
