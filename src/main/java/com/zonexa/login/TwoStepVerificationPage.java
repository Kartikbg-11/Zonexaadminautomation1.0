package com.zonexa.login;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class TwoStepVerificationPage {
    @FindBy(xpath = "//label[normalize-space()='Email ID']/..//button")
    private WebElement emailVerify;

    @FindBy(xpath = "//label[normalize-space()='Mobile Number']/..//button")
    private WebElement mobileVerify;

    @FindBy(css = "[role='dialog'] input[maxlength='1']")
    private WebElement firstBox;

    @FindBy(css = "[role='dialog'] button[type='submit']")
    private WebElement verifyButton;

    @FindBy(xpath = "//*[@role='dialog']//*[not(*) and normalize-space()='Resend']")
    private WebElement resend;

    @FindBy(xpath = "//h1[normalize-space()='Dashboard']")
    private WebElement dashboard;

    private final By popup = By.cssSelector("[role='dialog']");
    private final By expired = By.xpath("//*[@role='dialog']//*[normalize-space()='OTP expired']");
    private final WebDriverWait wait;
    private final WebDriver driver;
    private final Actions keyboard;

    public TwoStepVerificationPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        keyboard = new Actions(driver);
    }

    public void verifyEmail(String otp) {
        wait.until(elementToBeClickable(emailVerify)).click();
        verifyOtp(otp, "email");
    }

    public void verifyMobile(String otp) {
        wait.until(elementToBeClickable(mobileVerify)).click();
        verifyOtp(otp, "phone");
    }

    private void verifyOtp(String otp, String channel) {
        typeOtp(otp);
        wait.until(elementToBeClickable(verifyButton)).click();
        wait.until(or(invisibilityOfElementLocated(popup), visibilityOfElementLocated(expired)));
        if (!dialogClosed()) {
            wait.until(elementToBeClickable(resend)).click();
            By confirmation = By.xpath("//*[not(*) and contains(normalize-space(), 'OTP resent successfully to your " + channel + "')]");
            wait.until(or(invisibilityOfElementLocated(popup), visibilityOfElementLocated(confirmation)));
            if (!dialogClosed()) {
                // The app may keep the four digits after a resend.
                if (!verifyButton.isEnabled()) {
                    typeOtp(otp);
                }
                wait.until(elementToBeClickable(verifyButton)).click();
            }
            wait.until(invisibilityOfElementLocated(popup));
        }
    }

    private boolean dialogClosed() {
        return invisibilityOfElementLocated(popup).apply(driver);
    }

    private void typeOtp(String otp) {
        wait.until(elementToBeClickable(firstBox)).click();
        keyboard.sendKeys(otp).perform();
    }

    public String dashboardTitle() {
        return wait.until(visibilityOf(dashboard)).getText();
    }
}
