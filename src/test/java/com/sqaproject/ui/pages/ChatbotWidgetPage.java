package com.sqaproject.ui.pages;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;

public class ChatbotWidgetPage extends BasePage {
    private static final String IFRAME_ID = "chatbot-iframe";
    private static final By MESSAGE_INPUT = By.cssSelector(".chatbot-input");
    private static final By SUBMIT_BUTTON = By.cssSelector(".chatbot-submit");
    private static final By BOT_RESPONSE  = By.cssSelector(".bot-response");
    private static final By TICKET_ID     = By.cssSelector(".ticket-id");
    private static final By ERROR_MESSAGE = By.cssSelector(".error-message");

    public ChatbotWidgetPage(WebDriver driver) { super(driver); }

    public void submitMessage(String message) {
        switchToIFrame(IFRAME_ID);
        enterText(MESSAGE_INPUT, message);
        clickElement(SUBMIT_BUTTON);
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.visibilityOfElementLocated(BOT_RESPONSE));
        switchToDefaultContent();
    }

    public String getBotResponse() {
        switchToIFrame(IFRAME_ID);
        String t = getElementText(BOT_RESPONSE);
        switchToDefaultContent(); return t;
    }

    public String getTicketId() {
        switchToIFrame(IFRAME_ID);
        String t = getElementText(TICKET_ID);
        switchToDefaultContent(); return t;
    }

    public String getErrorMessage() {
        switchToIFrame(IFRAME_ID);
        String t = new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE)).getText();
        switchToDefaultContent(); return t;
    }

    public boolean isBotResponseVisible() {
        try {
            switchToIFrame(IFRAME_ID);
            boolean v = !driver.findElements(BOT_RESPONSE).isEmpty();
            switchToDefaultContent(); return v;
        } catch (Exception e) { return false; }
    }
}
