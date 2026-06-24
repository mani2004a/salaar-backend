package com.salaar.store.config;

import com.salaar.store.model.Product;
import com.salaar.store.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepo;

    @Override
    public void run(String... args) {
        if (productRepo.count() > 0) return;  // already seeded

        productRepo.saveAll(List.of(
            p(1L, "Boat Rockerz Headphones",   "Electronics", 1299, 2499, 4.8, 8921,  14, "🎧", "40-hour battery. Deep bass. Foldable design."),
            p(2L, "Campus Running Shoes",       "Footwear",     799, 1299, 4.6, 4320,  31, "👟", "Responsive foam sole. Breathable mesh upper."),
            p(3L, "Denim Utility Jacket",       "Clothing",    1499, 1499, 4.5, 1240,   9, "🧥", "Classic denim wash. Four pockets. Unisex relaxed fit."),
            p(4L, "Fastrack Analog Watch",      "Accessories", 2499, 3999, 4.9, 3810,   5, "⌚", "Stainless steel case. Leather strap. 3ATM water resistant."),
            p(5L, "Milton Steel Bottle",        "Kitchen",      449,  449, 4.7,12030,  22, "🍶", "1 litre insulated. Keeps hot 12h, cold 24h. BPA-free lid."),
            p(6L, "Cello Desk Organiser",       "Office",       349,  599, 4.4, 2780,  40, "🗂️", "Six compartments. Durable plastic."),
            p(7L, "Biotique Face Wash Kit",     "Wellness",     299,  299, 4.6, 6210,  18, "🧴", "Neem & tulsi formula. 3-in-1 kit. Sulphate-free."),
            p(8L, "Cosmic Byte Keyboard",       "Electronics", 1899, 2799, 4.8, 3190,   7, "⌨️", "Blue switches. RGB backlit. USB wired."),
            p(9L, "V-Mart Kurta Set",           "Clothing",     899,  899, 4.7, 2140,  25, "👕", "Pure cotton. Machine washable. Sizes S-3XL."),
            p(10L,"Pigeon Chopping Board",      "Kitchen",      399,  699, 4.5, 7830,  33, "🪵", "Food-grade polypropylene. Anti-slip base."),
            p(11L,"WildHorn Leather Wallet",    "Accessories",  699,  699, 4.6, 5620,  16, "👛", "Genuine leather. 8 card slots. RFID blocking."),
            p(12L,"Strauss Yoga Block Set",     "Wellness",     349,  599, 4.4, 3100,  28, "🧘", "High-density EVA foam. Set of 2. Non-slip surface.")
        ));
    }

    private Product p(Long id, String name, String category,
                      int price, int orig, double rating, int reviews,
                      int stock, String image, String desc) {
        return Product.builder()
                .name(name).category(category)
                .price(BigDecimal.valueOf(price))
                .originalPrice(BigDecimal.valueOf(orig))
                .rating(rating).reviews(reviews).stock(stock)
                .image(image).description(desc)
                .build();
    }
}
