package com.get.mobile.app;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class LoginExample {
    public static void main(String[] args) {
        // Asegúrate de tener el driver de Chrome en tu PATH, o indicar su ubicación


        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");          // Nuevo modo headless de Chrome
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        long inicio=System.currentTimeMillis();
        try {
            // 1. Navegar a la URL
            driver.get("https://estudios.alocredit.co");

            // 2. Esperar que se cargue el formulario (ajusta el selector)
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email")));

            // 3. Encontrar campos y botones
            WebElement userField = driver.findElement(By.id("email"));
            WebElement passField = driver.findElement(By.id("password"));
            WebElement loginBtn   = driver.findElement(By.id("sign_in_submit"));

            // 4. Completar datos
            userField.sendKeys("ventas.credishopibague@gmail.com");
            passField.sendKeys("Cescode1");

            // 5. Enviar formulario
            loginBtn.click();

            // 6. Esperar respuesta del portal (por ejemplo, presencia de un elemento que confirme el login)
           WebElement link= wait.until(ExpectedConditions.visibilityOfElementLocated(By.partialLinkText("Nuevo")));
           link.click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("dni")));
            WebElement dni = driver.findElement(By.id("dni"));
            WebElement confirmdni = driver.findElement(By.id("confirmdni"));
            WebElement terms   = driver.findElement(By.id("terms"));
            WebElement riesgo   = driver.findElement(By.id("riesgo"));
            WebElement submitButton   = driver.findElement(By.id("submit_buttom"));
            dni.sendKeys("22465670");
            confirmdni.sendKeys("22465670");
           if(!terms.isSelected())
               terms.click();
           if(!riesgo.isSelected())
               riesgo.click();
            submitButton.click();
           System.out.println("Login exitoso ✔️");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Cerrar navegador
            long fin=System.currentTimeMillis();
            long tiempo = fin-inicio;
            long segundos = tiempo/1000;
            System.out.println("Fecha de login: "+segundos );
            driver.quit();
        }
    }
}
