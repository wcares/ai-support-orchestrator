package com.sqaproject.ui.tests;
import com.sqaproject.ui.pages.ChatbotWidgetPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.*;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ChatbotUITest {
    private WebDriver driver;
    private ChatbotWidgetPage chatbotPage;
    private static final String BASE_URL = "http://localhost:8080";

    @BeforeAll void setUpDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions opts = new ChromeOptions();
        opts.addArguments("--headless","--no-sandbox","--disable-dev-shm-usage");
        driver = new ChromeDriver(opts);
    }

    @BeforeEach void setUpPage() {
        driver.get(BASE_URL + "/support");
        chatbotPage = new ChatbotWidgetPage(driver);
    }

    @AfterAll void tearDown() { if (driver != null) driver.quit(); }

    @Test void givenValidMessage_thenBotResponds() {
        chatbotPage.submitMessage("I cannot log into my account");
        assertTrue(chatbotPage.isBotResponseVisible());
        assertFalse(chatbotPage.getBotResponse().isEmpty());
    }

    @Test void givenPiiMessage_thenPiiNotEchoedBack() {
        chatbotPage.submitMessage("My email is test@customer.com and I need billing help");
        assertFalse(chatbotPage.getBotResponse().contains("test@customer.com"));
    }

    @Test void givenEmptyMessage_thenErrorDisplayed() {
        chatbotPage.submitMessage("");
        assertFalse(chatbotPage.getErrorMessage().isEmpty());
    }
}
