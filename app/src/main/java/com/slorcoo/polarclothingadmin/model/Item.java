package com.slorcoo.polarclothingadmin.model;

public class Item {
    private String name, color, size,prize,imageId;

    public Item(String name, String color, String size, String prize,String imageId) {
        this.name = name;
        this.color = color;
        this.size = size;
        this.prize = prize;
        this.imageId=imageId;
    }

    public String getImageId() {
        return imageId;
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
    }

    public Item(){}
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getPrize() {
        return prize;
    }

    public void setPrize(String prize) {
        this.prize = prize;
    }
}
