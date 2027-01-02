package com.manacommunity.sports.legacy.repository;

import com.manacommunity.common.user.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("legacySportsUserSearchRepository")
public interface SportsUserSearchRepository extends JpaRepository<AppUser, Long> {

    @Query("""
        SELECT u FROM AppUser u
        WHERE u.community.id = :communityId
          AND u.isActive = true
          AND (
              LOWER(u.fullName) LIKE LOWER(CONCAT('%', :q, '%'))
              OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%'))
              OR LOWER(u.phone) LIKE LOWER(CONCAT('%', :q, '%'))
              OR LOWER(u.flatNo) LIKE LOWER(CONCAT('%', :q, '%'))
          )
        ORDER BY u.fullName ASC
    """)
    List<AppUser> searchCommunityMembers(@Param("communityId") Long communityId, @Param("q") String q);
}
