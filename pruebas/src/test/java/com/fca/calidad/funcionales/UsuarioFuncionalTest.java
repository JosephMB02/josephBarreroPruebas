package com.fca.calidad.funcionales;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

class UsuarioFuncionalTest {

        private WebDriver driver;
        private WebDriverWait wait;

        private final String URL = "https://mern-crud-mpfr.onrender.com/";

        @BeforeEach
        void setUp() {

                driver = new ChromeDriver();

                wait = new WebDriverWait(
                                driver,
                                Duration.ofSeconds(15));

                driver.manage().window().maximize();

                driver.get(URL);
        }

        @AfterEach
        void tearDown() {

                if (driver != null) {
                        driver.quit();
                }
        }

        // Generar correos diferentes para evitar duplicados
        private String generarEmail() {
                return "usuario" + UUID.randomUUID()
                                .toString().substring(0, 8)
                                + "@correo.com";
        }

        // Obtener campos del formulario
        private List<WebElement> obtenerCampos() {

                return wait.until(
                                ExpectedConditions.visibilityOfAllElementsLocatedBy(
                                                By.cssSelector("form input")));
        }

        // Registrar usuario
        private void registrarUsuario(
                        String nombre,
                        String email,
                        String password) {

                List<WebElement> campos = obtenerCampos();

                campos.get(0).sendKeys(nombre);
                campos.get(1).sendKeys(email);
                campos.get(2).sendKeys(password);

                driver.findElement(
                                By.cssSelector("form button[type='submit']"))
                                .click();
        }

        // =====================================================
        // 1. CREAR USUARIO - CAMINO FELIZ
        // =====================================================

        @Test
        @DisplayName("Crear usuario - Camino feliz")
        void crearUsuarioCaminoFelizTest() {

                String email = generarEmail();

                registrarUsuario(
                                "Carlos Perez",
                                email,
                                "password123");

                wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath(
                                                                "//table//tr[contains(.,'" + email + "')]")));

                assertTrue(
                                driver.getPageSource().contains(email),
                                "El usuario debe aparecer en la tabla");
        }

        // =====================================================
        // 2. CREAR USUARIO - CORREO REPETIDO
        // =====================================================

        @Test
        @DisplayName("Crear usuario - Correo repetido")
        void crearUsuarioCorreoRepetidoTest() {

                String email = generarEmail();

                // Primero registramos el usuario
                registrarUsuario(
                                "Juan Perez",
                                email,
                                "password123");

                wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath(
                                                                "//table//tr[contains(.,'" + email + "')]")));

                // Intentamos registrarlo nuevamente
                registrarUsuario(
                                "Pedro Lopez",
                                email,
                                "password456");

                // Comprobar que no se agregue un segundo registro
                List<WebElement> filas = driver.findElements(
                                By.xpath(
                                                "//table//tr[contains(.,'" + email + "')]"));

                assertEquals(
                                1,
                                filas.size(),
                                "No debe permitirse registrar dos usuarios con el mismo correo");
        }

        // =====================================================
        // 3. ACTUALIZAR USUARIO - CAMINO FELIZ
        // =====================================================

        @Test
        @DisplayName("Actualizar usuario - Camino feliz")
        void actualizarUsuarioCaminoFelizTest() {

                String email = generarEmail();

                registrarUsuario(
                                "Usuario Original",
                                email,
                                "password123");

                WebElement fila = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath(
                                                                "//table//tr[contains(.,'" + email + "')]")));

                // Presionar botón editar
                fila.findElement(
                                By.xpath(".//button[contains(.,'Editar')]")).click();

                // Modificar el nombre
                List<WebElement> campos = obtenerCampos();

                campos.get(0).clear();
                campos.get(0).sendKeys("Usuario Actualizado");

                // Guardar cambios
                driver.findElement(
                                By.cssSelector("form button[type='submit']")).click();

                wait.until(
                                ExpectedConditions.textToBePresentInElementLocated(
                                                By.xpath(
                                                                "//table//tr[contains(.,'" + email + "')]"),
                                                "Usuario Actualizado"));

                assertTrue(
                                driver.getPageSource().contains(
                                                "Usuario Actualizado"));
        }

        // =====================================================
        // 4. ACTUALIZAR USUARIO - CORREO INVALIDO
        // =====================================================

        @Test
        @DisplayName("Actualizar usuario - Correo inválido")
        void actualizarUsuarioCorreoInvalidoTest() {

                String email = generarEmail();

                registrarUsuario(
                                "Usuario Prueba",
                                email,
                                "password123");

                WebElement fila = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath(
                                                                "//table//tr[contains(.,'" + email + "')]")));

                fila.findElement(
                                By.xpath(".//button[contains(.,'Editar')]")).click();

                List<WebElement> campos = obtenerCampos();

                // Introducir correo incorrecto
                campos.get(1).clear();
                campos.get(1).sendKeys("correoIncorrecto");

                // Comprobar validación HTML del correo
                Boolean correoValido = (Boolean) ((org.openqa.selenium.JavascriptExecutor) driver)
                                .executeScript(
                                                "return arguments[0].checkValidity();",
                                                campos.get(1));

                assertFalse(
                                correoValido,
                                "El correo incorrecto no debe ser válido");
        }

        // =====================================================
        // 5. BORRAR USUARIO
        // =====================================================

        @Test
        @DisplayName("Borrar usuario")
        void borrarUsuarioTest() {

                String email = generarEmail();

                registrarUsuario(
                                "Usuario Eliminar",
                                email,
                                "password123");

                WebElement fila = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath(
                                                                "//table//tr[contains(.,'" + email + "')]")));

                fila.findElement(
                                By.xpath(".//button[contains(.,'Eliminar')]")).click();

                // Si aparece una confirmación del navegador
                try {
                        wait.until(
                                        ExpectedConditions.alertIsPresent());

                        driver.switchTo().alert().accept();

                } catch (Exception e) {
                        // La aplicación puede no utilizar alertas.
                }

                wait.until(
                                ExpectedConditions.invisibilityOfElementLocated(
                                                By.xpath(
                                                                "//table//tr[contains(.,'" + email + "')]")));

                assertTrue(
                                driver.findElements(
                                                By.xpath(
                                                                "//table//tr[contains(.,'" + email + "')]"))
                                                .isEmpty(),
                                "El usuario debe desaparecer de la tabla");
        }

        // =====================================================
        // 6. BUSCAR USUARIO EN LA TABLA
        // =====================================================

        @Test
        @DisplayName("Buscar usuario en la tabla")
        void buscarUsuarioTest() {

                String email = generarEmail();

                registrarUsuario(
                                "Usuario Busqueda",
                                email,
                                "password123");

                // Esperar a que aparezca en la tabla
                WebElement usuario = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath(
                                                                "//table//tr[contains(.,'" + email + "')]")));

                assertTrue(
                                usuario.isDisplayed(),
                                "El usuario debe aparecer en la tabla");
        }

}