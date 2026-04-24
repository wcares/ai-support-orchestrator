package com.sqaproject.ui.pages;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class TicketDetailPage extends BasePage {
    private static final By CATEGORY           = By.cssSelector(".category-label");
    private static final By RESOLUTION         = By.cssSelector(".suggested-resolution");
    private static final By CONFIDENCE         = By.cssSelector(".confidence-score");
    private static final By ESCALATION_STATUS  = By.cssSelector(".escalation-status");

    public TicketDetailPage(WebDriver driver) { super(driver); }
    public String getCategoryText()    { return getElementText(CATEGORY); }
    public String getResolutionText()  { return getElementText(RESOLUTION); }
    public String getConfidenceText()  { return getElementText(CONFIDENCE); }
}
