package com.example.product.server;

import com.example.product.repository.ProductRepository;
import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.util.List;
import java.util.Optional;

public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void getProduct(ProductRequest request, StreamObserver<Product> responseObserver) {


        Optional<Product> productOpt = repository.findById(request.getProductId());

        if (productOpt.isPresent()) {
            responseObserver.onNext(productOpt.get());
            responseObserver.onCompleted();
        } else {
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription("Product not found with ID: " + request.getProductId())
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void getAvailableProducts(ProductListRequest request, StreamObserver<ProductListResponse> responseObserver) {
        try {
            List<Product> availableProducts = repository.findAvailable();
            ProductListResponse response = ProductListResponse.newBuilder()
                    .addAllProducts(availableProducts)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Error retrieving available products")
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void streamProducts(ProductListRequest request, StreamObserver<Product> responseObserver) {
        try {
            List<Product> availableProducts = repository.findAvailable();
            for (Product product : availableProducts) {
                responseObserver.onNext(product);
                Thread.sleep(250); // Optional small delay so streaming is clearly observable
            }
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(
                    Status.CANCELLED
                            .withDescription("Stream was interrupted")
                            .asRuntimeException()
            );
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Error streaming products")
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }
}