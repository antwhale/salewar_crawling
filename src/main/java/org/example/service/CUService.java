package org.example.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.example.entity.Product;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;

public class CUService {
    WebDriver webDriver;
    WebDriverWait webDriverWait;
    JavascriptExecutor javascriptExecutor;

    public static final String CU_URL = "https://cu.bgfretail.com/event/plus.do?category=event&depth2=1&sf=N";

    int currentPage = 1;

    HashSet<Product> allProdBoxes = new HashSet<>();

    public CUService(WebDriver webDriver) {
        this.webDriver = webDriver;
        this.webDriverWait = new WebDriverWait(webDriver, Duration.ofSeconds(30));
        javascriptExecutor = (JavascriptExecutor) webDriver;
    }

    public void fetchSaleInfo() {
        System.out.println("fetchSaleInfo");

        webDriver.get(CU_URL);

        try {
            while(true) {
                //더보기 클릭
                WebElement nextButton = null;
                try {
                    nextButton = webDriverWait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div.prodListBtn > div.prodListBtn-w")));
                } catch (org.openqa.selenium.NoSuchElementException e) {
                    System.out.println("CU No 'next' button found on page " + currentPage + ". Assuming last page.(NoSuchElementException)");
                    break; // Exit the loop if no next button
                } catch (org.openqa.selenium.TimeoutException e) {
                    System.out.println("CU No 'next' button found on page " + currentPage + ". Assuming last page(Timeout).");
                    break;
                }

                if (nextButton != null) {
//                    nextButton.click();
                    javascriptExecutor.executeScript("nextPage(1)");
                    currentPage++;
                    // Optional: Add a short sleep to allow the page to load
                    Thread.sleep(3000);
                } else {
                    break; // Exit the loop if no next button was found
                }
            }

            List<WebElement> prodItems = webDriverWait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.className("prod_item")));
            System.out.println("CU Found " + prodItems.size());


            for (WebElement item : prodItems) {
                try {
                    WebElement titleElement = item.findElement(By.className("prod_text")).findElement(By.tagName("p"));
                    WebElement priceElement = item.findElement(By.className("price")).findElement(By.tagName("strong"));
                    WebElement imgElement = item.findElement(By.className("prod_img")).findElement(By.tagName("img"));
                    WebElement flagBoxElement = item.findElement(By.className("badge"));
                    WebElement flagTextElement = flagBoxElement.findElement(By.tagName("span"));

                    Product product = new Product(imgElement.getAttribute("src"), titleElement.getText(), priceElement.getText() + "원", flagTextElement.getText());
                    System.out.println("Page " + currentPage + " CU Product: " + product.toString());
                    allProdBoxes.add(product);
                } catch (org.openqa.selenium.NoSuchElementException e){
                    System.err.println("Could not find all elements within a prod_box " + ": " + e.getMessage());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            System.out.println("\n---CU All prod_box Information --- " + allProdBoxes.size());

            new Thread(new Runnable() {
                @Override
                public void run() {
                    writeJsonFile();
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    void writeJsonFile() {
        System.out.println("writeJsonFile");

        try {
            // Create ObjectMapper instance
            ObjectMapper objectMapper = new ObjectMapper();

            // Optional: Enable pretty printing for better readability
            objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

            // Define the file to write the JSON data to
            File jsonFile = new File("/Users/boo/IdeaProjects/SaleWarCrawlingProject/CU_Product.json");

            // Write the HashSet of Product objects to the JSON file
            objectMapper.writeValue(jsonFile, allProdBoxes);

            System.out.println("CUService Successfully wrote Product data to " + jsonFile.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("CUService Error writing Product data to JSON file: " + e.getMessage());
        }
    }
}
