package com.yourcompany.restaurant.dto;

import com.yourcompany.restaurant.entity.Category;
import com.yourcompany.restaurant.entity.Dish;

import java.util.List;

public class DishListDTO {
    private List<Category> categories;
    private List<Dish> dishes;

    public DishListDTO() {
    }

    public DishListDTO(List<Category> categories, List<Dish> dishes) {
        this.categories = categories;
        this.dishes = dishes;
    }

    public List<Category> getCategories() {
        return categories;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
    }

    public List<Dish> getDishes() {
        return dishes;
    }

    public void setDishes(List<Dish> dishes) {
        this.dishes = dishes;
    }
}