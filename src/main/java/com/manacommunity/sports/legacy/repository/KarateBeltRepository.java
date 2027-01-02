package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.KarateBelt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KarateBeltRepository extends JpaRepository<KarateBelt, Long> {
    List<KarateBelt> findAllByOrderBySortOrderAsc();
}
