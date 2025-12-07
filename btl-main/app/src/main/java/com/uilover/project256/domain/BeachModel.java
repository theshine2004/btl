// BeachModel.java
package com.uilover.project256.domain;

import java.io.Serializable;

public class BeachModel implements Serializable {
    private String id;
    private String name;
    private String addressBeach;
    private String addressCity;

    public BeachModel() {
    }

    public BeachModel(String id, String name, String addressBeach, String addressCity) {
        this.id = id;
        this.name = name;
        this.addressBeach = addressBeach;
        this.addressCity = addressCity;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddressBeach() {
        return addressBeach;
    }

    public void setAddressBeach(String addressBeach) {
        this.addressBeach = addressBeach;
    }

    public String getAddressCity() {
        return addressCity;
    }

    public void setAddressCity(String addressCity) {
        this.addressCity = addressCity;
    }

    public String getFullAddress() {
        return addressBeach + ", " + addressCity;
    }
}