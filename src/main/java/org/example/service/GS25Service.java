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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public class GS25Service {
    WebDriver webDriver;
    WebDriverWait webDriverWait;
    JavascriptExecutor javascriptExecutor;
    public static final String GS25URL = "http://gs25.gsretail.com/gscvs/ko/products/event-goods#;";

    int currentPage = 1;
//    List<Product> allProdBoxes = new ArrayList<>();
    HashSet<Product> allProdBoxes = new HashSet<>();
    public GS25Service(WebDriver webDriver) {
        this.webDriver = webDriver;
        this.webDriverWait = new WebDriverWait(webDriver, Duration.ofSeconds(30));
        javascriptExecutor = (JavascriptExecutor) webDriver;
    }

    public void fetchSaleInfo(){
        System.out.println("fetchSaleInfo");

        webDriver.get(GS25URL);

        try {
            WebElement allButton = webDriverWait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#TOTAL")));
            allButton.click();
            Thread.sleep(3000);

            while (true) {
                List<WebElement> currentPageProdBoxes = webDriverWait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.className("prod_box")));
                System.out.println("GS25 Found " + currentPageProdBoxes.size() + " prod_box elements on page " + currentPage);

                //인덱스 0, 1, 2인 아이템은 삭제
                currentPageProdBoxes.remove(0);
                currentPageProdBoxes.remove(0);
                currentPageProdBoxes.remove(0);

                for (WebElement item : currentPageProdBoxes) {
                    try {
                        WebElement titleElement = item.findElement(By.className("tit"));
                        WebElement priceElement = item.findElement(By.className("price"));
                        WebElement imgElement = item.findElement(By.className("img")).findElement(By.tagName("img"));
                        WebElement flagBoxElement = item.findElement(By.className("flag_box"));
                        WebElement flagTextElement = flagBoxElement.findElement(By.tagName("p")).findElement(By.tagName("span"));

                        Product product = new Product(imgElement.getAttribute("src"), titleElement.getText(), priceElement.getText(), flagTextElement.getText());
                        System.out.println("Page " + currentPage + " GS25 Product: " + product.toString());

                        if(!Objects.equals(product.getTitle(), "")) {
                            allProdBoxes.add(product);
                        }
                    } catch (org.openqa.selenium.NoSuchElementException e){
                        System.err.println("Could not find all elements within a prod_box on page " + currentPage + ": " + e.getMessage());
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }

                WebElement nextButton = null;
                try {
//                    nextButton = webDriverWait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div.paging > a.next")));
//                    nextButton = webDriverWait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div.paging > a.next")));
                    nextButton = webDriverWait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div.paging > a.next[title='다음 페이지 보기']")));
                } catch (org.openqa.selenium.NoSuchElementException e) {
                    System.out.println("No 'next' button found on page " + currentPage + ". Assuming last page.");
                    break; // Exit the loop if no next button
                }

                // If the "next" button is found, click it
                if (nextButton != null) {
//                    nextButton.click();
                    javascriptExecutor.executeScript("goodsPageController.moveControl(1)");
                    currentPage++;
                    // Optional: Add a short sleep to allow the page to load
                    Thread.sleep(3000);
                } else {
                    break; // Exit the loop if no next button was found
                }

                // Optional: Add a maximum page limit to prevent infinite loops
                if (currentPage > 228) { // Example limit
                    System.out.println("Reached maximum page limit. Stopping.");
                    break;
                }
            }

            System.out.println("\n--- All prod_box Information --- " + allProdBoxes.size());
//            for (Product productInfo : allProdBoxes) {
//                System.out.println("Image URL: " + productInfo.getImg());
//                System.out.println("Title: " + productInfo.getTitle());
//                System.out.println("Price: " + productInfo.getPrice());
//                System.out.println("SaleFlg: " + productInfo.getSaleFlag());
//                System.out.println("-----------------------------");
//            }

            new Thread(new Runnable() {
                @Override
                public void run() {
                    writeJsonFile();
                }
            }).start();


        } catch (Exception e) {
            System.err.println("An GS25Service error occurred: " + e.getMessage());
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
            File jsonFile = new File("/Users/boo/IdeaProjects/SaleWarCrawlingProject/GS25_Product.json");

            // Write the HashSet of Product objects to the JSON file
            objectMapper.writeValue(jsonFile, allProdBoxes);

            System.out.println("GS25Service Successfully wrote Product data to " + jsonFile.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("GS25Service Error writing Product data to JSON file: " + e.getMessage());
        }
    }
}

