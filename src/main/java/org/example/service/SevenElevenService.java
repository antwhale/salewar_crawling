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

public class SevenElevenService {
    public static final String Seven_Eleven_URL = "https://www.7-eleven.co.kr/product/presentList.asp";

    WebDriver webDriver;
    WebDriverWait webDriverWait;
    JavascriptExecutor javascriptExecutor;

    int currentPage = 1;
    HashSet<Product> allProdBoxes = new HashSet<>();
    public SevenElevenService(WebDriver webDriver) {
        this.webDriver = webDriver;
        this.webDriverWait = new WebDriverWait(webDriver, Duration.ofSeconds(30));
        javascriptExecutor = (JavascriptExecutor) webDriver;
    }

    public void fetchSaleInfo() {
        System.out.println("fetchSaleInfo");

        webDriver.get(Seven_Eleven_URL);

        try {
            //원플러스원 제품 가져오기
            fetchItems(1);

            System.out.println("\n---SevenEleven 1+1 prod_box Information --- " + allProdBoxes.size());

            //투플러스원 버튼 클릭
            WebElement twoPlusOneButton = null;
            try {
                WebElement ulElement = webDriverWait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div.wrap_tab")));
                javascriptExecutor.executeScript("fncTab('2');");
//                List<WebElement> liElements = ulElement.findElements(By.tagName("li"));
//                twoPlusOneButton = liElements.get(1);
//                twoPlusOneButton.click();
            } catch (org.openqa.selenium.NoSuchElementException e) {
                e.printStackTrace();
                System.out.println("2+1 버튼 찾는데 에러 발생");
                return;
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("2+1 버튼 찾는데 에러 발생");
                return;
            }

            //투플러스원 제품 가져오기
            currentPage = 0;
            fetchItems(2);

            System.out.println("\n---SevenEleven all prod_box Information --- " + allProdBoxes.size());

            new Thread(new Runnable() {
                @Override
                public void run() {
                    writeJsonFile();
                }
            }).start();

        } catch(Exception e) {
            System.err.println("An SevenElevenService error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void fetchItems(int type) throws InterruptedException {
        System.out.println("fetchItems, type: " + type);

        while (true) {
            //더 보기 버튼 계속 눌러서 전체 아이템 노출
            WebElement nextButton = null;
            try {
                nextButton = webDriverWait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("li.btn_more")));
            } catch (org.openqa.selenium.NoSuchElementException e) {
                System.out.println("SevenEleven No 'next' button found on page " + currentPage + ". Assuming last page.(NoSuchElementException)");
                break; // Exit the loop if no next button
            } catch (org.openqa.selenium.TimeoutException e) {
                System.out.println("SevenEleven No 'next' button found on page " + currentPage + ". Assuming last page(Timeout).");
                break;
            }

            if (nextButton != null) {
//                    nextButton.click();
                if(type == 1) {
                    javascriptExecutor.executeScript("fncMore('1');");
                } else {
                    javascriptExecutor.executeScript("fncMore('2');");
                }
                currentPage++;

                //세븐일레븐 목록 끝가지 스크롤 내렸는데도 More 버튼 있는 경우 있음
                if(currentPage > 100) break;

                // Optional: Add a short sleep to allow the page to load
                Thread.sleep(3000);
            } else {
                break; // Exit the loop if no next button was found
            }
        }

        //1+1 아이템 정보 추출
        WebElement unorderList = webDriverWait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#listUl")));
        List<WebElement> prodItems = unorderList.findElements(By.tagName("li"));
        System.out.println("SevenEleven Found " + prodItems.size());

        //첫번째 항목은 아이템정보 없기때문에 제거
        prodItems.remove(0);

        for (WebElement item : prodItems) {
            try {
//                WebElement titleElement = item.findElement(By.cssSelector("div.name"));
                WebElement titleElement = item.findElement(By.className("name"));
                WebElement priceElement = item.findElement(By.className("price")).findElement(By.tagName("span"));
                WebElement imgElement = item.findElement(By.className("pic_product")).findElement(By.tagName("img"));
                WebElement flagBoxElement = item.findElement(By.className("tag_list_01"));
                WebElement flagTextElement = flagBoxElement.findElement(By.cssSelector("li:first-child"));

                Product product = new Product(imgElement.getAttribute("src"), titleElement.getText(), priceElement.getText() + "원", flagTextElement.getText());
                System.out.println("Page " + currentPage + " SevenEleven Product: " + product.toString());
                allProdBoxes.add(product);
            } catch (org.openqa.selenium.NoSuchElementException e) {
                System.err.println("Could not find all elements within a prod_box " + ": " + e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();

            }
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
            File jsonFile = new File("/Users/boo/IdeaProjects/SaleWarCrawlingProject/SevenEleven_Product.json");

            // Write the HashSet of Product objects to the JSON file
            objectMapper.writeValue(jsonFile, allProdBoxes);

            System.out.println("SevenElevenService Successfully wrote Product data to " + jsonFile.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("SevenElevenService Error writing Product data to JSON file: " + e.getMessage());
        }
    }

//
}
