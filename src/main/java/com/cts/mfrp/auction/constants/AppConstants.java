package com.cts.mfrp.auction.constants;

public class AppConstants {

    // URLs
    public static final String BASE_URL          = "http://localhost:4200";
    public static final String LOGIN_URL         = BASE_URL + "/login";
    public static final String REGISTER_URL      = BASE_URL + "/register";
    public static final String HOME_URL          = BASE_URL + "/home";
    public static final String WALLET_URL        = BASE_URL + "/wallet";
    public static final String ADMIN_URL         = BASE_URL + "/admin";
    public static final String VERIFIER_URL      = BASE_URL + "/verifier";
    public static final String SUBMIT_PRODUCT_URL = BASE_URL + "/submit-product";
    public static final String SELLER_DASHBOARD_URL = BASE_URL + "/seller-dashboard";
    public static final String BUYER_DASHBOARD_URL  = BASE_URL + "/buyer-dashboard";
    public static final String FORGOT_PASSWORD_URL  = BASE_URL + "/forgot-password";
    public static final String VERIFIER_REGISTER_URL = BASE_URL + "/verifier-register";

    // Timeout constants (seconds)
    public static final int IMPLICIT_WAIT      = 10;
    public static final int EXPLICIT_WAIT      = 20;
    public static final int FLUENT_WAIT        = 30;
    public static final int FLUENT_POLL        = 2;
    public static final int PAGE_LOAD_TIMEOUT  = 30;

    // File paths
    public static final String EXTENT_REPORT_PATH = "test-output/reports/ExtentReport.html";
    public static final String SCREENSHOT_PATH    = "test-output/screenshots/";
    public static final String LOGIN_DATA_PATH    = "src/test/resources/testdata/LoginData.xlsx";
    public static final String CONFIG_PATH        = "src/test/resources/config.properties";

    // Excel sheet names
    public static final String LOGIN_SHEET       = "LoginData";
    public static final String REGISTER_SHEET    = "RegisterData";
    public static final String PRODUCT_SHEET     = "ProductData";
    public static final String WALLET_SHEET      = "WalletData";

    // Browser constants
    public static final String CHROME_BROWSER  = "chrome";
    public static final String FIREFOX_BROWSER = "firefox";
    public static final String EDGE_BROWSER    = "edge";

    // Test groups
    public static final String GROUP_SMOKE       = "smoke";
    public static final String GROUP_REGRESSION  = "regression";
    public static final String GROUP_SANITY      = "sanity";
    public static final String GROUP_LOGIN       = "login";
    public static final String GROUP_AUCTION     = "auction";
    public static final String GROUP_PRODUCT     = "product";
    public static final String GROUP_VERIFIER    = "verifier";
    public static final String GROUP_WALLET      = "wallet";
    public static final String GROUP_PROFILE     = "profile";
    public static final String GROUP_ADMIN       = "admin";

    // Page titles / expected texts
    public static final String LOGIN_PAGE_TITLE       = "AuctionSabha";
    public static final String HOME_PAGE_HEADING      = "Live Auctions";
    public static final String UNDER_REVIEW_STATUS    = "Under Review";
    public static final String APPROVED_STATUS        = "Approved";
    public static final String REJECTED_STATUS        = "Rejected";
    public static final String INVALID_CREDENTIALS_MSG = "Invalid credentials";

    private AppConstants() {}
}
