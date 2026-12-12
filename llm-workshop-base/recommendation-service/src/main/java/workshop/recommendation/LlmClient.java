package workshop.recommendation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/** Cliente de un proveedor con API compatible con OpenAI (/chat/completions). */
@Component
public class LlmClient {
    private final RestTemplate rest;
    private final ObjectMapper mapper;
    private final String url;
    private final String apiKey;
    private final String model;

    LlmClient(RestTemplateBuilder builder, ObjectMapper mapper,
              @Value("${llm.base-url}") String baseUrl,
              @Value("${llm.api-key}") String apiKey,
              @Value("${llm.model}") String model) {
        this.rest = builder.setConnectTimeout(Duration.ofSeconds(3)).setReadTimeout(Duration.ofSeconds(30)).build();
        this.mapper = mapper;
        this.url = baseUrl.replaceAll("/+$", "") + "/chat/completions";
        this.apiKey = apiKey;
        this.model = model;
    }

    /** Devuelve los IDs que propone el modelo, sin validar contra el catálogo. */
    public List<Long> rank(String systemPrompt, String userPrompt) {
        if (apiKey.isBlank()) throw new ProviderException("LLM_API_KEY no está configurada");

        Map<String, Object> body = Map.of(
                "model", model,
                "temperature", 0,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        try {
            JsonNode response = rest.postForObject(url, new HttpEntity<>(body, headers), JsonNode.class);
            String content = response == null ? "" : response.path("choices").path(0).path("message").path("content").asText("");
            JsonNode ids = mapper.readTree(content).path("productIds");
            if (!ids.isArray()) throw new ProviderException("Respuesta del modelo sin productIds");
            List<Long> result = new ArrayList<>();
            for (JsonNode id : ids) {
                if (id.isIntegralNumber()) result.add(id.asLong());
            }
            return result;
        } catch (RestClientException | JsonProcessingException e) {
            throw new ProviderException("Fallo del proveedor de LLM", e);
        }
    }
}
