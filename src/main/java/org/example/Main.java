package org.example;

import org.example.service.CUService;
import org.example.service.GS25Service;
import org.example.service.SevenElevenService;
import org.openqa.selenium.By;
import org.openqa.selenium.Proxy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Optional;

// Press Shift twice to open the Search Everywhere dialog and type `show whitespaces`,
// then press Enter. You can now see whitespace characters in your code.
public class Main {
//    WebDriver driver;
    private WebElement element;
    public static String WEB_DRIVER_ID = "webdriver.chrome.driver";
    public static String WEB_DRIVER_PATH = "/Users/boo/chromedriver-mac-x64/chromedriver";
    public static void main(String[] args) {
        // Press Opt+Enter with your caret at the highlighted text to see how
        // IntelliJ IDEA suggests fixing it.
        System.out.printf("Hello and welcome!'n");

//        System.setProperty(WEB_DRIVER_ID, WEB_DRIVER_PATH);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--remote-allow-origins=*"); // org.openqa.selenium.remote.http.ConnectionFailedException : Unable to establish websocket connection to
        WebDriver driver = new ChromeDriver(options);

        GS25Service gs25Service = new GS25Service(driver);
        gs25Service.fetchSaleInfo();

        CUService cuService = new CUService(driver);
        cuService.fetchSaleInfo();

        SevenElevenService sevenElevenService = new SevenElevenService(driver);
        sevenElevenService.fetchSaleInfo();

        driver.quit();

    }
}