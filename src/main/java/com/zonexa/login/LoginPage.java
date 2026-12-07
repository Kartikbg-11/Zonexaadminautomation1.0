package com.zonexa.login;

import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {
    @FindBy(css = "input[type='email'], input[name='email']")
    private WebElement email;

    @FindBy(css = "input[type='password']")
    private WebElement password;

    @FindBy(xpath = "//button[normalize-space()='Log in']")
    private WebElement loginButton;

    private final WebDriverWait wait;

    public LoginPage(WebDriver driver) {
        PageFactory.initElements(driver, this);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void signIn(String emailAddress, String accountPassword) {
        wait.until(ExpectedConditions.elementToBeClickable(email));
        email.sendKeys(emailAddress);
        password.sendKeys(accountPassword);
        wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
    }
}

