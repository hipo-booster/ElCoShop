package workshop.recommendation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RecommendationController.class)
class RecommendationApiTest {
    @Autowired MockMvc mvc;
    @MockBean RecommendationService service;

    private String call(String json, int expectedStatus) throws Exception {
        return mvc.perform(post("/api/recommendations").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().is(expectedStatus)).andReturn().getResponse().getContentAsString();
    }

    @Test
    void validProductDetailRequestReturnsIds() throws Exception {
        when(service.recommend(any())).thenReturn(List.of(4L, 5L));
        mvc.perform(post("/api/recommendations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"context\":\"PRODUCT_DETAIL\",\"productId\":1,\"cartItems\":[],\"purchaseHistory\":[]}"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"productIds\":[4,5]}"));
    }

    @Test
    void cartRequestWithoutProductIdIsValid() throws Exception {
        when(service.recommend(any())).thenReturn(List.of());
        mvc.perform(post("/api/recommendations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"context\":\"CART\",\"cartItems\":[{\"productId\":2,\"quantity\":1}],"
                                + "\"purchaseHistory\":[{\"items\":[{\"productId\":3,\"quantity\":2}]}]}"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"productIds\":[]}"));
    }

    @Test
    void invalidRequestsReceive400() throws Exception {
        call("{\"context\":\"PRODUCT_DETAIL\",\"cartItems\":[],\"purchaseHistory\":[]}", 400);
        call("{\"context\":\"CART\",\"purchaseHistory\":[]}", 400);
        call("{\"context\":\"CART\",\"cartItems\":[]}", 400);
        call("{\"context\":\"OTHER\",\"cartItems\":[],\"purchaseHistory\":[]}", 400);
        call("{\"context\":\"CART\",\"cartItems\":[{\"productId\":0,\"quantity\":1}],\"purchaseHistory\":[]}", 400);
        call("{\"context\":\"CART\",\"cartItems\":[{\"productId\":1,\"quantity\":-1}],\"purchaseHistory\":[]}", 400);
        call("{\"context\":\"CART\",\"cartItems\":[],\"purchaseHistory\":[{\"items\":[]}]}", 400);
    }

    @Test
    void providerFailureReturns502() throws Exception {
        when(service.recommend(any())).thenThrow(new ProviderException("fallo"));
        call("{\"context\":\"CART\",\"cartItems\":[],\"purchaseHistory\":[]}", 502);
    }

    @Test
    void sanitizeKeepsOnlyKnownDistinctIdsInOrderUpToFive() {
        List<Long> result = RecommendationService.sanitize(
                List.of(9L, 3L, 3L, 99L, 1L, 2L, 4L, 5L, 6L), Set.of(1L, 2L, 3L, 4L, 5L, 6L, 9L));
        assertEquals(List.of(9L, 3L, 1L, 2L, 4L), result);
    }
}
