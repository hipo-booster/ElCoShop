package workshop.recommendation;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class CatalogClient {
    public record Product(long id, long categoryId, String name, String description, BigDecimal price) {}

    private final RestTemplate rest;
    private final String productsUrl;

    CatalogClient(RestTemplateBuilder builder, @Value("${commerce.url}") String commerceUrl) {
        this.rest = builder.setConnectTimeout(Duration.ofSeconds(3)).setReadTimeout(Duration.ofSeconds(5)).build();
        this.productsUrl = commerceUrl.replaceAll("/+$", "") + "/api/products";
    }

    public List<Product> products() {
        try {
            Product[] products = rest.getForObject(productsUrl, Product[].class);
            if (products == null) throw new ProviderException("Catálogo vacío o ilegible");
            return List.of(products);
        } catch (RestClientException e) {
            throw new ProviderException("No se pudo consultar el catálogo", e);
        }
    }
}
