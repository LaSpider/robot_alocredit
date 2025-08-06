package com.get.mobile.app.config;

import lombok.AllArgsConstructor;
import lombok.Data;



@Data
@AllArgsConstructor

public class ConfigData {
    private String urlBase;
    private String password;
    private String userName;
    private String button;
    private String dni;
    private String confirmDni;
    private String emailField;
    private String passwordField;


}
