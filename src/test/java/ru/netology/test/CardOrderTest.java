package ru.netology.test;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class CardOrderTest {
    private WebDriver driver;

    @BeforeAll
    public static void setupAll() {
        // Автоматически скачивает подходящий chromedriver для текущей ОС
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--no-sandbox");
        options.addArguments("--headless"); // для CI
        driver = new ChromeDriver(options);
        driver.get("http://localhost:9999");
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    //Задача №1: позитивный сценарий (Happy Path)
    @Test
    public void shouldSuccessfullySubmitForm() {
        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys("Иванов Иван");
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys("+79123456789");

        driver.findElement(By.cssSelector("[data-test-id='agreement'] .checkbox__box")).click();
        driver.findElement(By.tagName("button")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='order-success']")));

        String actualText = driver.findElement(By.cssSelector("[data-test-id='order-success']")).getText();
        assertTrue(actualText.contains("Ваша заявка успешно отправлена"));
    }

    //Задача №2: проверка валидации

    // Поле "Фамилия и имя"
    @ParameterizedTest
    @CsvSource({
            " '', 'Поле обязательно для заполнения'",

            "Ivanov, 'Имя и Фамилия указаные неверно. Допустимы только русские буквы, пробелы и дефисы.'",
            "1234, 'Имя и Фамилия указаные неверно. Допустимы только русские буквы, пробелы и дефисы.'",
            "@#$%, 'Имя и Фамилия указаные неверно. Допустимы только русские буквы, пробелы и дефисы.'"
    })
    public void shouldShowErrorForInvalidName(String name, String expectedError) {
        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys(name);
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys("+79123456789");

        driver.findElement(By.cssSelector("[data-test-id='agreement'] .checkbox__box")).click();
        driver.findElement(By.tagName("button")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='name'].input_invalid")));

        assertTrue(driver.findElement(By.cssSelector("[data-test-id='name'].input_invalid")).isDisplayed());
        assertEquals(expectedError, driver.findElement(By.cssSelector("[data-test-id='name'] .input__sub")).getText());
    }

    //Поле "Телефон"
    @ParameterizedTest
    @CsvSource({
            " '', 'Поле обязательно для заполнения'",
            // ИСПРАВЛЕНО: ожидаемый текст для неверного формата
            "+7912, 'Телефон указан неверно. Должно быть 11 цифр, например, +79012345678.'",
            "+791234567890, 'Телефон указан неверно. Должно быть 11 цифр, например, +79012345678.'",
            "89123456789, 'Телефон указан неверно. Должно быть 11 цифр, например, +79012345678.'",
            "+7912abcd, 'Телефон указан неверно. Должно быть 11 цифр, например, +79012345678.'"
    })
    public void shouldShowErrorForInvalidPhone(String phone, String expectedError) {
        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys("Иванов Иван");
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys(phone);

        driver.findElement(By.cssSelector("[data-test-id='agreement'] .checkbox__box")).click();
        driver.findElement(By.tagName("button")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='phone'].input_invalid")));

        assertTrue(driver.findElement(By.cssSelector("[data-test-id='phone'].input_invalid")).isDisplayed());
        assertEquals(expectedError, driver.findElement(By.cssSelector("[data-test-id='phone'] .input__sub")).getText());
    }

    //  Флажок согласия
    @Test
    public void shouldShowErrorIfAgreementNotChecked() {
        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys("Иванов Иван");
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys("+79123456789");

        driver.findElement(By.tagName("button")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        // Ждем появления подсветки ошибки
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='agreement'].input_invalid")));

        // Проверяем, что чекбокс подсвечен
        assertTrue(driver.findElement(By.cssSelector("[data-test-id='agreement'].input_invalid")).isDisplayed());


        // Раскомментируйте и исправьте селектор, если текст ошибки отображается.
         String actualError = driver.findElement(By.cssSelector("[data-test-id='agreement'] .checkbox__text")).getText();
         assertEquals("Я соглашаюсь с условиями обработки и использования моих персональных данных и разрешаю сделать запрос в бюро кредитных историй", actualError);
    }

    // Дополнительно: проверка приоритета ошибок
    @Test
    public void shouldShowFirstErrorOnly() {
        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys("");
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys("");

        driver.findElement(By.tagName("button")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='name'].input_invalid")));

        assertTrue(driver.findElement(By.cssSelector("[data-test-id='name'].input_invalid")).isDisplayed());
        assertFalse(driver.findElements(By.cssSelector("[data-test-id='phone'].input_invalid")).size() > 0);
        assertFalse(driver.findElements(By.cssSelector("[data-test-id='agreement'].input_invalid")).size() > 0);
    }
}