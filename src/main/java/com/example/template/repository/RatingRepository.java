package com.example.template.repository;

import com.example.template.entity.AppUser;
import com.example.template.entity.Item;
import com.example.template.entity.Rating;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    boolean existsByUserAndItem(AppUser user, Item item);

    Optional<Rating> findByUserAndItem(AppUser user, Item item);

    @Query("select avg(r.value) from Rating r where r.item = :item")
    Double averageRatingByItem(@Param("item") Item item);

    @Query("select avg(r.value) from Rating r")
    Double averageRatingForAllItems();
}
