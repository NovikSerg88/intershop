package com.novik.intershop.controller;

import com.novik.intershop.BaseIntegrationTest;
import com.novik.intershop.entity.Item;
import com.novik.intershop.repository.ItemRepository;
import com.novik.intershop.utils.Action;
import com.novik.intershop.utils.SortType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.web.reactive.function.BodyInserters;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;


public class MainControllerTest extends BaseIntegrationTest {

    @Autowired
    private ItemRepository itemRepository;

    private Item item1, item2, item3;

    @BeforeEach
    public void setUp() {
        item1 = itemRepository.save(new Item(1L, "item1", "description", "img", new BigDecimal(1000)))
                .block();

        item2 = itemRepository.save(new Item(2L, "item2", "description", "img", new BigDecimal(2000)))
                .block();

        item3 = itemRepository.save(new Item(3L, "thing", "description", "img", new BigDecimal(3000)))
                .block();
    }

    @Test
    void showItems_shouldReturnItemsWithPagingAndSorting() {
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/main/items")
                        .queryParam("search", "item")
                        .queryParam("sort", SortType.NO.name())
                        .queryParam("pageSize", 10)
                        .queryParam("pageNumber", 1)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.TEXT_HTML)
                .expectBody(String.class)
                .consumeWith(response -> {
                    String body = response.getResponseBody();
                    assertNotNull(body);
                    assertTrue(body.contains("item1"));
                    assertTrue(body.contains("item2"));
                    assertFalse(body.contains("thing"));
                });
    }

    @Test
    void showItems_withDefaultParameters_shouldReturnFirstPage() {
        webTestClient.get()
                .uri("/main/items")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.TEXT_HTML)
                .expectBody(String.class)
                .consumeWith(response -> {
                    String body = response.getResponseBody();
                    assertNotNull(body);
                    assertTrue(body.contains("item1"));
                    assertTrue(body.contains("item2"));
                    assertTrue(body.contains("thing"));
                });
    }

    @Test
    void changeItemCountInCart_withPlusAction_shouldRedirect() {
        MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();
        bodyBuilder.part("action", Action.PLUS.name(), MediaType.TEXT_PLAIN);

        webTestClient.post()
                .uri("/main/items/{id}", item1.getId())
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(bodyBuilder.build()))
                .exchange()
                .expectStatus().is3xxRedirection()
                .expectHeader().location("/main/items");
    }

    @Test
    void changeItemCountInCart_withInvalidAction_shouldReturnError() {
        MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();
        bodyBuilder.part("action", "INVALID_ACTION", MediaType.TEXT_PLAIN);

        webTestClient.post()
                .uri("/main/items/{id}", item1.getId())
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(bodyBuilder.build()))
                .exchange()
                .expectStatus().is4xxClientError();
    }

    @Test
    void changeItemCountInCart_withoutAction_shouldReturnError() {
        MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();

        webTestClient.post()
                .uri("/main/items/{id}", item1.getId())
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(bodyBuilder.build()))
                .exchange()
                .expectStatus().is4xxClientError();
    }
}