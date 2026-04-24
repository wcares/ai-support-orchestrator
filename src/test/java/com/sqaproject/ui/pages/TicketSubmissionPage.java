package com.sqaproject.ui.pages;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class TicketSubmissionPage extends BasePage {
    private static final By SUBJECT = By.cssSelector("input[name='subject']");
    private static final By BODY    = By.cssSelector("textarea[name='body']");
    private static final By SUBMIT  = By.cssSelector("button[type='submit']");
    private static final By SUCCESS = By.cssSelector(".success-message");
    private static final By ERROR   = By.cssSelector(".error-message");

    public TicketSubmissionPage(WebDriver driver) { super(driver); }
    public void submitTicket(String subject, String body) {
        enterText(SUBJECT, subject); enterText(BODY, body); clickElement(SUBMIT);
    }
    public String getSuccessMessage() { return getElementText(SUCCESS); }
    public String getErrorMessage()   { return getElementText(ERROR); }
}
