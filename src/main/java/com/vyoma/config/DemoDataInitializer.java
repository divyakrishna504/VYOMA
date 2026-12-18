package com.vyoma.config;

import com.vyoma.entity.Category;
import com.vyoma.entity.Product;
import com.vyoma.repository.CategoryRepository;
import com.vyoma.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DemoDataInitializer(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        List<CategorySeed> categories = List.of(
                new CategorySeed("Fashion", "fashion", "Everyday style with a touch of tradition."),
                new CategorySeed("Home & Living", "home-living", "Thoughtful pieces for a beautiful home."),
                new CategorySeed("Jewellery", "jewellery", "Elegant accents inspired by Indian artistry."),
                new CategorySeed("Electronics", "electronics", "Useful technology for everyday life.")
        );

        for (CategorySeed seed : categories) {
            Category category = categoryRepository.findBySlug(seed.slug())
                    .orElseGet(() -> categoryRepository.save(
                            new Category(seed.name(), seed.slug(), seed.description())));
            seedProducts(category);
        }
    }

    private void seedProducts(Category category) {
        List<ProductSeed> products = switch (category.getSlug()) {
            case "fashion" -> List.of(
                    new ProductSeed("Handloom Cotton Kurta", "handloom-cotton-kurta",
                            "A breathable cotton kurta with a timeless handloom-inspired finish.",
                            "1299.00", 24, "4.70", "/images/products/handloom-cotton-kurta.jpg"),
                    new ProductSeed("Embroidered Stole", "embroidered-stole",
                            "A soft statement stole with delicate embroidered detailing.",
                            "899.00", 18, "4.50", "/images/products/embroidered-stole.jpg")
            );
            case "home-living" -> List.of(
                    new ProductSeed("Brass Lotus Diya", "brass-lotus-diya",
                            "A decorative brass diya shaped like a blooming lotus.",
                            "749.00", 30, "4.80", "/images/products/brass-lotus-diya.jpg"),
                    new ProductSeed("Handwoven Cushion Cover", "handwoven-cushion-cover",
                            "A richly textured cushion cover for a warm, inviting room.",
                            "599.00", 20, "4.40", "/images/products/handwoven-cushion-cover.jpg")
            );
            case "jewellery" -> List.of(
                    new ProductSeed("Temple-Inspired Pendant", "temple-inspired-pendant",
                            "A lightweight pendant inspired by traditional temple motifs.",
                            "1599.00", 12, "4.60", "/images/products/temple-inspired-pendant.jpg")
            );
            case "electronics" -> List.of(
                    new ProductSeed("Wireless Bluetooth Speaker", "wireless-bluetooth-speaker",
                            "A compact wireless speaker designed for clear everyday listening.",
                            "2199.00", 15, "4.30", "/images/products/wireless-bluetooth-speaker.jpg")
            );
            default -> List.of();
        };

        for (ProductSeed seed : products) {
            Product product = productRepository.findBySlug(seed.slug()).orElse(null);
            if (product == null) {
                productRepository.save(new Product(
                        seed.name(),
                        seed.slug(),
                        seed.description(),
                        new BigDecimal(seed.price()),
                        seed.stockQuantity(),
                        new BigDecimal(seed.rating()),
                        seed.imageUrl(),
                        category
                ));
            } else if (!seed.imageUrl().equals(product.getImageUrl())) {
                product.setImageUrl(seed.imageUrl());
                productRepository.save(product);
            }
        }
    }

    private record CategorySeed(String name, String slug, String description) {
    }

    private record ProductSeed(String name, String slug, String description, String price,
                               int stockQuantity, String rating, String imageUrl) {
    }
}
