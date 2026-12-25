package io.github.nitbravoa92.stockpilot;

import com.jayway.jsonpath.JsonPath;
import io.github.nitbravoa92.stockpilot.inventory.StockItemRepository;
import io.github.nitbravoa92.stockpilot.tenant.TenantFilter;
import io.github.nitbravoa92.stockpilot.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(MySqlTestConfiguration.class)
class StockPilotApiTest {

    private final TenantRepository tenants;
    private final StockItemRepository stockItems;
    private final int port;

    private RestClient north;
    private RestClient south;

    @Autowired
    StockPilotApiTest(TenantRepository tenants, StockItemRepository stockItems, @LocalServerPort int port) {
        this.tenants = tenants;
        this.stockItems = stockItems;
        this.port = port;
    }

    @BeforeEach
    void authenticate() {
        north = client("maria", "maria-secret");
        south = client("south-clerk", "south-secret");
    }

    @Test
    void sellsAndInvoicesForNorthWhileSouthCannotReadOrSellTheProduct() {
        String sku = "COF-" + UUID.randomUUID();
        ResponseEntity<String> created = post(north, "NORTH", "/api/v1/products", Map.of(
                "sku", sku,
                "productName", "Coffee",
                "unitPriceMinor", 250,
                "isActive", true));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(JsonPath.<String>read(created.getBody(), "$.availabilityLabel")).isEqualTo("Active");
        long productId = number(JsonPath.read(created.getBody(), "$.id"));

        ResponseEntity<String> receipt = post(north, "NORTH", "/api/v1/products/" + productId + "/receipts",
                Map.of("quantityReceived", 5));
        assertThat(receipt.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(quantityOnHand(productId)).isEqualTo(5);

        ResponseEntity<String> opened = post(north, "NORTH", "/api/v1/sales", null);
        assertThat(opened.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        long saleId = number(JsonPath.read(opened.getBody(), "$.id"));

        ResponseEntity<String> lined = post(north, "NORTH", "/api/v1/sales/" + saleId + "/lines",
                Map.of("productId", productId, "quantity", 3));
        assertThat(lined.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(number(JsonPath.read(lined.getBody(), "$.totalMinor"))).isEqualTo(750);

        ResponseEntity<String> completed = post(north, "NORTH", "/api/v1/sales/" + saleId + "/completion",
                Map.of("paymentMethod", "CASH"));
        assertThat(completed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(JsonPath.<String>read(completed.getBody(), "$.status")).isEqualTo("COMPLETED");
        assertThat(JsonPath.<String>read(completed.getBody(), "$.statusLabel")).isEqualTo("Completed");
        assertThat(JsonPath.<String>read(completed.getBody(), "$.paymentMethod")).isEqualTo("CASH");
        assertThat(JsonPath.<String>read(completed.getBody(), "$.paymentMethodLabel")).isEqualTo("Cash");
        assertThat(quantityOnHand(productId)).isEqualTo(2);

        ResponseEntity<String> completedAgain = post(north, "NORTH", "/api/v1/sales/" + saleId + "/completion",
                Map.of("paymentMethod", "CARD"));
        assertThat(completedAgain.getStatusCode().value()).isEqualTo(422);
        assertThat(JsonPath.<String>read(completedAgain.getBody(), "$.code")).isEqualTo("SALE_NOT_DRAFT");
        assertThat(quantityOnHand(productId)).isEqualTo(2);

        ResponseEntity<String> invoiced = post(north, "NORTH", "/api/v1/sales/" + saleId + "/invoice", null);
        assertThat(invoiced.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        long invoiceId = number(JsonPath.read(invoiced.getBody(), "$.id"));
        assertThat(JsonPath.<String>read(invoiced.getBody(), "$.invoiceNumber")).isEqualTo("NORTH-000001");
        assertThat(number(JsonPath.read(invoiced.getBody(), "$.totalMinor"))).isEqualTo(750);

        ResponseEntity<byte[]> pdf = north.get()
                .uri("/api/v1/invoices/" + invoiceId + "/pdf")
                .header(TenantFilter.HEADER, "NORTH")
                .accept(MediaType.APPLICATION_PDF)
                .exchange((request, response) -> pdfEntity(response));
        assertThat(pdf.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(pdf.getHeaders().getContentType()).isNotNull();
        assertThat(pdf.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PDF)).isTrue();
        byte[] bytes = pdf.getBody();
        assertThat(bytes).isNotNull();
        assertThat(bytes.length).isGreaterThan(4);
        assertThat(new String(bytes, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");

        ResponseEntity<String> secondSale = post(north, "NORTH", "/api/v1/sales", null);
        long secondSaleId = number(JsonPath.read(secondSale.getBody(), "$.id"));
        ResponseEntity<String> secondLine = post(north, "NORTH", "/api/v1/sales/" + secondSaleId + "/lines",
                Map.of("productId", productId, "quantity", 3));
        assertThat(secondLine.getStatusCode()).isEqualTo(HttpStatus.OK);
        ResponseEntity<String> shortStock = post(north, "NORTH", "/api/v1/sales/" + secondSaleId + "/completion",
                Map.of("paymentMethod", "CASH"));
        assertThat(shortStock.getStatusCode().value()).isEqualTo(422);
        assertThat(JsonPath.<String>read(shortStock.getBody(), "$.code")).isEqualTo("INSUFFICIENT_STOCK");
        assertThat(quantityOnHand(productId)).isEqualTo(2);

        ResponseEntity<String> hidden = get(south, "SOUTH", "/api/v1/products/" + productId);
        assertThat(hidden.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        ResponseEntity<String> southSale = post(south, "SOUTH", "/api/v1/sales", null);
        assertThat(southSale.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        long southSaleId = number(JsonPath.read(southSale.getBody(), "$.id"));
        ResponseEntity<String> refusedLine = post(south, "SOUTH", "/api/v1/sales/" + southSaleId + "/lines",
                Map.of("productId", productId, "quantity", 1));
        assertThat(refusedLine.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(quantityOnHand(productId)).isEqualTo(2);
    }

    private RestClient client(String username, String password) {
        return RestClient.builder()
                .baseUrl("http://127.0.0.1:" + port)
                .defaultHeaders(headers -> headers.setBasicAuth(username, password))
                .build();
    }

    private static ResponseEntity<String> post(RestClient client, String tenantCode, String path, Object body) {
        RestClient.RequestBodySpec request = client.post()
                .uri(path)
                .header(TenantFilter.HEADER, tenantCode)
                .accept(MediaType.APPLICATION_JSON);
        if (body != null) {
            request = request.contentType(MediaType.APPLICATION_JSON).body(body);
        }
        return request.exchange((httpRequest, response) -> stringEntity(response));
    }

    private static ResponseEntity<String> get(RestClient client, String tenantCode, String path) {
        return client.get()
                .uri(path)
                .header(TenantFilter.HEADER, tenantCode)
                .accept(MediaType.APPLICATION_JSON)
                .exchange((httpRequest, response) -> stringEntity(response));
    }

    private static ResponseEntity<String> stringEntity(RestClient.RequestHeadersSpec.ConvertibleClientHttpResponse response)
            throws IOException {
        return ResponseEntity.status(response.getStatusCode())
                .headers(copyHeaders(response))
                .body(new String(readBytes(response), StandardCharsets.UTF_8));
    }

    private static ResponseEntity<byte[]> pdfEntity(RestClient.RequestHeadersSpec.ConvertibleClientHttpResponse response)
            throws IOException {
        return ResponseEntity.status(response.getStatusCode())
                .headers(copyHeaders(response))
                .body(readBytes(response));
    }

    private static HttpHeaders copyHeaders(RestClient.RequestHeadersSpec.ConvertibleClientHttpResponse response) {
        HttpHeaders headers = new HttpHeaders();
        headers.putAll(response.getHeaders());
        return headers;
    }

    private static byte[] readBytes(RestClient.RequestHeadersSpec.ConvertibleClientHttpResponse response) throws IOException {
        InputStream stream = response.getBody();
        if (stream == null) {
            return new byte[0];
        }
        return stream.readAllBytes();
    }

    private int quantityOnHand(long productId) {
        long tenantId = tenants.findByTenantCode("NORTH").orElseThrow().getId();
        return stockItems.findByProductIdAndTenantId(productId, tenantId).orElseThrow().getQuantityOnHand();
    }

    private static long number(Object value) {
        return ((Number) value).longValue();
    }
}
