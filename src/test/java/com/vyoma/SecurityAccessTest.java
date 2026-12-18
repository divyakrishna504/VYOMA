package com.vyoma;

import com.vyoma.entity.Category;
import com.vyoma.entity.Product;
import com.vyoma.repository.CategoryRepository;
import com.vyoma.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "VYOMA_ADMIN_USERNAME=admin",
        "VYOMA_ADMIN_PASSWORD=VYOMA-test-admin-password"
})
@AutoConfigureMockMvc
class SecurityAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void adminCatalogRequiresLoginAndSupportsProductManagement() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.containsString("/images/vyoma-logo.png"),
                                org.hamcrest.Matchers.containsString("Admin Login"))));
        mockMvc.perform(get("/admin/products"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/login")));
        mockMvc.perform(get("/h2-console"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/login")));

        MvcResult loginPage = mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(loginPage.getResponse().getContentAsString())
                .contains("/images/vyoma-logo.png");
        mockMvc.perform(post("/login")
                        .param("username", "admin")
                        .param("password", "VYOMA-test-admin-password"))
                .andExpect(status().isForbidden());

        Matcher csrfMatcher = csrfTokenMatcher(loginPage.getResponse().getContentAsString());
        assertThat(csrfMatcher.find()).isTrue();
        String csrfToken = csrfMatcher.group(1);
        MockHttpSession session = (MockHttpSession) loginPage.getRequest().getSession(false);

        MvcResult loginResult = mockMvc.perform(post("/login")
                        .session(session)
                        .param("username", "admin")
                        .param("password", "VYOMA-test-admin-password")
                        .param("_csrf", csrfToken))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession adminSession = (MockHttpSession) loginResult.getRequest().getSession(false);
        mockMvc.perform(get("/admin/products").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/products"));
        mockMvc.perform(get("/admin").session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/products"));
        MvcResult adminForm = mockMvc.perform(get("/admin/products/new").session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        Matcher adminCsrfMatcher = csrfTokenMatcher(adminForm.getResponse().getContentAsString());
        assertThat(adminCsrfMatcher.find()).isTrue();
        csrfToken = adminCsrfMatcher.group(1);
        adminSession = (MockHttpSession) adminForm.getRequest().getSession(false);

        Category category = categoryRepository.findBySlug("fashion").orElseThrow();
        mockMvc.perform(post("/admin/products")
                        .session(adminSession)
                        .param("_csrf", csrfToken)
                        .param("name", "Test Demo Kurta")
                        .param("description", "A test product for the admin workflow.")
                        .param("price", "1250.00")
                        .param("stockQuantity", "5")
                        .param("rating", "4.5")
                        .param("categoryId", category.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/products"));

        Product createdProduct = productRepository.findBySlug("test-demo-kurta").orElseThrow();
        mockMvc.perform(post("/admin/products/{id}", createdProduct.getId())
                        .session(adminSession)
                        .param("_csrf", csrfToken)
                        .param("name", "Updated Demo Kurta")
                        .param("description", "An updated test product.")
                        .param("price", "1300.00")
                        .param("stockQuantity", "7")
                        .param("rating", "4.6")
                        .param("categoryId", category.getId().toString()))
                .andExpect(status().is3xxRedirection());

        Product updatedProduct = productRepository.findById(createdProduct.getId()).orElseThrow();
        assertThat(updatedProduct.getName()).isEqualTo("Updated Demo Kurta");
        assertThat(updatedProduct.getStockQuantity()).isEqualTo(7);

        mockMvc.perform(post("/admin/products/{id}/deactivate", createdProduct.getId())
                        .session(adminSession)
                        .param("_csrf", csrfToken))
                .andExpect(status().is3xxRedirection());
        assertThat(productRepository.findById(createdProduct.getId()).orElseThrow().isActive()).isFalse();
    }

    @Test
    void suppliedLogoIsServedAsPng() throws Exception {
        MvcResult logo = mockMvc.perform(get("/images/vyoma-logo.png"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .contentTypeCompatibleWith(MediaType.IMAGE_PNG))
                .andReturn();
        assertThat(logo.getResponse().getContentAsByteArray()).isNotEmpty();
    }

    private Matcher csrfTokenMatcher(String content) {
        return Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(content);
    }
}
