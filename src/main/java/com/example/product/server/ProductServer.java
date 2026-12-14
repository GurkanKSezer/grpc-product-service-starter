package com.example.product.server;

import com.example.product.repository.ProductRepository;
import io.grpc.Server;
import io.grpc.ServerBuilder;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/** Starts the Product Service gRPC server on port 9090. */
public class ProductServer {

    public static final int PORT = 9090;

    private Server server;

    private void start() throws IOException {
        ProductRepository repository = new ProductRepository();
        ProductServiceImpl service = new ProductServiceImpl(repository);

        server = ServerBuilder.forPort(PORT)
                .addService(service)
                .build()
                .start();

        System.out.println("ProductServer started, listening on localhost:" + PORT);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.err.println("Shutting down gRPC server...");
            try {
                ProductServer.this.stop();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.err.println("Server shut down.");
        }));
    }

    private void stop() throws InterruptedException {
        if (server != null) {
            server.shutdown();
            if (!server.awaitTermination(5, TimeUnit.SECONDS)) {
                server.shutdownNow();
            }
        }
    }

    private void blockUntilShutdown() throws InterruptedException {
        if (server != null) {
            server.awaitTermination();
        }
    }

    public static void main(String[] args) throws Exception {
        ProductServer productServer = new ProductServer();
        productServer.start();
        productServer.blockUntilShutdown();
    }
}
