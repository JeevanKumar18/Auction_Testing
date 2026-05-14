package com.cts.mfrp.auction.base;

import com.cts.mfrp.auction.constants.AppConstants;
import com.cts.mfrp.auction.utils.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BaseTest is the foundation for all test classes.
 *
 * Demonstrates:
 *  - Desired Capabilities via ChromeOptions
 *  - ThreadLocal WebDriver for parallel execution
 *  - ImplicitWait, ExplicitWait (WebDriverWait), FluentWait
 *  - JavascriptExecutor for advanced interactions
 *  - WebDriver Actions
 *  - Screenshot capture
 *  - Multiple window handling helpers
 *  - Frame switching helpers
 */
public class BaseTest {

    private static final Logger logger = LogManager.getLogger(BaseTest.class);

    // ThreadLocal ensures each parallel thread has its own WebDriver instance
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    // -----------------------------------------------------------------------
    // Driver lifecycle
    // -----------------------------------------------------------------------

    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        logger.info("=== AuctionSabha Automation Suite Starting ===");
        logger.info("Browser: {} | Base URL: {} | Headless: {}",
                ConfigReader.getBrowser(), ConfigReader.getBaseUrl(), ConfigReader.isHeadless());
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        WebDriver driver = createDriver();
        driverThreadLocal.set(driver);

        // Implicit Wait - applied globally to all element lookups
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(AppConstants.IMPLICIT_WAIT));
        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(AppConstants.PAGE_LOAD_TIMEOUT));

        driver.manage().window().maximize();
        logger.info("WebDriver initialised for thread: {}", Thread.currentThread().getId());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove();
            logger.info("WebDriver closed for thread: {}", Thread.currentThread().getId());
        }
    }

    @AfterSuite(alwaysRun = true)
    public void suiteTearDown() {
        logger.info("=== AuctionSabha Automation Suite Finished ===");
    }

    // -----------------------------------------------------------------------
    // Driver factory
    // -----------------------------------------------------------------------

    private WebDriver createDriver() {
        String browser = ConfigReader.getBrowser().toLowerCase();
        return switch (browser) {
            case AppConstants.FIREFOX_BROWSER -> createFirefoxDriver();
            case AppConstants.EDGE_BROWSER    -> createEdgeDriver();
            default                           -> createChromeDriver();
        };
    }

    /**
     * Creates ChromeDriver with DesiredCapabilities (ChromeOptions).
     * Demonstrates: Desired capabilities, headless mode, download config.
     */
    private WebDriver createChromeDriver() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        // Suppress the "Chrome is being controlled by automated software" infobar
        // --disable-infobars no longer works in modern Chrome; use these instead:
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", List.of("enable-automation"));
        options.setExperimentalOption("useAutomationExtension", false);
        // Suppress Chrome weak-password / password-leak alert bubble
        options.addArguments("--disable-features=PasswordCheck,SafeBrowsingPasswordProtectionV2,PasswordLeakDetection");

        if (ConfigReader.isHeadless()) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }

        // Configure download directory via Chrome preferences
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_settings.popups", 0);
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);

        // Capability: accept insecure certs
        options.setAcceptInsecureCerts(true);

        logger.info("Chrome driver created. Headless: {}", ConfigReader.isHeadless());
        return new ChromeDriver(options);
    }

    private WebDriver createFirefoxDriver() {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        if (ConfigReader.isHeadless()) {
            options.addArguments("--headless");
        }
        options.setAcceptInsecureCerts(true);
        logger.info("Firefox driver created");
        return new FirefoxDriver(options);
    }

    private WebDriver createEdgeDriver() {
        WebDriverManager.edgedriver().setup();
        logger.info("Edge driver created");
        return new EdgeDriver();
    }

    // -----------------------------------------------------------------------
    // Static accessor (used by ScreenshotUtils and page objects)
    // -----------------------------------------------------------------------

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    // -----------------------------------------------------------------------
    // Explicit Wait helpers
    // -----------------------------------------------------------------------

    /** Returns a WebDriverWait configured with the default explicit timeout. */
    public WebDriverWait getWait() {
        return new WebDriverWait(getDriver(),
                Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
    }

    public WebElement waitForVisibility(By locator) {
        return getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForClickability(By locator) {
        return getWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    public boolean waitForUrlContains(String fragment) {
        return getWait().until(ExpectedConditions.urlContains(fragment));
    }

    // -----------------------------------------------------------------------
    // Fluent Wait - polls every N seconds, ignores NoSuchElementException
    // -----------------------------------------------------------------------

    /**
     * FluentWait: retries until the element is visible, polling every 2 s,
     * ignoring NoSuchElementException and StaleElementReferenceException.
     */
    public WebElement fluentWaitForElement(By locator) {
        FluentWait<WebDriver> fluentWait = new FluentWait<>(getDriver())
                .withTimeout(Duration.ofSeconds(AppConstants.FLUENT_WAIT))
                .pollingEvery(Duration.ofSeconds(AppConstants.FLUENT_POLL))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
        return fluentWait.until(driver -> driver.findElement(locator));
    }

    // -----------------------------------------------------------------------
    // JavascriptExecutor helpers
    // -----------------------------------------------------------------------

    public JavascriptExecutor getJs() {
        return (JavascriptExecutor) getDriver();
    }

    /** Scrolls the given element into viewport using JavascriptExecutor. */
    public void scrollToElement(WebElement element) {
        getJs().executeScript("arguments[0].scrollIntoView({behavior:'smooth',block:'center'});",
                element);
    }

    /** Clicks via JS — useful when normal click is intercepted. */
    public void jsClick(WebElement element) {
        getJs().executeScript("arguments[0].click();", element);
    }

    /** Highlights an element briefly (useful for debugging / demos). */
    public void highlightElement(WebElement element) {
        String originalStyle = element.getAttribute("style");
        getJs().executeScript(
                "arguments[0].setAttribute('style','border:3px solid red;');", element);
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
        getJs().executeScript(
                "arguments[0].setAttribute('style',arguments[1]);", element, originalStyle);
    }

    /** Scrolls to the bottom of the page. */
    public void scrollToBottom() {
        getJs().executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    // -----------------------------------------------------------------------
    // WebDriver Actions
    // -----------------------------------------------------------------------

    public Actions getActions() {
        return new Actions(getDriver());
    }

    /** Hovers over an element using Actions. */
    public void hoverOver(WebElement element) {
        getActions().moveToElement(element).perform();
    }

    /** Double-clicks an element using Actions. */
    public void doubleClick(WebElement element) {
        getActions().doubleClick(element).perform();
    }

    /** Right-clicks (context menu) an element using Actions. */
    public void rightClick(WebElement element) {
        getActions().contextClick(element).perform();
    }

    /** Drag and drop from source to target using Actions. */
    public void dragAndDrop(WebElement source, WebElement target) {
        getActions().dragAndDrop(source, target).perform();
    }

    // -----------------------------------------------------------------------
    // Multiple Windows & Frames
    // -----------------------------------------------------------------------

    /** Switches WebDriver focus to a newly opened window/tab. */
    public void switchToNewWindow(String originalHandle) {
        for (String handle : getDriver().getWindowHandles()) {
            if (!handle.equals(originalHandle)) {
                getDriver().switchTo().window(handle);
                logger.info("Switched to window: {}", handle);
                return;
            }
        }
        throw new RuntimeException("No new window found to switch to");
    }

    /** Switches back to the original window. */
    public void switchToWindow(String handle) {
        getDriver().switchTo().window(handle);
        logger.info("Switched to window: {}", handle);
    }

    /** Stores and returns the current (main) window handle. */
    public String getMainWindowHandle() {
        return getDriver().getWindowHandle();
    }

    /** Switches to an iframe by its index. */
    public void switchToFrame(int index) {
        getDriver().switchTo().frame(index);
        logger.info("Switched to frame index: {}", index);
    }

    /** Switches to an iframe by its name or id attribute. */
    public void switchToFrame(String nameOrId) {
        getDriver().switchTo().frame(nameOrId);
        logger.info("Switched to frame: {}", nameOrId);
    }

    /** Switches to an iframe by WebElement reference. */
    public void switchToFrame(WebElement frameElement) {
        getDriver().switchTo().frame(frameElement);
        logger.info("Switched to frame element");
    }

    /** Returns to the top-level document from inside a frame. */
    public void switchToDefaultContent() {
        getDriver().switchTo().defaultContent();
        logger.info("Switched back to default content");
    }

    // -----------------------------------------------------------------------
    // Navigation helpers
    // -----------------------------------------------------------------------

    public void navigateTo(String url) {
        getDriver().get(url);
        logger.info("Navigated to: {}", url);
    }

    public String getCurrentUrl() {
        return getDriver().getCurrentUrl();
    }

    public String getPageTitle() {
        return getDriver().getTitle();
    }

    public void refreshPage() {
        getDriver().navigate().refresh();
    }
}
