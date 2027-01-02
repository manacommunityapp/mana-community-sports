package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsAuctionConfigCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SportsAuctionConfigCategoryRepository extends JpaRepository<SportsAuctionConfigCategory, Long> {
    List<SportsAuctionConfigCategory> findByConfigId(Long configId);
    void deleteByConfigId(Long configId);
}
