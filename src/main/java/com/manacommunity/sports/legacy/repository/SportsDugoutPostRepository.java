package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsDugoutPost;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SportsDugoutPostRepository extends JpaRepository<SportsDugoutPost, Long> {
    List<SportsDugoutPost> findByCommunityIdOrderByCreatedAtDesc(Long communityId);
    List<SportsDugoutPost> findByCommunityIdAndSportIgnoreCaseOrderByCreatedAtDesc(Long communityId, String sport);
}
