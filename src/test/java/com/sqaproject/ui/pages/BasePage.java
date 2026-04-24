package com.sqaproject.ui.pages;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;

public abstract class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void switchToIFrame(String frameId) {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id(frameId)));
        driver.switchTo().frame(driver.findElement(By.id(frameId)));
    }

    public void switchToDefaultContent() { driver.switchTo().defaultContent(); }

    public WebElement waitForElement(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public void clickElement(By locator) { waitForElement(locator).click(); }

    public void enterText(By locator, String text) {
        WebElement e = waitForElement(locator); e.clear(); e.sendKeys(text);
    }

    public String getElementText(By locator) { return waitForElement(locator).getText(); }
}
