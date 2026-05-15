package com.kumbarakala.model;

import java.util.Arrays;
import java.util.List;

public class DataRepository {

    public static List<Product> getProducts() {
        return Arrays.asList(
            new Product(
                "curd-pot",
                "Curd Pot (Mosaru Madike)",
                "https://images.unsplash.com/photo-1590616143431-7e8c33959bc2?q=80&w=800&auto=format&fit=crop",
                "Traditionally used for setting and storing yogurt.",
                Arrays.asList(
                    "Alkaline clay balances the pH of acidic yogurt.",
                    "Natural pores absorb excess water, making curd thick and creamy.",
                    "Minerals like Calcium and Magnesium leach in naturally."
                )
            ),
            new Product(
                "water-surahi",
                "Long-Neck Water Carafe (Surahi)",
                "https://images.unsplash.com/photo-1590616127161-073c6838a6a1?q=80&w=800&auto=format&fit=crop",
                "Elegant long-neck pitcher for naturally cool water.",
                Arrays.asList(
                    "Evaporative cooling lowers water temperature by 2–5°C.",
                    "Clay water is alkaline, which aids digestion.",
                    "Plastic-free hydration preserves natural taste."
                )
            ),
            new Product(
                "cooking-handi",
                "Clay Cooking Pot (Handi)",
                "https://images.unsplash.com/photo-1518114055437-07e971a48c6f?q=80&w=800&auto=format&fit=crop",
                "Ancient vessel for slow-cooking curries and dal.",
                Arrays.asList(
                    "Circular circulation of heat prevents nutrient loss.",
                    "Requires 30% less oil due to natural non-stick properties.",
                    "Infuses a distinct earthy aroma (Sondhi Khushboo)."
                )
            ),
            new Product(
                "diya",
                "Legacy Oil Lamps (Diya)",
                "https://images.unsplash.com/photo-1574043963495-2ac0372df3ca?q=80&w=800&auto=format&fit=crop",
                "Hand-shaped lamps for light and auspiciousness.",
                Arrays.asList(
                    "Biodegradable and eco-friendly lighting.",
                    "Zero toxic emissions unlike paraffin wax candles.",
                    "Support village livelihood with every light."
                )
            )
        );
    }

    public static Artisan getDefaultArtisan() {
        return new Artisan(
            "Ramaiah Kumbara",
            "Channapatna Heritage Cluster",
            "45 Years of Heritage",
            "\"Ramaiah belongs to the 5th generation of master potters. He believes that every piece of clay has a soul and that returning to clay is returning to health.\"",
            "+91 98765 43210",
            "https://images.unsplash.com/photo-1544168190-79c17527004f?auto=format&fit=crop&q=80&w=400"
        );
    }
}
