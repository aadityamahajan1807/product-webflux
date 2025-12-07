package com.Product.service;

import com.Product.dto.ProductDto;
import com.Product.exceptions.NotFoundException;
import com.Product.mapper.ProductMapper;
import com.Product.repo.ProductRepository;
import com.Product.wrapper.WrapperRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    private final ProductMapper productMapper;

    public Mono<ProductDto> create(Mono<WrapperRequest<ProductDto>> request){
        return request
                .map(WrapperRequest::getData)
                .map(productMapper::toEntity)
                .flatMap(productRepository::save)
                .map(productMapper::toDto)
                .onErrorResume(e->Mono.error(new RuntimeException("Creation failed")));
    }

    public Flux<ProductDto> getAll(){
        return productRepository.findAll().map(productMapper::toDto);
    }

    public Mono<ProductDto> getById(String id){
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Product not found")))
                .map(productMapper::toDto);
    }

    public Mono<Void> delete(String id){
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Product not found")))
                .flatMap(productRepository::delete);
    }

    public Mono<ProductDto> update(String id, Mono<WrapperRequest<ProductDto>> request) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Product not found")))
                .flatMap(existing -> request.map(WrapperRequest::getData)
                        .map(productMapper::toEntity)
                        .doOnNext(p -> p.setId(id))
                        .flatMap(productRepository::save)
                        .map(productMapper::toDto))
                .onErrorResume(e -> Mono.error(new RuntimeException("Update failed", e)));
    }



}
