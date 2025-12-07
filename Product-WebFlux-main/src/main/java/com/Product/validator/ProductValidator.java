package com.Product.validator;

import com.Product.dto.ProductDto;
import org.springframework.stereotype.Component;

@Component
public class ProductValidator {

    public void validate(ProductDto productDto){
        if(productDto.getName() == null || productDto.getName().isBlank()){
            throw new IllegalArgumentException("Product name is required");
        }

        if(productDto.getPrice() == null || productDto.getPrice() <0){
            throw new IllegalArgumentException(" Product price must be non negative");
        }
    }
}
