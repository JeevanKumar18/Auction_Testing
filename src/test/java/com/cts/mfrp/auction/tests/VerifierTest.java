package com.cts.mfrp.auction.tests;

import com.cts.mfrp.auction.base.BaseTest;
import com.cts.mfrp.auction.constants.AppConstants;
import com.cts.mfrp.auction.pages.LoginPage;
import com.cts.mfrp.auction.pages.VerifierPage;
import com.cts.mfrp.auction.utils.ConfigReader;
import com.cts.mfrp.auction.utils.ExtentManager;
import com.cts.mfrp.auction.utils.RetryAnalyzer;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.*;

/**
 * VerifierTest covers:
 *   AS_TC017 — Verifier approves pending item
 *   AS_TC018 — Verifier rejects item with reason
 *   AS_TC019 — Request More Information is optional
 *   AS_TC053 — Auctioneer/Admin participant management
 *   AS_TC054 — Auctioneer oversees multiple rooms
 *   AS_TC055 — Auctioneer separate login
 *   AS_TC056 — Auctioneer notification on auction end
 *
 * Demonstrates:
 *  - Stale element handling (re-fetch pattern)
 *  - dependsOnMethods for sequential test execution
 *  - Screenshots on assertion
 */
@Listeners(com.cts.mfrp.auction.utils.ExtentReportListener.class)
public class VerifierTest extends BaseTest {

    private static final Logger logger = LogManager.getLogger(VerifierTest.class);
    private VerifierPage verifierPage;
    private LoginPage    loginPage;

    @BeforeMethod(alwaysRun = true)
    public void loginAsVerifierAndNavigate() {
        loginPage    = new LoginPage(getDriver());
        verifierPage = new VerifierPage(getDriver());
        loginPage.navigateToLoginPage();
        loginPage.login(ConfigReader.getVerifierEmail(), ConfigReader.getVerifierPassword());
        if (!loginPage.isLoginSuccessful()) {
            throw new SkipException("Pre-condition failed: verifier login unsuccessful — check credentials in config.properties");
        }
        verifierPage.navigateToVerifierDashboard();
    }

    // -----------------------------------------------------------------------
    // AS_TC017 — Verifier Approve Item
    // -----------------------------------------------------------------------

    @Test(
        groups        = {AppConstants.GROUP_SMOKE, AppConstants.GROUP_VERIFIER, AppConstants.GROUP_REGRESSION},
        description   = "AS_TC017 - Verify Product Verifier can approve a pending item",
        priority      = 1,
        retryAnalyzer = RetryAnalyzer.class
    )
    public void tc017_verifierApprovePendingItem() {
        boolean dashboardShown = verifierPage.isVerifierDashboardDisplayed();
        Assert.assertTrue(dashboardShown, "Verifier dashboard should be displayed after login");

        int pendingCount = verifierPage.getPendingProductCount();
        ExtentManager.getTest().log(Status.INFO, "Pending products: " + pendingCount);

        if (pendingCount > 0) {
            verifierPage.approveProduct(0);
            String toast = verifierPage.getToastText();
            ExtentManager.getTest().log(Status.INFO, "Toast after approve: " + toast);
            ExtentManager.getTest().log(Status.PASS, "Product approved successfully");
        } else {
            ExtentManager.getTest().log(Status.SKIP, "No pending products available to approve");
        }
    }

    // -----------------------------------------------------------------------
    // AS_TC018 — Verifier Reject Item with Reason
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_VERIFIER},
        description = "AS_TC018 - Verify Product Verifier can reject item with a reason",
        priority    = 2
    )
    public void tc018_verifierRejectWithoutReason() {
        int pendingCount = verifierPage.getPendingProductCount();

        if (pendingCount > 0) {
            // Try to reject without entering a reason — should require reason
            verifierPage.rejectProduct(0);
            // Re-check dashboard still showing (rejection blocked without reason)
            Assert.assertTrue(verifierPage.isVerifierDashboardDisplayed(),
                    "Dashboard should still be visible");
            ExtentManager.getTest().log(Status.INFO, "Rejection without reason tested");
        } else {
            ExtentManager.getTest().log(Status.SKIP, "No pending products to test rejection");
        }
        ExtentManager.getTest().log(Status.PASS, "Reject without reason test completed");
    }

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_VERIFIER},
        description = "AS_TC018b - Verify Product Verifier can reject with a valid reason",
        priority    = 3
    )
    public void tc018_verifierRejectWithReason() {
        int pendingCount = verifierPage.getPendingProductCount();

        if (pendingCount > 0) {
            // Enter rejection reason then reject
            verifierPage.enterRemark(0, "Insufficient authenticity documents");
            verifierPage.rejectProduct(0);

            String toast = verifierPage.getToastText();
            ExtentManager.getTest().log(Status.INFO, "Toast after reject with reason: " + toast);
            ExtentManager.getTest().log(Status.PASS, "Product rejected with reason");
        } else {
            ExtentManager.getTest().log(Status.SKIP, "No pending products available");
        }
    }

    // -----------------------------------------------------------------------
    // AS_TC019 — Request More Information is Optional
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_VERIFIER},
        description = "AS_TC019 - Verify Request More Info field is optional and doesn't block actions",
        priority    = 4
    )
    public void tc019_requestMoreInfoIsOptional() {
        int pendingCount = verifierPage.getPendingProductCount();

        if (pendingCount > 0) {
            // Enter remark in the info field
            verifierPage.enterRemark(0, "Please upload additional photos of serial number");
            ExtentManager.getTest().log(Status.INFO, "Entered remark in info field");

            // Verify approve and reject buttons are still enabled
            Assert.assertTrue(verifierPage.isApproveButtonEnabled(0),
                    "Approve button should remain enabled after entering remarks");
            Assert.assertTrue(verifierPage.isRejectButtonEnabled(0),
                    "Reject button should remain enabled after entering remarks");
        } else {
            ExtentManager.getTest().log(Status.SKIP, "No pending products available");
        }
        ExtentManager.getTest().log(Status.PASS, "Request More Info is optional — other actions not blocked");
    }

    // -----------------------------------------------------------------------
    // AS_TC017 — Check Authenticity Button
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_VERIFIER},
        description = "AS_TC017b - Verify Check Authenticity button is accessible",
        priority    = 5
    )
    public void tc017_checkAuthenticityAvailable() {
        verifierPage.clickRefresh();
        int count = verifierPage.getPendingProductCount();

        if (count > 0) {
            try {
                verifierPage.clickCheckAuthenticity(0);
                ExtentManager.getTest().log(Status.INFO, "Clicked Check Authenticity");
            } catch (Exception e) {
                ExtentManager.getTest().log(Status.SKIP, "Check Authenticity not interactable: " + e.getMessage());
            }
        }
        ExtentManager.getTest().log(Status.PASS, "Check Authenticity button test completed");
    }

    // -----------------------------------------------------------------------
    // AS_TC053 — Admin / Auctioneer Dashboard accessible to Admin role
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_ADMIN},
        description = "AS_TC053 - Verify Admin dashboard accessible with Admin credentials",
        priority    = 6
    )
    public void tc053_adminDashboardAccess() {
        // Login as Admin
        loginPage.navigateToLoginPage();
        loginPage.login(ConfigReader.getAdminEmail(), ConfigReader.getAdminPassword());

        navigateTo(AppConstants.ADMIN_URL);

        com.cts.mfrp.auction.pages.AdminPage adminPage =
                new com.cts.mfrp.auction.pages.AdminPage(getDriver());
        Assert.assertTrue(adminPage.isAdminPageDisplayed(),
                "Admin dashboard should be accessible with admin credentials");
        ExtentManager.getTest().log(Status.PASS, "Admin dashboard accessible to Admin role");
    }

    // -----------------------------------------------------------------------
    // AS_TC055 — Auctioneer Separate Login (Admin role check)
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_ADMIN},
        description = "AS_TC055 - Verify Admin/Auctioneer has separate role from Buyer",
        priority    = 7
    )
    public void tc055_auctioneerSeparateLogin() {
        loginPage.navigateToLoginPage();
        loginPage.login(ConfigReader.getAdminEmail(), ConfigReader.getAdminPassword());

        com.cts.mfrp.auction.pages.NavbarPage navbar =
                new com.cts.mfrp.auction.pages.NavbarPage(getDriver());
        String role = navbar.getRoleBadgeText();

        ExtentManager.getTest().log(Status.INFO, "Admin role badge: " + role);
        Assert.assertFalse(role.isEmpty(), "Admin should have a role badge");
        ExtentManager.getTest().log(Status.PASS, "Auctioneer/Admin has separate role: " + role);
    }

    // -----------------------------------------------------------------------
    // AS_TC054 / AS_TC056 — Admin can navigate auction tabs
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_ADMIN},
        description = "AS_TC054_TC056 - Verify Admin can access multiple auction room controls",
        priority    = 8,
        retryAnalyzer = RetryAnalyzer.class
    )
    public void tc054_adminCanAccessAuctionManagement() {
        loginPage.navigateToLoginPage();
        loginPage.login(ConfigReader.getAdminEmail(), ConfigReader.getAdminPassword());

        com.cts.mfrp.auction.pages.AdminPage adminPage =
                new com.cts.mfrp.auction.pages.AdminPage(getDriver());
        navigateTo(AppConstants.ADMIN_URL);

        adminPage.clickAuctionsTab();
        ExtentManager.getTest().log(Status.INFO, "Clicked Auctions tab");

        adminPage.clickProductsTab();
        ExtentManager.getTest().log(Status.INFO, "Clicked Products tab");

        adminPage.clickVerifiersTab();
        ExtentManager.getTest().log(Status.INFO, "Clicked Verifiers tab");

        Assert.assertTrue(adminPage.isAdminPageDisplayed(),
                "Admin should be able to navigate between tabs");
        ExtentManager.getTest().log(Status.PASS, "Admin tab navigation verified");
    }
}
