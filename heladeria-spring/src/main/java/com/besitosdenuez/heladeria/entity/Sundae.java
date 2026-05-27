package com.besitosdenuez.heladeria.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "SUNDAE")
public class Sundae {
    @Id
    @Column(name = "CUSTOMID")
    private Long customId;

    @Column(name = "SYRUP")
    private String syrup;

    @Column(name = "WHIPPEDCREAM")
    private Integer whippedCream;

    @Column(name = "MIXEABLE")
    private String mixeable;

    @Column(name = "SAUCETOPPING")
    private String sauceTopping;

    @Column(name = "PLACEABLETOPPING")
    private String placeableTopping;

    @Column(name = "POURABLETOPPING")
    private String pourableTopping;

    @Column(name = "MENUITEMID")
    private Long menuItemId;

    public Long getCustomId() {
        return customId;
    }

    public void setCustomId(Long customId) {
        this.customId = customId;
    }

    public String getSyrup() {
        return syrup;
    }

    public void setSyrup(String syrup) {
        this.syrup = syrup;
    }

    public Integer getWhippedCream() {
        return whippedCream;
    }

    public void setWhippedCream(Integer whippedCream) {
        this.whippedCream = whippedCream;
    }

    public String getMixeable() {
        return mixeable;
    }

    public void setMixeable(String mixeable) {
        this.mixeable = mixeable;
    }

    public String getSauceTopping() {
        return sauceTopping;
    }

    public void setSauceTopping(String sauceTopping) {
        this.sauceTopping = sauceTopping;
    }

    public String getPlaceableTopping() {
        return placeableTopping;
    }

    public void setPlaceableTopping(String placeableTopping) {
        this.placeableTopping = placeableTopping;
    }

    public String getPourableTopping() {
        return pourableTopping;
    }

    public void setPourableTopping(String pourableTopping) {
        this.pourableTopping = pourableTopping;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(Long menuItemId) {
        this.menuItemId = menuItemId;
    }
}
