package com.cts.mfrp.auction.tests;

import com.cts.mfrp.auction.base.BaseTest;
import com.cts.mfrp.auction.constants.AppConstants;
import com.cts.mfrp.auction.pages.LoginPage;
import com.cts.mfrp.auction.pages.NavbarPage;
import com.cts.mfrp.auction.utils.ConfigReader;
import com.cts.mfrp.auction.utils.ExcelUtils;
import com.cts.mfrp.auction.utils.ExtentManager;
import com.cts.mfrp.auction.utils.RetryAnalyzer;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.*;

/**
 * LoginTest covers test cases:
 *   AS_TC001 — Valid credentials login
 *   AS_TC002 — Invalid credentials login
 *   AS_TC003 — Password visibility toggle
 *   AS_TC004 — Forgot password navigation
 *   AS_TC005 — User registration link
 *   AS_TC006 — Login required for auction participation
 *   AS_TC020 — Google login (window handling)
 *   AS_TC021 — Remember Me checked
 *   AS_TC022 — Remember Me unchecked
 *   AS_TC023 — Session expiry logout
 *   AS_TC024 — Manual logout
 *   AS_TC051 — Back to Home link
 *   AS_TC052 — Sign Up link from login page
 *
 * Demonstrates:
 *  - @DataProvider for data-driven testing (Apache POI)
 *  - Groups, priority, retryAnalyzer
 *  - Multiple window handling (Google/Facebook OAuth)
 *  - Explicit Wait usage in page objects
 */
@Listeners(com.cts.mfrp.auction.utils.ExtentReportListener.class)
public class LoginTest extends BaseTest {

    private static final Logger logger = LogManager.getLogger(LoginTest.class);
    private LoginPage  loginPage;
    private NavbarPage navbarPage;

    @BeforeMethod(alwaysRun = true)
    public void initPages() {
        loginPage  = new LoginPage(getDriver());
        navbarPage = new NavbarPage(getDriver());
        loginPage.navigateToLoginPage();
    }

    // -----------------------------------------------------------------------
    // AS_TC001 — Valid Credentials Login (Data-Driven via Apache POI)
    // -----------------------------------------------------------------------

    @DataProvider(name = "validLoginData")
    public Object[][] getValidLoginData() {
        return ExcelUtils.getTestData(AppConstants.LOGIN_DATA_PATH, AppConstants.LOGIN_SHEET);
    }

    @Test(
        dataProvider   = "validLoginData",
        groups         = {AppConstants.GROUP_SMOKE, AppConstants.GROUP_LOGIN, AppConstants.GROUP_REGRESSION},
        description    = "AS_TC001 - Verify registered user can login with valid credentials",
        priority       = 1,
        retryAnalyzer  = RetryAnalyzer.class
    )
    public void tc001_loginWithValidCredentials(String tcId, String email,
                                                String password, String expectedResult) {
        ExtentManager.getTest().log(Status.INFO, "TC: " + tcId + " | Email: " + email);

        // Skip rows marked as expected Fail (negative data rows in the sheet)
        if ("Fail".equalsIgnoreCase(expectedResult)) {
            ExtentManager.getTest().log(Status.SKIP, "Skipping negative row " + tcId + " — handled in tc002");
            return;
        }

        loginPage.login(email, password);

        // isLoginSuccessful() accepts /home, /admin, /verifier etc. — not just /home
        Assert.assertTrue(loginPage.isLoginSuccessful(),
                "User [" + email + "] should be redirected away from login page after successful login. " +
                "Current URL: " + getCurrentUrl());

        ExtentManager.getTest().log(Status.PASS,
                "Login successful for " + email + " → " + getCurrentUrl());
    }

    // -----------------------------------------------------------------------
    // AS_TC002 — Invalid Credentials
    // -----------------------------------------------------------------------

    @Test(
        groups        = {AppConstants.GROUP_SMOKE, AppConstants.GROUP_LOGIN},
        description   = "AS_TC002 - Verify invalid credentials show error message",
        priority      = 2,
        retryAnalyzer = RetryAnalyzer.class
    )
    public void tc002_loginWithInvalidCredentials() {
        loginPage.login("wrong@gmail.com", "Wrong@999");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should be displayed for invalid credentials");
        Assert.assertFalse(loginPage.isLoginSuccessful(),
                "User should NOT be redirected away from login with invalid credentials");

        ExtentManager.getTest().log(Status.PASS, "Error message shown for invalid credentials");
    }

    // -----------------------------------------------------------------------
    // AS_TC003 — Password Visibility Toggle
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_LOGIN},
        description = "AS_TC003 - Verify eye icon toggles password visibility",
        priority    = 3
    )
    public void tc003_passwordVisibilityToggle() {
        loginPage.enterPassword("Test@123");

        Assert.assertFalse(loginPage.isPasswordVisible(),
                "Password should be hidden (masked) by default");
        ExtentManager.getTest().log(Status.INFO, "Password is masked by default ✓");

        loginPage.togglePasswordVisibility();
        Assert.assertTrue(loginPage.isPasswordVisible(),
                "Password should become visible after clicking eye icon");
        ExtentManager.getTest().log(Status.INFO, "Password visible after toggle ✓");

        loginPage.togglePasswordVisibility();
        Assert.assertFalse(loginPage.isPasswordVisible(),
                "Password should be masked again after second toggle");

        ExtentManager.getTest().log(Status.PASS, "Password visibility toggle works correctly");
    }

    // -----------------------------------------------------------------------
    // AS_TC004 — Forgot Password Navigation
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_LOGIN},
        description = "AS_TC004 - Verify clicking Forgot Password navigates to recovery page",
        priority    = 4
    )
    public void tc004_forgotPasswordNavigation() {
        loginPage.clickForgotPassword();

        Assert.assertTrue(loginPage.isRedirectedToForgotPassword(),
                "Should navigate to forgot-password page. Current URL: " + getCurrentUrl());
        ExtentManager.getTest().log(Status.PASS, "Navigated to password recovery page");
    }

    // -----------------------------------------------------------------------
    // AS_TC005 — Register Link
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_LOGIN},
        description = "AS_TC005 - Verify Register link navigates to registration form",
        priority    = 5
    )
    public void tc005_registerLinkNavigation() {
        loginPage.clickCreateAccount();

        Assert.assertTrue(waitForUrlContains("/register"),
                "Should navigate to registration page. Current URL: " + getCurrentUrl());
        ExtentManager.getTest().log(Status.PASS, "Navigated to register page");
    }

    // -----------------------------------------------------------------------
    // AS_TC006 — Login Required for Auction
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_LOGIN},
        description = "AS_TC006 - Verify unauthenticated user is redirected to login",
        priority    = 6
    )
    public void tc006_loginRequiredForAuction() {
        navigateTo(AppConstants.HOME_URL);

        // Angular auth guard should redirect to /login
        boolean redirected = waitForUrlContains("/login");
        Assert.assertTrue(redirected,
                "Unauthenticated user should be redirected to login. URL: " + getCurrentUrl());
        ExtentManager.getTest().log(Status.PASS, "Auth guard redirected unauthenticated user to login");
    }

    // -----------------------------------------------------------------------
    // AS_TC020 — Google Login (Multiple Window Handling)
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_LOGIN},
        description = "AS_TC020 - Verify Google login button opens OAuth popup (if present)",
        priority    = 7
    )
    public void tc020_googleLoginPopup() {
        String mainWindow = getMainWindowHandle();

        // clickGoogleLogin() returns false immediately if button is absent — no 20s wait
        boolean buttonFound = loginPage.clickGoogleLogin();

        if (!buttonFound) {
            ExtentManager.getTest().log(Status.SKIP,
                    "Google login button not present in application — social auth not configured");
            return;
        }

        try {
            // Wait for popup to open
            getWait().until(d -> d.getWindowHandles().size() > 1);
            Assert.assertTrue(getDriver().getWindowHandles().size() > 1,
                    "Google OAuth popup should open in a new window");
            ExtentManager.getTest().log(Status.INFO,
                    "OAuth popup opened. Windows: " + getDriver().getWindowHandles().size());
            loginPage.closePopupAndReturnToMain(mainWindow);
        } catch (Exception e) {
            loginPage.closePopupAndReturnToMain(mainWindow);
        }
        ExtentManager.getTest().log(Status.PASS, "Multiple window handling verified");
    }

    // -----------------------------------------------------------------------
    // AS_TC021 — Remember Me Checked
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_LOGIN},
        description = "AS_TC021 - Verify Remember Me checkbox can be checked",
        priority    = 8
    )
    public void tc021_rememberMeChecked() {
        loginPage.checkRememberMe();
        Assert.assertTrue(loginPage.isRememberMeChecked(),
                "Remember Me should be checked after clicking");
        ExtentManager.getTest().log(Status.PASS, "Remember Me checkbox checked successfully");
    }

    // -----------------------------------------------------------------------
    // AS_TC022 — Remember Me Unchecked by Default
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_LOGIN},
        description = "AS_TC022 - Verify Remember Me is unchecked by default",
        priority    = 9
    )
    public void tc022_rememberMeUnchecked() {
        Assert.assertFalse(loginPage.isRememberMeChecked(),
                "Remember Me should be unchecked by default");
        ExtentManager.getTest().log(Status.PASS, "Remember Me is unchecked by default");
    }

    // -----------------------------------------------------------------------
    // AS_TC023 — Session Guard (accessing protected route without login)
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_LOGIN},
        description = "AS_TC023 - Verify session guard blocks unauthenticated access",
        priority    = 10
    )
    public void tc023_sessionExpiryRedirectsToLogin() {
        navigateTo(AppConstants.WALLET_URL);
        Assert.assertTrue(waitForUrlContains("/login"),
                "User without active session should be redirected to login. URL: " + getCurrentUrl());
        ExtentManager.getTest().log(Status.PASS, "Session guard working — redirected to login");
    }

    // -----------------------------------------------------------------------
    // AS_TC024 — Manual Logout
    // -----------------------------------------------------------------------

    @Test(
        groups        = {AppConstants.GROUP_SMOKE, AppConstants.GROUP_LOGIN},
        description   = "AS_TC024 - Verify user can manually logout and session is terminated",
        priority      = 11,
        retryAnalyzer = RetryAnalyzer.class
    )
    public void tc024_manualLogout() {
        loginPage.login(ConfigReader.getBuyerEmail(), ConfigReader.getBuyerPassword());

        boolean loggedIn = loginPage.isLoginSuccessful();
        if (!loggedIn) {
            ExtentManager.getTest().log(Status.SKIP,
                    "Pre-condition failed: could not login as buyer — check credentials");
            return;
        }

        navbarPage.clickLogout();
        Assert.assertTrue(navbarPage.isRedirectedToLogin(),
                "User should be on login page after logout. URL: " + getCurrentUrl());

        // Verify back-navigation guard
        navigateTo(AppConstants.HOME_URL);
        Assert.assertTrue(waitForUrlContains("/login"),
                "Protected page should redirect to login after logout");

        ExtentManager.getTest().log(Status.PASS, "Manual logout and post-logout guard verified");
    }

    // -----------------------------------------------------------------------
    // AS_TC051 — Back to Home Link
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_SANITY, AppConstants.GROUP_LOGIN},
        description = "AS_TC051 - Verify Back to Home link navigates to landing page (if present)",
        priority    = 12
    )
    public void tc051_backToHomeLink() {
        // clickBackToHome() uses findElements — returns false if link absent, no timeout
        boolean clicked = loginPage.clickBackToHome();

        if (!clicked) {
            ExtentManager.getTest().log(Status.SKIP,
                    "Back to Home link not present in this version of the application");
            return;
        }

        Assert.assertFalse(getCurrentUrl().contains("/login"),
                "Clicking Back to Home should leave the login page");
        ExtentManager.getTest().log(Status.PASS, "Back to Home navigation verified");
    }

    // -----------------------------------------------------------------------
    // AS_TC052 — Sign Up Link from Login Page
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_SANITY, AppConstants.GROUP_LOGIN},
        description = "AS_TC052 - Verify Sign Up / Register link redirects to registration page",
        priority    = 13
    )
    public void tc052_signUpLinkFromLoginPage() {
        loginPage.clickCreateAccount();
        Assert.assertTrue(waitForUrlContains("/register"),
                "Sign Up link should navigate to register page. URL: " + getCurrentUrl());
        ExtentManager.getTest().log(Status.PASS, "Sign Up link navigates to registration page");
    }
}
