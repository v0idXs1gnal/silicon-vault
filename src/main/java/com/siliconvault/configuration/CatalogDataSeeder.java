package com.siliconvault.configuration;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.siliconvault.model.Category;
import com.siliconvault.model.Product;
import com.siliconvault.repository.CategoryRepository;
import com.siliconvault.repository.ProductRepository;

@Component
@Transactional
public class CatalogDataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    CatalogDataSeeder(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Seed the catalog with initial products if it's empty
    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            System.out.println("Catalog already has products; skipping seed data.");
            return;
        }
        // Set up categories for the products
        Category cpu = categoryRepository.findByNameIgnoreCase("CPU")
                .orElseGet(() -> categoryRepository.save(new Category("CPU")));

        Category gpu = categoryRepository.findByNameIgnoreCase("GPU")
                .orElseGet(() -> categoryRepository.save(new Category("GPU")));

        Category memory = categoryRepository.findByNameIgnoreCase("Memory")
                .orElseGet(() -> categoryRepository.save(new Category("Memory")));

        Category storage = categoryRepository.findByNameIgnoreCase("Storage")
                .orElseGet(() -> categoryRepository.save(new Category("Storage")));

        Category psu = categoryRepository.findByNameIgnoreCase("PSU")
                .orElseGet(() -> categoryRepository.save(new Category("PSU")));

        // Create products using those categories
        productRepository.saveAll(List.of(

                new Product(
                        "AMD Ryzen 7 5700X", "AMD", cpu,
                        new BigDecimal("289.99"), 10,
                        "An eight-core desktop processor for Socket AM4 systems.",
                        "Cores: 8; Threads: 16; Socket: AM4", "/images/cpu-placeholder.png"),

                new Product(
                        "MSI GeForce RTX 4060 VENTUS 2X BLACK 8G OC", "MSI", gpu,
                        new BigDecimal("899.99"), 5,
                        "A dual-fan graphics card for desktop PCs.",
                        "GPU: GeForce RTX 4060; Memory: 8 GB GDDR6; CUDA cores: 3072",
                        "/images/gpu-placeholder.png"),

                new Product(
                        "AMD Ryzen 5 5600X", "AMD", cpu,
                        new BigDecimal("249.99"), 8,
                        "A six-core desktop processor for Socket AM4 systems.",
                        "Cores: 6; Threads: 12; Socket: AM4", "/images/cpu-placeholder.png"),

                new Product(
                        "Corsair Vengeance LPX 16 GB DDR4-3200", "Corsair", memory,
                        new BigDecimal("199.99"), 12,
                        "A two-module DDR4 desktop memory kit.",
                        "Capacity: 16 GB (2 x 8 GB); Speed: 3200 MT/s; Latency: CL16; Model: CMK16GX4M2E3200C16",
                        "/images/memory-placeholder.png"),

                new Product(
                        "Corsair Vengeance 32 GB DDR5-6000", "Corsair", memory,
                        new BigDecimal("849.99"), 8,
                        "A two-module DDR5 desktop memory kit.",
                        "Capacity: 32 GB (2 x 16 GB); Speed: 6000 MT/s; Latency: CL36; Model: CMK32GX5M2B6000C36",
                        "/images/memory-placeholder.png"),

                new Product(
                        "Samsung 990 EVO Plus 1 TB", "Samsung", storage,
                        new BigDecimal("349.99"), 10,
                        "An M.2 solid-state drive for compatible PCs.",
                        "Capacity: 1 TB; Form factor: M.2 2280; Interface: PCIe 4.0 x4 NVMe",
                        "/images/storage-placeholder.png"),

                new Product(
                        "Samsung 990 EVO Plus 2 TB", "Samsung", storage,
                        new BigDecimal("599.99"), 6,
                        "An M.2 solid-state drive for compatible PCs.",
                        "Capacity: 2 TB; Form factor: M.2 2280; Interface: PCIe 4.0 x4 NVMe",
                        "/images/storage-placeholder.png"),

                new Product(
                        "Corsair RM750e 750 W", "Corsair", psu,
                        new BigDecimal("144.99"), 7,
                        "A fully modular power supply for desktop PCs.",
                        "Power: 750 W; Efficiency: 80 PLUS Gold; Cables: Fully modular",
                        "/images/psu-placeholder.png")));

        System.out.println("Initial catalog seeded.");
    }
}
