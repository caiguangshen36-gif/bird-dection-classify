package com.birdvision.ai;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AiInferenceClientTest {

    @Test
    void httpFailureIsReportedOnce() throws Exception {
        AtomicInteger hits = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/model-info", exchange -> {
            hits.incrementAndGet();
            byte[] body = "unavailable".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(500, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        try {
            AiInferenceClient client = client(server.getAddress().getPort(), 500, 500);
            assertThatThrownBy(client::modelInfo).isInstanceOf(AiServiceException.class);
            assertThat(hits).hasValue(1);
        } finally {
            server.stop(0);
        }
    }

    @Test
    void readTimeoutFailsWithoutAnotherCall() throws Exception {
        AtomicInteger hits = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.setExecutor(command -> {
            Thread thread = new Thread(command);
            thread.setDaemon(true);
            thread.start();
        });
        server.createContext("/model-info", exchange -> {
            hits.incrementAndGet();
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });
        server.start();
        try {
            AiInferenceClient client = client(server.getAddress().getPort(), 500, 200);
            assertThatThrownBy(client::modelInfo).isInstanceOf(AiServiceException.class);
            assertThat(hits).hasValue(1);
        } finally {
            server.stop(0);
        }
    }

    @Test
    void connectionFailureBecomesAiServiceException() throws Exception {
        int port;
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            port = socket.getLocalPort();
        }
        AiInferenceClient client = client(port, 500, 500);
        assertThatThrownBy(client::modelInfo).isInstanceOf(AiServiceException.class);
    }

    private AiInferenceClient client(int port, int connectTimeoutMs, int readTimeoutMs) {
        return new AiInferenceClient(
                RestClient.builder(),
                "http://127.0.0.1:" + port,
                connectTimeoutMs,
                readTimeoutMs);
    }
}
