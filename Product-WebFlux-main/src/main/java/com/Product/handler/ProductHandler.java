package com.Product.handler;

import com.Product.dto.ProductDto;
import com.Product.enricher.ProductEnricher;
import com.Product.service.ProductService;
import com.Product.validator.ProductValidator;
import com.Product.wrapper.WrapperRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ProductHandler {


    private final ProductService productService;
    private final ProductValidator productValidator;
    private final ProductEnricher productEnricher;

    public Mono<ServerResponse> create(ServerRequest serverRequest){
        return serverRequest.bodyToMono(new ParameterizedTypeReference<WrapperRequest<ProductDto>>() {})
                .map(WrapperRequest::getData)
                .doOnNext(productValidator::validate)
                .map(productEnricher::enrich)
                .map(data -> WrapperRequest.<ProductDto>builder().data(data).build())
                .flatMap(w -> productService.create(Mono.just(w)))
                .flatMap(dto -> ServerResponse.ok().bodyValue(dto));
    }

    public Mono<ServerResponse> getAll(ServerRequest serverRequest){
        return ServerResponse.ok().body(productService.getAll(),ProductDto.class);
    }
    public Mono<ServerResponse> getById(ServerRequest request) {
        return productService.getById(request.pathVariable("id"))
                .flatMap(dto -> ServerResponse.ok().bodyValue(dto));
    }

    public Mono<ServerResponse> update(ServerRequest request) {
        String id = request.pathVariable("id");
        return request.bodyToMono(new ParameterizedTypeReference<WrapperRequest<ProductDto>>() {})
                .map(WrapperRequest::getData)
                .doOnNext(productValidator::validate)
                .map(productEnricher::enrich)
                .map(data -> WrapperRequest.<ProductDto>builder().data(data).build())
                .flatMap(w -> productService.update(id, Mono.just(w)))
                .flatMap(dto -> ServerResponse.ok().bodyValue(dto));
    }

    public Mono<ServerResponse> delete(ServerRequest request) {
        return productService.delete(request.pathVariable("id"))
                .then(ServerResponse.noContent().build());
    }

}
