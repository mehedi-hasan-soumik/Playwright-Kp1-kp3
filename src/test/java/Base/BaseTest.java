package Base;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.Tracing.StartOptions;
import com.microsoft.playwright.Video;

import Utils.ConfigReader;
import Utils.ExtentManager;
import Utils.ScreenshotAndVideoRecordingUtil;

public class BaseTest {

    protected static ThreadLocal<Playwright> tlPlaywright = new ThreadLocal<>();
    protected static ThreadLocal<Browser> tlBrowser = new ThreadLocal<>();
    protected static ThreadLocal<BrowserContext> tlContext = new ThreadLocal<>();
    protected static ThreadLocal<Page> tlPage = new ThreadLocal<>();

    protected Properties prop;
    protected ExtentReports extent;
    protected ExtentTest test;

    public Page getPage() {
        return tlPage.get();
    }

    public BrowserContext getContext() {
        return tlContext.get();
    }

    @BeforeMethod
    public void setUp(Method method) {
        prop = ConfigReader.init_prop();

        extent = ExtentManager.getInstance();
        test = extent.createTest(method.getName());

        Playwright playwright = Playwright.create();
        tlPlaywright.set(playwright);

        String browserName = prop.getProperty("browser").trim();
        boolean isHeadless = Boolean.parseBoolean(prop.getProperty("headless"));
        int slowMo = Integer.parseInt(prop.getProperty("slowmo"));

        Browser browser;
        switch (browserName.toLowerCase()) {
            case "chromium":
                browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(isHeadless).setSlowMo(slowMo));
                break;
            case "firefox":
                browser = playwright.firefox().launch(new BrowserType.LaunchOptions().setHeadless(isHeadless).setSlowMo(slowMo));
                break;
            case "webkit":
                browser = playwright.webkit().launch(new BrowserType.LaunchOptions().setHeadless(isHeadless).setSlowMo(slowMo));
                break;
            default:
                browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(isHeadless));
                break;
        }
        tlBrowser.set(browser);

        String authUser = prop.getProperty("auth.username");
        String authPass = prop.getProperty("auth.password");

        //It's hold settings for new session:
        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions();

        Path videoDir = Paths.get("test-output/videos");

        try {
            Files.createDirectories(videoDir);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create video directory", e);
        }

        contextOptions.setRecordVideoDir(videoDir);
        contextOptions.setRecordVideoSize(1280, 720);
       // contextOptions.setGeolocation(11.77, 22.77);

        //contextOptions.setPermissions(Arrays.asList("geilocation"));
//        contextOptions.setPermissions(Arrays.asList(
//            "camera",
//            "notifications",
//            "microphone"
//        ));

        //contextOptions.setViewportSize(400, 400);
        //contextOptions.setLocale("en-Us");
       // contextOptions.setTimezoneId("Asia/Dhaka");

        Browser.NewContextOptions mobileContextOptions = new Browser.NewContextOptions();
        mobileContextOptions.setUserAgent("Custome Mobile");
        mobileContextOptions.setViewportSize(300, 520);
        mobileContextOptions.setDeviceScaleFactor(3);
        mobileContextOptions.setIsMobile(true);
        mobileContextOptions.setHasTouch(true);

        if (authUser != null && !authUser.trim().isEmpty() && authPass != null) {
            contextOptions.setHttpCredentials(new com.microsoft.playwright.options.HttpCredentials(authUser.trim(), authPass));
            test.info("Basic Authentication credentials configured for the browser context.");
        }

        //It's actually created contex using those settings.
        BrowserContext context = browser.newContext(contextOptions);
        tlContext.set(context);

        context.tracing().start(
            new StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true)
        );

        Page page = context.newPage();
        tlPage.set(page);

        int timeout = Integer.parseInt(prop.getProperty("timeout"));
        page.setDefaultTimeout(timeout);

        String baseURL = prop.getProperty("url");
        page.navigate(baseURL);

        test.info("Browser (" + browserName + ") launched and navigated to: " + baseURL);
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        Page page = tlPage.get();
        BrowserContext context = tlContext.get();
        Browser browser = tlBrowser.get();
        Playwright playwright = tlPlaywright.get();

        Video video = null;
        boolean traceStopped = false;

        try {
            if (page != null) {
                video = page.video();
            }

            if (result.getStatus() == ITestResult.FAILURE) {
                test.fail(result.getThrowable());

                if (page != null && !page.isClosed()) {
                    String base64Screenshot =
                        ScreenshotAndVideoRecordingUtil.takeScreenshot(
                            page, result.getName()
                        );

                    test.fail(
                        "Failure Screenshot",
                        MediaEntityBuilder
                            .createScreenCaptureFromBase64String(base64Screenshot)
                            .build()
                    );
                }

                if (context != null) {
                    Path tracePath = Paths.get(
                        "traces",
                        result.getName() + "-trace.zip"
                    );
                    Files.createDirectories(tracePath.getParent());

                    context.tracing().stop(
                        new Tracing.StopOptions().setPath(tracePath)
                    );
                    traceStopped = true;

                    test.info("Trace saved: " + tracePath.toAbsolutePath());
                }
            } else if (result.getStatus() == ITestResult.SUCCESS) {
                test.pass("Test Passed Successfully");
            } else if (result.getStatus() == ITestResult.SKIP) {
                test.skip("Test Skipped");
            }

        } catch (Exception e) {
            System.err.println(
                "Error during reporting or artifact preparation: " + e.getMessage()
            );
        } finally {
            if (context != null && !traceStopped) {
                try {
                    context.tracing().stop();
                } catch (Exception e) {
                    System.err.println("Error stopping trace: " + e.getMessage());
                }
            }

            if (page != null) {
                try {
                    if (!page.isClosed()) {
                        page.close();
                    }
                } catch (Exception e) {
                    System.err.println("Error closing page: " + e.getMessage());
                }
            }

            if (context != null) {
                try {
                    context.close();
                } catch (Exception e) {
                    System.err.println("Error closing context: " + e.getMessage());
                }
            }

            if (video != null && result.getStatus() == ITestResult.FAILURE) {
                try {
                    Path videoPath = Paths.get(
                        "test-output",
                        "videos",
                        result.getName() + ".webm"
                    );
                    Files.createDirectories(videoPath.getParent());

                    video.saveAs(videoPath);
                    test.info("Failure video saved: " + videoPath.toAbsolutePath());
                } catch (Exception e) {
                    System.err.println("Error saving failure video: " + e.getMessage());
                }
            } else if (video != null) {
                try {
                    video.delete();
                } catch (Exception e) {
                    System.err.println("Error deleting video: " + e.getMessage());
                }
            }

            if (browser != null) {
                try {
                    browser.close();
                } catch (Exception e) {
                    System.err.println("Error closing browser: " + e.getMessage());
                }
            }

            if (playwright != null) {
                try {
                    playwright.close();
                } catch (Exception e) {
                    System.err.println("Error closing Playwright: " + e.getMessage());
                }
            }

            tlPage.remove();
            tlContext.remove();
            tlBrowser.remove();
            tlPlaywright.remove();

            if (extent != null) {
                extent.flush();
            }
        }
    }
}