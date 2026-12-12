package workshop.recommendation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
    public enum Context { PRODUCT_DETAIL, CART }

    public record CartItem(@NotNull @Positive Long productId, @NotNull @Positive Integer quantity) {}

    public record Purchase(@NotEmpty @Size(max = 100) List<@NotNull @Valid CartItem> items) {}

    public record RecommendationRequest(
            @NotNull Context context,
            @Positive Long productId,
            @NotNull @Size(max = 100) List<@NotNull @Valid CartItem> cartItems,
            @NotNull @Size(max = 50) List<@NotNull @Valid Purchase> purchaseHistory) {

        @JsonIgnore
        @AssertTrue(message = "productId es obligatorio en PRODUCT_DETAIL")
        public boolean isProductIdPresentWhenRequired() {
            return context != Context.PRODUCT_DETAIL || productId != null;
        }
    }

    public record RecommendationResponse(List<Long> productIds) {}

    private final RecommendationService service;

    RecommendationController(RecommendationService service) {
        this.service = service;
    }

    @PostMapping
    public RecommendationResponse recommend(@Valid @RequestBody RecommendationRequest request) {
        return new RecommendationResponse(service.recommend(request));
    }

    @RestControllerAdvice
    static class Errors {
        // 502 distingue un fallo del proveedor de un resultado vacío (200).
        @ExceptionHandler(ProviderException.class)
        ResponseEntity<java.util.Map<String, String>> provider(ProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(java.util.Map.of("error", "No se pudieron obtener recomendaciones"));
        }
    }
}
