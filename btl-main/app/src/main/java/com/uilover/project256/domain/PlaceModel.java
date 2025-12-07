package com.uilover.project256.domain;

import java.io.Serializable;
import java.util.ArrayList;

public class PlaceModel implements Serializable {
    private String id;  // ✅ Đảm bảo có field này
    private String idBeach;
    private String name;
    private String address;
    private String type;
    private String description;
    private double rating;
    private int beds;
    private int totalRooms;
    private int availableRooms;
    private boolean wifi;
    private boolean guide;
    private ArrayList<String> images;
    private ArrayList<String> idImages;

    public PlaceModel() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    // ... các getter/setter khác giữ nguyên ...

    public String getIdBeach() {
        return idBeach;
    }

    public void setIdBeach(String idBeach) {
        this.idBeach = idBeach;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getBeds() {
        return beds;
    }

    public void setBeds(int beds) {
        this.beds = beds;
    }

    public int getTotalRooms() {
        return totalRooms;
    }

    public void setTotalRooms(int totalRooms) {
        this.totalRooms = totalRooms;
    }

    public int getAvailableRooms() {
        return availableRooms;
    }

    public void setAvailableRooms(int availableRooms) {
        this.availableRooms = availableRooms;
    }

    public boolean isWifi() {
        return wifi;
    }

    public void setWifi(boolean wifi) {
        this.wifi = wifi;
    }

    public boolean isGuide() {
        return guide;
    }

    public void setGuide(boolean guide) {
        this.guide = guide;
    }

    public ArrayList<String> getImages() {
        return images;
    }

    public void setImages(ArrayList<String> images) {
        this.images = images;
    }

    public ArrayList<String> getIdImages() {
        return idImages;
    }

    public void setIdImages(ArrayList<String> idImages) {
        this.idImages = idImages;
    }

    public String getTypeName() {
        switch (type != null ? type.toLowerCase() : "") {
            case "villa": return "Biệt thự";
            case "hotel": return "Khách sạn";
            case "apartment": return "Căn hộ";
            case "guesthouse": return "Nhà khách";
            case "camp": return "Lều trại";
            default: return type;
        }
    }
}