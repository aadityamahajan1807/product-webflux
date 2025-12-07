package com.Product.router;

import com.Product.handler.ProductHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
@RequiredArgsConstructor
public class Router {

    public RouterFunction<ServerResponse> routes(ProductHandler productHandler){
        return RouterFunctions.route()
                .POST("/products", productHandler::create)
                .GET("/products", productHandler::getAll)
                .GET("/products/{id}", productHandler::getById)
                .PUT("/products/{id}", productHandler::update)
                .DELETE("/products/{id}", productHandler::delete)
                .build();
    }
}
