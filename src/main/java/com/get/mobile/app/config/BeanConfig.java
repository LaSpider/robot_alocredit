package com.get.mobile.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {
    @Value("${cliente.url_base}")
    private String urlBase;
    @Value("${cliente.password}")
    private String password;
    @Value("${cliente.email}")
    private String userName;
    @Value("${cliente.loginButton}")
    private String button;
    @Value("${cliente.dniField}")
    private String dni;
    @Value("${cliente.confirmdni}")
    private String confirmDni;
    @Value("${cliente.usernameField}")
    private String emailField;
    @Value("${cliente.passwordField}")
    private String passwordField;
    @Bean
    public ConfigData configData() {
        return new ConfigData(urlBase, password, userName,
                button, dni, confirmDni,emailField,passwordField);
    }
}
