package hei.school.demo.dto;

import hei.school.demo.entity.DishTypeEnum;

public class CreateDishRequest {

    private String name;

    private DishTypeEnum dishType;

    private Double price;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DishTypeEnum getDishType() {
        return dishType;
    }

    public void setDishType(DishTypeEnum dishType) {
        this.dishType = dishType;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}