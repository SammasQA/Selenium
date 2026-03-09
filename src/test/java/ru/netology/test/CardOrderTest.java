package ru.netology.test;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import io.github.bonigarcia.wdm.WebDriverManager;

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

    @Test
    public void shouldSendFormSuccessfully() {
        // Заполнение поля "Фамилия и имя"
        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys("Иванов Иван");
        // Заполнение поля "Телефон"
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys("+79123456789");
        // Отметка чекбокса согласия
        driver.findElement(By.cssSelector("[data-test-id='agreement']")).click();
        // Нажатие на кнопку "Продолжить"
        driver.findElement(By.tagName("button")).click();

        // Проверка появления сообщения
        String actualText = driver.findElement(By.cssSelector("[data-test-id='order-success']")).getText();
        assertTrue(actualText.contains("Ваша заявка успешно отправлена"));
    }
}