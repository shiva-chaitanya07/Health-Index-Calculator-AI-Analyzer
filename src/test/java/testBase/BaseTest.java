package testBase;

import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Platform;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.*;
import pages.HomePage;
import pages.TopNavigation;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Properties;

public class BaseTest {
    public WebDriver driver;
    protected String baseUrl="https://hackvyatharth.github.io/Vitalguard_Team_Vanguardians/";
    public Logger logger;
    public Properties p;



    @Parameters({"os","browser"})
    @BeforeMethod(alwaysRun = true, groups = {"Sanity","Regression","Master"})
    public void setUp(@Optional("windows") String os,
                      @Optional("chrome") String browser) throws IOException {

        FileReader file = new FileReader(System.getProperty("user.dir")
                + "/src/test/resources/config.properties");
        p = new Properties();
        p.load(file);

        logger = LogManager.getLogger(this.getClass());

        if (p.getProperty("execution_env").equalsIgnoreCase("remote")) {
            URL gridUrl = new URL("http://localhost:4444/wd/hub");
            switch (browser.toLowerCase()) {
                case "chrome": {
                    ChromeOptions options = new ChromeOptions();
//                    options.addArguments("--headless=new");
                    options.addArguments("--window-size=1920,1080",
                            "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
                    // options.setPlatformName(os.equalsIgnoreCase("windows") ? "Windows" : "macOS");
                    driver = new RemoteWebDriver(gridUrl, options);
                    break;
                }
                case "edge": {
                    EdgeOptions options = new EdgeOptions();
//                    options.addArguments("--headless=new");

                    options.addArguments( "--window-size=1920,1080",
                            "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
                    // options.setPlatformName(os.equalsIgnoreCase("windows") ? "Windows" : "macOS");
                    driver = new RemoteWebDriver(gridUrl, options);
                    break;
                }
                default:
                    System.out.println("No matching browser");
                    return;
            }
        } else if (p.getProperty("execution_env").equalsIgnoreCase("local")) {
            switch (browser.toLowerCase()) {
                case "chrome": {
                    ChromeOptions options = new ChromeOptions();
//                    options.addArguments("--headless=new");
                    options.addArguments("--window-size=1920,1080",
                            "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
                    driver = new ChromeDriver(options);
                    break;
                }
                case "edge": {
                    EdgeOptions options = new EdgeOptions();
//                    options.addArguments("--headless=new");
                    options.addArguments("--window-size=1920,1080",
                            "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
                    driver = new EdgeDriver(options);
                    break;
                }
                default:
                    System.out.println("Invalid browser name..");
                    return;
            }
        } else {
            throw new IllegalArgumentException("Unknown execution_env: " + p.getProperty("execution_env"));
        }

        driver.manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080)); // ensures layout consistency
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
        driver.get(p.getProperty("appUrl"));
    }



    @AfterMethod(alwaysRun = true,groups = {"Sanity","Regression","Master"})
    public void tearDown() {
//        try{
//            if (driver != null) {
//                driver.quit();
//            }
//        } catch (RuntimeException e) {
//            throw new RuntimeException(e);
//        }
        if(driver!=null){
            driver.quit();

        }


    }

    public String captureScreen(String name) throws IOException{
        String timeStamp=new SimpleDateFormat("yyyyMMddhhmmss").format(new Date());

        TakesScreenshot takesScreenshot=(TakesScreenshot) driver;
        File sourceFile=takesScreenshot.getScreenshotAs(OutputType.FILE);

        String targetFilePath=System.getProperty("user.dir")+"\\screenshots\\"+name+ "_"+ timeStamp +".png";
        File targetFile=new File(targetFilePath);
//        Allure.addAttachment();
        sourceFile.renameTo(targetFile);
  return targetFilePath;
    }


}
