package com.uilover.project256.domain;

import java.io.Serializable;
import java.util.ArrayList;

public class ItemModel implements Serializable {
    private String id;
    private String title;
    private String address;
    private String description;
    private String duration;
    private String timeTour;
    private String dateTour;
    private String tourGuideName;
    private Object price; // ✅ Đổi thành Object để nhận cả String và int
    private int bed;
    private String distance;
    private double score;
    private double rating;
    private ArrayList<String> pic;
    private ArrayList<String> pics;
    private boolean wifi;
    private boolean guide;

    public ItemModel() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getTimeTour() {
        return timeTour;
    }

    public void setTimeTour(String timeTour) {
        this.timeTour = timeTour;
    }

    public String getDateTour() {
        return dateTour;
    }

    public void setDateTour(String dateTour) {
        this.dateTour = dateTour;
    }

    public String getTourGuideName() {
        return tourGuideName;
    }

    public void setTourGuideName(String tourGuideName) {
        this.tourGuideName = tourGuideName;
    }

    public int getPrice() {
        // ✅ Convert Object về int, xử lý cả String và Integer
        if (price instanceof Integer) {
            return (Integer) price;
        } else if (price instanceof String) {
            try {
                return Integer.parseInt((String) price);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }

    public void setPrice(Object price) {
        this.price = price;
    }

    public int getBed() {
        return bed;
    }

    public void setBed(int bed) {
        this.bed = bed;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public double getScore() {
        return rating > 0 ? rating : score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public ArrayList<String> getPic() {
        return (pics != null && !pics.isEmpty()) ? pics : pic;
    }

    public void setPic(ArrayList<String> pic) {
        this.pic = pic;
    }

    public ArrayList<String> getPics() {
        return pics;
    }

    public void setPics(ArrayList<String> pics) {
        this.pics = pics;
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
}