# Selenium Java methods in the Zonexa login test

Start with [LoginTest.java](../src/test/java/com/zonexa/tests/LoginTest.java). JUnit starts the test, Selenium operates Chrome, and JUnit checks the result. The two page objects describe the screens a user visits.

## Follow the browser flow

| What the user does | Java call in this project | What it does |
| --- | --- | --- |
| Open the login page | `driver.get(...)` | Navigates the Chrome browser started by `new ChromeDriver()` to the login URL. |
| Enter email and password | `email.sendKeys(emailAddress)` and `password.sendKeys(accountPassword)` | Types each value into its own input field. |
| Click Log in | `wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click()` | Waits for the button to be visible and enabled, then clicks it. |
| Choose email or mobile verification | `verification.verifyEmail(otp)`, then `verification.verifyMobile(otp)` | These project methods click the **Verify** button beside the matching label and call the same OTP helper. |
| Enter and submit the OTP | `keyboard.sendKeys(otp).perform()`, then `verifyButton.click()` after a wait | Types into the focused OTP boxes and submits the popup. |
| Check the Dashboard | `assertEquals("Dashboard", verification.dashboardTitle())` | Selenium reads the heading with `getText()`. JUnit compares it with the expected text. |
| Close the browser | `driver.quit()` | Ends the browser session. The test calls it inside `finally`, so it also runs after an assertion fails. |

## Where does the data go?

```java
LoginPage login = new LoginPage(driver);
login.signIn(email, password);
```

The first line constructs a page object for the browser already open. Its constructor calls `PageFactory.initElements(driver, this)`. Here, `this` means the current page object. PageFactory sets up its `@FindBy` fields so Selenium can locate each control when the code uses it.

The second line calls the project's `signIn` method. Java passes the first argument to `emailAddress` and the second to `accountPassword`. Inside the method, `password` is the page's input element, so `password.sendKeys(accountPassword)` means “type the supplied password into this box.” [Read LoginPage.java](../src/main/java/com/zonexa/login/LoginPage.java)

## Why does the OTP use a different sendKeys call?

```java
wait.until(elementToBeClickable(firstBox)).click();
keyboard.sendKeys(otp).perform();
```

For the email field, `email.sendKeys(...)` targets one specific element. The OTP form has four separate inputs and moves focus after each digit. Clicking the first box sets the starting point. `keyboard` is a Selenium `Actions` object: `sendKeys(otp)` prepares the keystrokes, and `perform()` sends them to the browser.

After submission, `wait.until(or(...))` watches for either the popup to disappear or the **OTP expired** message to appear. The page uses `By.cssSelector(...)` to identify the popup and `By.xpath(...)` to identify the expiry message. On expiry it clicks **Resend** once. If the popup remains open, `verifyButton.isEnabled()` helps the test decide whether it needs to type the development code again before submitting. [Read TwoStepVerificationPage.java](../src/main/java/com/zonexa/login/TwoStepVerificationPage.java)

## Try reading one line yourself

```java
return wait.until(visibilityOf(dashboard)).getText();
```

Read it from left to right: **wait for the Dashboard heading → read its text → return the text to the test**. The wait allows up to 20 seconds and can finish earlier. Visibility tells Selenium the heading appeared. The separate JUnit assertion checks its actual text.

**Interview answer:** “I used PageFactory to locate the controls, explicit waits to handle page changes, and Selenium methods such as `sendKeys()` and `click()` to complete login. For OTP, I used `Actions` because focus moves between digit boxes. Finally, JUnit checked the Dashboard heading and the test closed Chrome with `quit()`.”
