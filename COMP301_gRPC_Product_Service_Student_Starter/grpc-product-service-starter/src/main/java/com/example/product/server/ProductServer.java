package com.example.product.server;

import com.example.product.repository.ProductRepository;
import io.grpc.Server;
import io.grpc.ServerBuilder;

/** TODO: Create and start the gRPC server on port 9090. */
public class ProductServer {

    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        // TODO: Create ProductRepository and ProductServiceImpl.
        // TODO: Build the server, register the service and start it.
        // TODO: Keep the server running and add a shutdown hook.

        ProductRepository repository = new ProductRepository();

        Server server = ServerBuilder.forPort(PORT)
                .addService(new ProductServiceImpl(repository))
                .build();

        server.start();
        System.out.println("ProductServer started on localhost:" + PORT);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down gRPC server...");
            server.shutdown();
        }));

        server.awaitTermination();
        throw new UnsupportedOperationException("TODO: implement ProductServer");
    }
}
