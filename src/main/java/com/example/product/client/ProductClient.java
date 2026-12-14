package com.example.product.client;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

/**
 * Product Service client: unary calls, NOT_FOUND handling, a two-second
 * deadline, server-streaming consumption and graceful channel shutdown.
 */
public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    private static final long DEADLINE_SECONDS = 2;
    private static final long STREAM_DEADLINE_SECONDS = 30;
    private static final int UNKNOWN_PRODUCT_ID = 999;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final ProductServiceGrpc.ProductServiceBlockingStub blockingStub;

    public ProductClient(ManagedChannel channel) {
        this.blockingStub = ProductServiceGrpc.newBlockingStub(channel);
    }

    /**
     * Deadlines are absolute points in time, so a fresh stub with a new
     * two-second deadline is created for every call.
     */
    private ProductServiceGrpc.ProductServiceBlockingStub stubWithDeadline() {
        return blockingStub.withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS);
    }

    // ---------------------------------------------------------------- Task 4.1

    void getProduct(int productId) {
        ProductRequest request = ProductRequest.newBuilder().setProductId(productId).build();
        try {
            Product product = stubWithDeadline().getProduct(request);
            System.out.println("  " + format(product));
        } catch (StatusRuntimeException e) {
            handleError("GetProduct(" + productId + ")", e);
        }
    }

    void getAvailableProducts() {
        try {
            ProductListResponse response =
                    stubWithDeadline().getAvailableProducts(ProductListRequest.getDefaultInstance());
            System.out.println("  " + response.getProductsCount() + " available product(s):");
            for (Product product : response.getProductsList()) {
                System.out.println("  " + format(product));
            }
        } catch (StatusRuntimeException e) {
            handleError("GetAvailableProducts", e);
        }
    }

    // ---------------------------------------------------------------- Task 4.2

    void getUnknownProduct(int productId) {
        ProductRequest request = ProductRequest.newBuilder().setProductId(productId).build();
        try {
            Product product = stubWithDeadline().getProduct(request);
            System.out.println("  Unexpected: product found -> " + format(product));
        } catch (StatusRuntimeException e) {
            Status.Code code = e.getStatus().getCode();
            if (code == Status.Code.NOT_FOUND) {
                System.out.println("  OK: server returned NOT_FOUND -> " + e.getStatus().getDescription());
            } else {
                handleError("GetProduct(" + productId + ")", e);
            }
        }
    }

    // ---------------------------------------------------------------- Task 4.4

    void streamProducts() {
        // Streaming takes longer than a unary call (the server sends products
        // one by one), so this call gets its own, longer deadline.
        Iterator<Product> products = blockingStub
                .withDeadlineAfter(STREAM_DEADLINE_SECONDS, TimeUnit.SECONDS)
                .streamProducts(ProductListRequest.getDefaultInstance());
        int count = 0;
        try {
            // hasNext() blocks until the next message arrives, so each product
            // is printed as soon as the server sends it.
            while (products.hasNext()) {
                Product product = products.next();
                count++;
                System.out.println("  [" + LocalTime.now().format(TIME) + "] received #" + count
                        + ": " + format(product));
            }
            System.out.println("  Stream completed, " + count + " product(s) received.");
        } catch (StatusRuntimeException e) {
            handleError("StreamProducts", e);
        }
    }

    // ---------------------------------------------------------------- helpers

    private static void handleError(String operation, StatusRuntimeException e) {
        Status status = e.getStatus();
        switch (status.getCode()) {
            case DEADLINE_EXCEEDED -> System.out.println("  " + operation
                    + " failed: DEADLINE_EXCEEDED (no response within " + DEADLINE_SECONDS + " s)");
            case NOT_FOUND -> System.out.println("  " + operation + " failed: NOT_FOUND -> "
                    + status.getDescription());
            case UNAVAILABLE -> System.out.println("  " + operation
                    + " failed: UNAVAILABLE (is the server running on " + HOST + ":" + PORT + "?)");
            default -> System.out.println("  " + operation + " failed: " + status);
        }
    }

    private static String format(Product p) {
        return String.format("#%d %-38s %-12s %8.2f  rating %.1f  %s%n       %s",
                p.getProductId(), p.getName(), p.getCategory(), p.getPrice(), p.getRating(),
                p.getAvailable() ? "available" : "UNAVAILABLE", p.getDescription());
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    public static void main(String[] args) throws Exception {
        ManagedChannel channel = ManagedChannelBuilder.forAddress(HOST, PORT)
                .usePlaintext()
                .build();
        try {
            ProductClient client = new ProductClient(channel);

            section("Task 4.1 - GetProduct for existing IDs");
            for (int id : new int[] {1, 4, 7}) {
                client.getProduct(id);
            }

            section("Task 4.1 / 4.3 - GetAvailableProducts (2-second deadline)");
            client.getAvailableProducts();

            section("Task 4.2 - GetProduct for unknown ID " + UNKNOWN_PRODUCT_ID);
            client.getUnknownProduct(UNKNOWN_PRODUCT_ID);

            section("Task 4.4 - StreamProducts (server streaming)");
            client.streamProducts();
        } finally {
            channel.shutdown();
            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
            System.out.println();
            System.out.println("Channel closed.");
        }
    }
}
