package testBase;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import org.apache.commons.lang3.RandomStringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Platform;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;

public class BaseClass {

    // WebDriver should be static to share across listeners
    public static WebDriver driver;
    public Logger logger;
    public Properties p;

    // ================= SETUP =================

    @BeforeClass(groups = {"sanity", "regression", "master"})
    @Parameters({ "os", "browser" })
    public void setup(String os, String br) throws IOException {

        // Load config.properties file
        FileReader file = new FileReader("./src/test/resources/config.properties");
        p = new Properties();
        p.load(file);

        // Initialize logger
        logger = LogManager.getLogger(this.getClass());
        
        if(p.getProperty("execution_env").equalsIgnoreCase("remote")) 
        {
        	DesiredCapabilities capabilities = new DesiredCapabilities();
        	
        	if(os.equalsIgnoreCase("windows"))
        	{
        		capabilities.setPlatform(Platform.WIN11);
        	}
        	else if(os.equalsIgnoreCase("linux"))
        	{
        		capabilities.setPlatform(Platform.LINUX);
        	}
        	else
        	{
        		System.out.println("No matching os");
        		return;
        	}
        	
        }
        
        
        logger.info("Logger initialized successfully");
        
        
        switch(br.toLowerCase()) {
        case "chrome" : capabilities.setBrowserName("chrome"); break;
        case "edge" : capabilities.setBrowserName("MicrosoftEdge"); break;
        }

        /*Launch browser
        switch (br.toLowerCase()) {

        case "chrome":
            driver = new ChromeDriver();
            break;

        case "firefox":
            driver = new FirefoxDriver();
            break;

        case "edge":
            driver = new EdgeDriver();
            break;

        default:
            System.out.println("Invalid browser name...");
            return;
        }*/

        driver.manage().deleteAllCookies();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get(p.getProperty("appURL"));
        driver.manage().window().maximize();

        logger.info("Application launched successfully");
    }

    // ================= TEARDOWN =================

    @AfterClass(groups = {"sanity", "regression", "master"})
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            logger.info("Browser closed successfully");
        }
    }

    // ================= RANDOM DATA METHODS =================

    public String randomString() {
	    return UUID.randomUUID().toString().replaceAll("[^A-Za-z]", "").substring(0,5);
	}
	

	public String randomNumber() {
	    long number = ThreadLocalRandom.current().nextLong(1000000000L, 10000000000L);
	    return String.valueOf(number);
	}
	
	public static String randomPassword(int length) {
	    String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+";
	    return ThreadLocalRandom.current()
	            .ints(length, 0, chars.length())
	            .mapToObj(chars::charAt)
	            .map(Object::toString) 
	            .collect(Collectors.joining());
    }

    // ================= SCREENSHOT METHOD =================

    public String captureScreen(String testName) throws IOException {

        // Generate timestamp
        String timeStamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());

        // Take screenshot
        TakesScreenshot ts = (TakesScreenshot) driver;
        File sourceFile = ts.getScreenshotAs(OutputType.FILE);

        // Define target location
        String targetFilePath = System.getProperty("user.dir")
                + "/screenshots/"
                + testName + "_" + timeStamp + ".png";

        File targetFile = new File(targetFilePath);

        // Copy screenshot to destination (Recommended way)
        FileHandler.copy(sourceFile, targetFile);

        // Return path for Extent Report attachment
        return targetFilePath;
    }
}