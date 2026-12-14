package com.example.product.client;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

/**
 * TODO: Connect to localhost:9090 using a ManagedChannel and generated stub(s).
 * Implement the unary calls, NOT_FOUND handling, a two-second deadline,
 * server-streaming consumption and graceful channel shutdown.
 */
public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        // TODO: Create ManagedChannel.
        // TODO: Create generated blocking/asynchronous stub(s).
        // TODO: Test GetProduct and GetAvailableProducts.
        // TODO: Test NOT_FOUND and withDeadlineAfter(2, TimeUnit.SECONDS).
        // TODO: Consume StreamProducts and display products as they arrive.
        // TODO: Shut down the channel in a finally block.

        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        try {
            ProductServiceGrpc.ProductServiceBlockingStub blockingStub =
                    ProductServiceGrpc.newBlockingStub(channel);

            // Task 4.1: Unary RPC calls for at least three existing product IDs
            System.out.println("=== Task 4.1: Unary GetProduct Calls ===");
            int[] productIds = {101, 103, 107};
            for (int id : productIds) {
                Product product = blockingStub.getProduct(
                        ProductRequest.newBuilder().setProductId(id).build()
                );
                displayProduct(product);
            }

            // Task 4.1: GetAvailableProducts
            System.out.println("\n=== Task 4.1: GetAvailableProducts ===");
            ProductListResponse availableResponse = blockingStub.getAvailableProducts(
                    ProductListRequest.newBuilder().build()
            );
            for (Product product : availableResponse.getProductsList()) {
                displayProduct(product);
            }

            // Task 4.2: Error handling (NOT_FOUND)
            System.out.println("\n=== Task 4.2: NOT_FOUND Error Handling ===");
            try {
                blockingStub.getProduct(ProductRequest.newBuilder().setProductId(999).build());
            } catch (StatusRuntimeException e) {
                System.out.println("Expected error caught -> Status: " + e.getStatus().getCode()
                        + " | Message: " + e.getStatus().getDescription());
            }

            // Task 4.3: Deadline (2 seconds)
            System.out.println("\n=== Task 4.3: 2-Second Deadline Call ===");
            try {
                Product product = blockingStub
                        .withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(ProductRequest.newBuilder().setProductId(101).build());
                System.out.println("Succeeded within deadline: " + product.getName());
            } catch (StatusRuntimeException e) {
                System.out.println("Deadline exceeded -> Status: " + e.getStatus().getCode());
            }

            // Task 4.4: Server streaming
            System.out.println("\n=== Task 4.4: Server Streaming (StreamProducts) ===");
            Iterator<Product> productIterator = blockingStub.streamProducts(
                    ProductListRequest.newBuilder().build()
            );
            while (productIterator.hasNext()) {
                Product streamedProduct = productIterator.next();
                System.out.print("[Streamed] ");
                displayProduct(streamedProduct);
            }

            // Task 5.1: Serialize and deserialize
            System.out.println("\n=== Task 5.1: Serialization & Deserialization ===");
            ProductRequest request = ProductRequest.newBuilder()
                    .setProductId(150)
                    .build();
            byte[] data = request.toByteArray();

            StringBuilder hexBuilder = new StringBuilder();
            for (byte value : data) {
                hexBuilder.append(String.format("%02X ", value & 0xFF));
            }
            System.out.println("Hex bytes: " + hexBuilder.toString().trim());

            ProductRequest parsedRequest = ProductRequest.parseFrom(data);
            System.out.println("Decoded productId: " + parsedRequest.getProductId());

        } finally {
            channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    private static void displayProduct(Product product) {
        System.out.printf("ID: %d | Name: %s | Category: %s | Price: $%.2f | Available: %b | Rating: %.1f%n",
                product.getProductId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getAvailable(),
                product.getRating());
        throw new UnsupportedOperationException("TODO: implement ProductClient");
    }
}


