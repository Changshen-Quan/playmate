package com.playmate.repositories.specifications;


import com.playmate.model.Event;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class EventSpec {
    public static Specification<Event> byTitle(String title) {
        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("title")),
                        "%" + escapeLike(title.toLowerCase(Locale.ROOT)) + "%",
                        '!'
                );
    }

    public static Specification<Event> byCategory(String category) {
        return (root, query, cb) ->
                cb.equal(
                        cb.upper(root.get("category")),
                        category.toUpperCase(Locale.ROOT)
                );
    }

    public static Specification<Event> byLocation(String location) {
        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("location")),
                        "%" + escapeLike(location.toLowerCase(Locale.ROOT)) + "%",
                        '!'
                );
    }

    public static Specification<Event> hasCapacityGreaterThanOrEqualTo(
            Integer minCapacity) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(
                        root.get("capacity"),
                        minCapacity
                );
    }

    private static String escapeLike(String value) {
        return value.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }

}
