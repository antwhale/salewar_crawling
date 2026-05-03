package org.example.entity;

public class Product {
    String img;
    String title;
    String price;
    String saleFlag;

    public Product(String img, String title, String price, String saleFlag) {
        this.img = img;
        this.title = title;
        this.price = price;
        this.saleFlag = saleFlag;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getSaleFlag() {
        return saleFlag;
    }

    public void setSaleFlag(String saleFlag) {
        this.saleFlag = saleFlag;
    }

    @Override
    public String toString() {
        return "Product{" +
                "img='" + img + '\'' +
                ", title='" + title + '\'' +
                ", price='" + price + '\'' +
                ", saleFlag='" + saleFlag + '\'' +
                '}';
    }
}
