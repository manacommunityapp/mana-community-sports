package com.manacommunity.sports.legacy.support;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository("legacySportsFamilyMemberRepository")
public interface FamilyMemberRepository extends JpaRepository<FamilyMember, Long> {
    List<FamilyMember> findByUserIdAndStatusNot(Long userId, String status);
    List<FamilyMember> findByUserIdOrderByCreatedAtAsc(Long userId);
    List<FamilyMember> findByUserIdIn(Collection<Long> userIds);
    List<FamilyMember> findByCommunityIdOrderByCreatedAtAsc(Long communityId);
    List<FamilyMember> findByUserIdAndNameIgnoreCase(Long userId, String name);
    boolean existsByUserIdAndNameIgnoreCase(Long userId, String name);
    Optional<FamilyMember> findByIdAndUserId(Long id, Long userId);

    @Query("""
            SELECT fm FROM FamilyMember fm
            JOIN FETCH fm.user u
            WHERE fm.community.id = :communityId
              AND fm.status = 'ACTIVE'
              AND (
                LOWER(fm.name) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(COALESCE(u.flatNo, '')) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(COALESCE(u.block, '')) LIKE LOWER(CONCAT('%', :query, '%'))
              )
            ORDER BY fm.name ASC
            """)
    List<FamilyMember> searchByNameOrFlatInCommunity(
            @Param("communityId") Long communityId,
            @Param("query") String query);
}
