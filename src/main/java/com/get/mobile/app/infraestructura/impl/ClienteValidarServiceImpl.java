package com.get.mobile.app.infraestructura.impl;

import com.get.mobile.app.config.ConfigData;
import com.get.mobile.app.domain.request.ClienteValidacionRequest;
import com.get.mobile.app.domain.response.ValidacionResponse;
import com.get.mobile.app.infraestructura.service.ClienteValidarService;
import lombok.RequiredArgsConstructor;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service(value = "clienteValidarService")
@RequiredArgsConstructor
public class ClienteValidarServiceImpl implements ClienteValidarService {
    private static final Logger logger = LoggerFactory.getLogger(ClienteValidarServiceImpl.class);
    private final ConfigData configData; // Inyectado por tu framework

    // Constructor

    @Override
    public ValidacionResponse validar(ClienteValidacionRequest data) {
        long inicio = System.currentTimeMillis();
        //WebDriverManager.chromedriver().setup(); // No usar en Docker. El driver debe estar en la imagen.
        System.setProperty("webdriver.chrome.driver", "/usr/local/bin/chromedriver");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080"); // Especificar un tamaño de ventana es buena práctica

        WebDriver driver = null;
        Path userDataDir = null;
        try {
            // Crear un directorio temporal para el perfil de usuario
            userDataDir = Files.createTempDirectory("chrome-profile-"+ UUID.randomUUID());

            options.addArguments("--user-data-dir=" + userDataDir.toAbsolutePath().toString());
            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15)); // Aumentar un poco el tiempo de espera puede ayudar

            // Lógica refactorizada en métodos privados
            realizarLogin(driver, wait);
            navegarANuevoCliente(driver, wait);
            completarFormularioCliente(driver, wait, data);

            return verificarResultado(driver);

        } catch (TimeoutException | NoSuchElementException e) {
            logger.error("Error de Selenium: No se pudo encontrar un elemento o el tiempo de espera expiró.", e);

            return crearRespuestaDeError("Error : " + e.getLocalizedMessage(), "200");
        } catch (Exception e) {
            logger.error("Error inesperado durante la validación.", e);
            return crearRespuestaDeError("Error inesperado en el servidor: " + e.getMessage(), "500");
        } finally {
            if (driver != null) {
                driver.quit();
            }
            // Limpiar el directorio temporal del perfil
            if (userDataDir != null) {
                try {
                    Files.walk(userDataDir)
                            .sorted(Comparator.reverseOrder())
                            .forEach(path -> {
                                try {
                                    Files.delete(path);
                                } catch (IOException e) {
                                    logger.error("No se pudo eliminar el path del perfil temporal: {}", path, e);
                                }
                            });
                } catch (IOException e) {
                    logger.error("No se pudo limpiar el directorio del perfil temporal: {}", userDataDir, e);
                }
            }
            long fin = System.currentTimeMillis();
            logger.info("Tiempo total de validación: {} segundos", (fin - inicio) / 1000.0);
        }
    }

    // --- Métodos de ayuda refactorizados ---

    private void realizarLogin(WebDriver driver, WebDriverWait wait) {
        driver.get(configData.getUrlBase());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(configData.getEmailField())));
        driver.findElement(By.id(configData.getEmailField())).sendKeys(configData.getUserName());
        driver.findElement(By.id(configData.getPasswordField())).sendKeys(configData.getPassword());
        driver.findElement(By.id(configData.getButton())).click();
    }

    private void navegarANuevoCliente(WebDriver driver, WebDriverWait wait) {
        WebElement linkNuevo = wait.until(ExpectedConditions.visibilityOfElementLocated(By.partialLinkText("Nuevo")));
        linkNuevo.click();
    }

    private void completarFormularioCliente(WebDriver driver,
                                            WebDriverWait wait, ClienteValidacionRequest data) throws  TimeoutException {
        // Formulario parte 1: DNI y términos
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(configData.getDni())));
        driver.findElement(By.id(configData.getDni())).sendKeys(data.getDniCliente());
        driver.findElement(By.id(configData.getConfirmDni())).sendKeys(data.getDniCliente());
        clickIfnotSelected(driver, By.id("terms"));
        clickIfnotSelected(driver, By.id("riesgo"));
        driver.findElement(By.id("submit_buttom")).click();

        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name1")));
        }catch(TimeoutException tm){
            List<WebElement> modals = driver.findElements(By.className("modal"));
            if (!modals.isEmpty() && modals.get(0).isDisplayed()) {
                WebElement modal = modals.get(0);
                WebElement body = modal.findElement(By.className("modal-body"));
                String mensaje = body.getText();

                throw  new TimeoutException(mensaje);


            }
            throw  new TimeoutException("Este usuario ya tiene un estudio y fue rechazado");


        }
        driver.findElement(By.id("name1")).sendKeys(data.getPrimerNombre());
        driver.findElement(By.id("name2")).sendKeys(data.getSegundoNombre());
        driver.findElement(By.id("lastname1")).sendKeys(data.getPrimerApellido());
        driver.findElement(By.id("lastname2")).sendKeys(data.getSegundoApellido());
        driver.findElement(By.id("birthday")).sendKeys(data.getFechaNacimiento());
        driver.findElement(By.id("phone1")).sendKeys(data.getTelefono());
        driver.findElement(By.id("email")).sendKeys(data.getCorreoElectronico());

        new Select(driver.findElement(By.id("jobTypeCode"))).selectByIndex(4);
        new Select(driver.findElement(By.id("departamentReference"))).selectByIndex(3);
        new Select(driver.findElement(By.id("countryCode"))).selectByIndex(2);
        new Select(driver.findElement(By.id("cityCode"))).selectByIndex(2);

        if ("Femenino".equalsIgnoreCase(data.getGenero())) {
            driver.findElement(By.cssSelector("label[for='radiofemenino']")).click();
        } else {
            driver.findElement(By.cssSelector("label[for='radiomasculino']")).click();
        }

        // Manejo del botón con spinner
        By continuarBtnLocator = By.id("kt_modal_warning_birthday_continue");
        WebElement boton = wait.until(ExpectedConditions.elementToBeClickable(continuarBtnLocator));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#kt_modal_warning_birthday_continue .indicator-progress")));
        boton.click();
    }

    private ValidacionResponse verificarResultado(WebDriver driver) {
        // La espera aquí es crucial. Esperamos a que la página de resultado cargue algún elemento.
        // Asumo que "selectedDevice" aparece en la página de éxito.
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.presenceOfElementLocated(By.id("selectedDevice")));

            // La presencia del elemento indica éxito
            return new ValidacionResponse(true, "Cliente aprobado", "200");

        } catch (TimeoutException e) {
            // Si el elemento no aparece después de la espera, asumimos que no fue aprobado.
            logger.warn("El cliente no fue aprobado");
            return new ValidacionResponse(false, "Cliente No aprobado", "200");
        }
    }

    private void clickIfnotSelected(WebDriver driver, By by) {
        WebElement element = driver.findElement(by);
        if (!element.isSelected()) {
            element.click();
        }
    }

    private ValidacionResponse crearRespuestaDeError(String message, String error) {
        ValidacionResponse response = new ValidacionResponse();
        response.setValidacion(false);
        response.setMessage(message);
        response.setError(error);
        return response;
    }
}
