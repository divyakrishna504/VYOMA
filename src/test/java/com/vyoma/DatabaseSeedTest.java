package com.vyoma;

import com.vyoma.config.DemoDataInitializer;
import com.vyoma.entity.Product;
import com.vyoma.repository.CategoryRepository;
import com.vyoma.repository.CustomerOrderRepository;
import com.vyoma.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class DatabaseSeedTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerOrderRepository orderRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DemoDataInitializer demoDataInitializer;

    @Test
    @Transactional
    void seedsCategoriesAndProductsWithTheirCategories() {
        assertThat(categoryRepository.count()).isEqualTo(4);
        assertThat(productRepository.count()).isEqualTo(6);

        Product product = productRepository.findBySlug("brass-lotus-diya").orElseThrow();
        assertThat(product.getCategory().getSlug()).isEqualTo("home-living");
        assertThat(product.getPrice().toPlainString()).isEqualTo("749.00");
        assertThat(product.getImageUrl()).isEqualTo("/images/products/brass-lotus-diya.jpg");
    }

    @Test
    @Transactional
    void refreshesDemoImagesWithoutChangingExistingProductDetails() {
        Product product = productRepository.findBySlug("brass-lotus-diya").orElseThrow();
        product.setImageUrl(null);
        productRepository.save(product);

        demoDataInitializer.run();

        Product refreshed = productRepository.findBySlug("brass-lotus-diya").orElseThrow();
        assertThat(refreshed.getImageUrl()).isEqualTo("/images/products/brass-lotus-diya.jpg");
        assertThat(refreshed.getName()).isEqualTo("Brass Lotus Diya");
        assertThat(refreshed.getPrice().toPlainString()).isEqualTo("749.00");
        assertThat(refreshed.getStockQuantity()).isEqualTo(30);
    }

    @Test
    void servesLocalImagesForEverySeededProduct() throws Exception {
        assertThat(productRepository.findAll())
                .hasSize(6)
                .allSatisfy(product -> {
                    assertThat(product.getImageUrl()).startsWith("/images/products/");
                    assertThat(product.getImageUrl()).doesNotContain("flower");
                });

        for (Product product : productRepository.findAll()) {
            mockMvc.perform(get(product.getImageUrl()))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(get("/admin/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/images/products/brass-lotus-diya.jpg")));

        mockMvc.perform(get("/images/product-fallback.svg"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("image/svg+xml"));
    }

    @Test
    void rendersHomeProductListSearchCategoryAndProductDetails() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("A Universe of Everything")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Handloom Cotton Kurta")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/images/products/handloom-cotton-kurta.jpg")));

        mockMvc.perform(get("/products").param("query", "diya"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Brass Lotus Diya")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/images/products/brass-lotus-diya.jpg")));

        mockMvc.perform(get("/products").param("category", "jewellery"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Temple-Inspired Pendant")));

        mockMvc.perform(get("/products/brass-lotus-diya"))
                .andExpect(status().isOk())
                .andExpect(view().name("product-details"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("In stock")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/images/products/brass-lotus-diya.jpg")));
    }

    @Test
    @Transactional
    void customerCanPlaceAnOrderFromTheSessionCart() throws Exception {
        Product product = productRepository.findBySlug("brass-lotus-diya").orElseThrow();

        MvcResult addResult = mockMvc.perform(post("/cart/add/{id}", product.getId()).param("quantity", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/cart"))
                .andReturn();
        HttpSession session = addResult.getRequest().getSession(false);
        assertThat(session).isInstanceOf(MockHttpSession.class);

        mockMvc.perform(get("/cart").session((MockHttpSession) session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Brass Lotus Diya")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/images/products/brass-lotus-diya.jpg")));

        MvcResult orderResult = mockMvc.perform(post("/checkout")
                        .session((MockHttpSession) session)
                        .param("customerName", "Demo Customer")
                        .param("customerEmail", "demo@example.com")
                        .param("phoneNumber", "+91 9876543210")
                        .param("deliveryAddress", "12 Sample Road, Bengaluru"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/orders/VYO-*/confirmation"))
                .andReturn();

        String confirmationPath = orderResult.getResponse().getRedirectedUrl();
        assertThat(confirmationPath).matches("/orders/VYO-[A-F0-9]{8}/confirmation");
        mockMvc.perform(get(confirmationPath))
                .andExpect(status().isOk())
                .andExpect(view().name("order-confirmation"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Demo Customer")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("VYO-")));

        assertThat(orderRepository.count()).isEqualTo(1);
        assertThat(productRepository.findBySlug("brass-lotus-diya").orElseThrow().getStockQuantity()).isEqualTo(28);
    }

    @Test
    void customerCanUpdateAndRemoveCartItems() throws Exception {
        Product product = productRepository.findBySlug("brass-lotus-diya").orElseThrow();
        MvcResult addResult = mockMvc.perform(post("/cart/add/{id}", product.getId()).param("quantity", "1"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession session = (MockHttpSession) addResult.getRequest().getSession(false);

        mockMvc.perform(post("/cart/update/{id}", product.getId())
                        .session(session)
                        .param("quantity", "3"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("3")));

        mockMvc.perform(post("/cart/remove/{id}", product.getId()).session(session))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Your cart is waiting")));
    }
}
