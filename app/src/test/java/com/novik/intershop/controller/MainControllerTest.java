/*
package com.novik.intershop.controller;

import com.novik.intershop.service.CartService;
import com.novik.intershop.service.ItemService;
import com.novik.intershop.utils.SortType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MainController.class)
public class MainControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ItemService itemService;

    @MockitoBean
    private CartService cartService;

    @Test
    void showItems_shouldReturnMainViewWithAttributes() throws Exception {
        when(itemService.findAllItemsPagingAndSorting(anyString(), any(), anyInt(), anyInt()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/main/items")
                        .param("search", "test")
                        .param("sort", "NO")
                        .param("pageNumber", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("main"))
                .andExpect(model().attributeExists("items"))
                .andExpect(model().attributeExists("search"))
                .andExpect(model().attributeExists("sort"))
                .andExpect(model().attributeExists("paging"));
    }

    @Test
    void showItems_shouldUseDefaultParameters() throws Exception {
        when(itemService.findAllItemsPagingAndSorting(isNull(), eq(SortType.NO), anyInt(), anyInt()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/main/items"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("search", (Object) null))
                .andExpect(model().attribute("sort", SortType.NO))
                .andExpect(model().attribute("paging", hasProperty("pageNumber", is(1))));
    }

    @Test
    void changeItemCountInCart_shouldRedirectToMainItems() throws Exception {
        Long itemId = 1L;
        String action = "plus";

        mockMvc.perform(post("/main/items/{id}", itemId)
                        .param("action", action))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/main/items"));
    }

    @Test
    void changeItemCountInCart_shouldCallCartService() throws Exception {
        Long itemId = 1L;
        String action = "minus";

        mockMvc.perform(post("/main/items/{id}", itemId)
                .param("action", action));

        verify(cartService).changeItemCountInCart(eq(itemId), any());
    }
}
*/
