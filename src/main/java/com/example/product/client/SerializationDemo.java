package com.example.product.client;

import com.example.product.ProductRequest;
import com.google.protobuf.InvalidProtocolBufferException;

/**
 * Task 5.1 - serialize a ProductRequest to bytes, print them in hex and
 * parse them back. No server is needed for this demo.
 */
public class SerializationDemo {

    public static void main(String[] args) throws InvalidProtocolBufferException {
        ProductRequest request = ProductRequest.newBuilder()
                .setProductId(150)
                .build();

        byte[] data = request.toByteArray();

        System.out.print("Serialized ProductRequest(productId=150): ");
        for (byte value : data) {
            System.out.printf("%02X ", value & 0xFF);
        }
        System.out.println();
        System.out.println("Byte count: " + data.length);

        ProductRequest decoded = ProductRequest.parseFrom(data);
        System.out.println("Decoded productId: " + decoded.getProductId());
        System.out.println("Round trip OK: " + (decoded.getProductId() == 150 && decoded.equals(request)));
    }
}
