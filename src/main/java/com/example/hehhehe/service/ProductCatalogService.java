package com.example.hehhehe.service;

import com.example.hehhehe.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class ProductCatalogService {
    private final List<Product> products = List.of(
            new Product(1L, "Laptop Asus Vivobook", new BigDecimal("15000000"), "Laptop",
                    "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=900&q=80",
                    "Mỏng nhẹ, phù hợp học tập và làm việc mỗi ngày."),
            new Product(2L, "Laptop Dell Inspiron", new BigDecimal("17500000"), "Laptop",
                    "https://images.unsplash.com/photo-1517336714739-489689fd1ca8?auto=format&fit=crop&w=900&q=80",
                    "Hiệu năng ổn định, thiết kế chắc chắn cho văn phòng."),
            new Product(3L, "Chuột Gaming RGB", new BigDecimal("250000"), "Phụ kiện",
                    "https://images.unsplash.com/photo-1527814050087-3793815479db?auto=format&fit=crop&w=900&q=80",
                    "Thiết kế ôm tay, led RGB nổi bật, thao tác nhanh."),
            new Product(4L, "Chuột Văn Phòng", new BigDecimal("180000"), "Phụ kiện",
                    "https://images.unsplash.com/photo-1586349906319-48d20e9d17e5?auto=format&fit=crop&w=900&q=80",
                    "Nhỏ gọn, êm tay, phù hợp sử dụng lâu dài."),
            new Product(5L, "Bàn phím Cơ", new BigDecimal("650000"), "Phụ kiện",
                    "https://images.unsplash.com/photo-1511467687858-23d96c32e4ae?auto=format&fit=crop&w=900&q=80",
                    "Gõ êm, phản hồi tốt, hợp cả học tập lẫn chơi game."),
            new Product(6L, "Màn hình 24 inch", new BigDecimal("3200000"), "Màn hình",
                    "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=900&q=80",
                    "Tấm nền đẹp, viền mỏng, tối ưu cho góc làm việc."),
            new Product(7L, "Màn hình 27 inch", new BigDecimal("4600000"), "Màn hình",
                    "https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?auto=format&fit=crop&w=900&q=80",
                    "Không gian hiển thị rộng, phù hợp làm việc đa nhiệm."),
            new Product(8L, "Bộ chia USB-C Hub", new BigDecimal("550000"), "Phụ kiện",
                    "https://images.unsplash.com/photo-1625842268584-8f3296236761?auto=format&fit=crop&w=900&q=80",
                    "Mở rộng cổng kết nối tiện lợi cho laptop mỏng nhẹ."),
            new Product(9L, "Laptop HP Pavilion", new BigDecimal("16200000"), "Laptop",
                    "https://images.unsplash.com/photo-1593642532871-8b12e02d091c?auto=format&fit=crop&w=900&q=80",
                    "Màn hình đẹp, cấu hình cân bằng, giá hợp lý."),
            new Product(10L, "Webcam HD", new BigDecimal("780000"), "Phụ kiện",
                    "https://images.unsplash.com/photo-1587825140708-dfaf72ae4b04?auto=format&fit=crop&w=900&q=80",
                    "Hình ảnh rõ nét, phù hợp học online và họp video."),
            new Product(11L, "SSD 1TB", new BigDecimal("2100000"), "Lưu trữ",
                    "https://images.unsplash.com/photo-1591488320449-011701bb6704?auto=format&fit=crop&w=900&q=80",
                    "Tốc độ đọc ghi cao, nâng cấp máy cực kỳ hiệu quả."),
            new Product(12L, "Ổ cứng di động 2TB", new BigDecimal("1650000"), "Lưu trữ",
                    "https://images.unsplash.com/photo-1531492746076-161ca9bcad58?auto=format&fit=crop&w=900&q=80",
                    "Dung lượng lớn, tiện sao lưu dữ liệu mọi lúc.")
    );

    public record ProductPage(List<Product> items, int currentPage, int totalPages, long totalItems) {
    }

    public ProductPage getProducts(String keyword, String category, String sort, int page, int size) {
        List<Product> filteredProducts = products.stream()
                .filter(product -> matchesKeyword(product, keyword))
                .filter(product -> matchesCategory(product, category))
                .sorted(resolveComparator(sort))
                .toList();

        int totalItems = filteredProducts.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / size));
        int safePage = Math.min(Math.max(page, 0), totalPages - 1);
        int fromIndex = Math.min(safePage * size, totalItems);
        int toIndex = Math.min(fromIndex + size, totalItems);

        return new ProductPage(filteredProducts.subList(fromIndex, toIndex), safePage, totalPages, totalItems);
    }

    public List<String> getCategories() {
        return products.stream()
                .map(Product::category)
                .distinct()
                .sorted()
                .toList();
    }

    public Product findById(Long id) {
        return products.stream()
                .filter(product -> product.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    private boolean matchesKeyword(Product product, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        return product.name().toLowerCase(Locale.ROOT)
                .contains(keyword.trim().toLowerCase(Locale.ROOT));
    }

    private boolean matchesCategory(Product product, String category) {
        if (category == null || category.isBlank()) {
            return true;
        }
        return product.category().equalsIgnoreCase(category.trim());
    }

    private Comparator<Product> resolveComparator(String sort) {
        if ("priceAsc".equalsIgnoreCase(sort)) {
            return Comparator.comparing(Product::price);
        }
        if ("priceDesc".equalsIgnoreCase(sort)) {
            return Comparator.comparing(Product::price).reversed();
        }
        return Comparator.comparing(Product::id);
    }
}
