package com.zonexa.tests;

import com.zonexa.login.LoginPage;
import com.zonexa.login.TwoStepVerificationPage;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import static org.junit.jupiter.api.Assertions.*;

public class LoginTest {
    @Test
    void loginWithEmailAndMobileOtp() {
        String email = "admin@zonexa.com";
        String password = System.getenv("ZONEXA_DEV_ADMIN_PASSWORD");
        String otp = System.getenv("ZONEXA_DEV_OTP");
        assertTrue(password != null && !password.isBlank(),
                "Set ZONEXA_DEV_ADMIN_PASSWORD in your run configuration.");
        assertTrue(otp != null && otp.matches("[0-9]{4}"),
                "Set ZONEXA_DEV_OTP to the four-digit development verification code.");

        WebDriver driver = new ChromeDriver();
        try {
            driver.get("http://165.232.177.131:3001/login");

            LoginPage login = new LoginPage(driver);
            login.signIn(email, password);

            TwoStepVerificationPage verification = new TwoStepVerificationPage(driver);
            verification.verifyEmail(otp);
            verification.verifyMobile(otp);

            assertEquals("Dashboard", verification.dashboardTitle());
        } finally {
            driver.quit();
        }
    }
}
