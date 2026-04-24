package com.sqaproject.ui.pages;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AgentDashboardPage extends BasePage {
    private static final By QUEUE_TABLE      = By.cssSelector(".ticket-queue");
    private static final By CATEGORY_BADGE   = By.cssSelector(".category-badge");
    private static final By ESCALATION_ALERT = By.id("escalation-alert");

    public AgentDashboardPage(WebDriver driver) { super(driver); }
    public boolean isEscalationAlertVisible() {
        try { return waitForElement(ESCALATION_ALERT).isDisplayed(); }
        catch (Exception e) { return false; }
    }
    public String getCategoryBadgeText() { return getElementText(CATEGORY_BADGE); }
}
