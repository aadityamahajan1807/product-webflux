package com.Product.enricher;

import com.Product.dto.ProductDto;
import org.springframework.stereotype.Component;

@Component
public class ProductEnricher {

    public ProductDto enrich(ProductDto productDto){
        if(productDto.getName() != null){
            productDto.setName(productDto.getName().trim());
        }
        return productDto;
    }
}
