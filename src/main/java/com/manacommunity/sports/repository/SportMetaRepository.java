package com.manacommunity.sports.repository;

import com.manacommunity.sports.model.SportsMeta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SportMetaRepository extends JpaRepository<SportsMeta, Long> {
    List<SportsMeta> findByActiveTrue();

    @org.springframework.data.jpa.repository.Query(
        "SELECT s FROM SportsMeta s WHERE s.active = true AND (s.communityId IS NULL OR s.communityId = :communityId)")
    List<SportsMeta> findActiveByCommunity(@org.springframework.data.repository.query.Param("communityId") Long communityId);

    Optional<SportsMeta> findByNameIgnoreCase(String name);

    @org.springframework.data.jpa.repository.Query(
        "SELECT s FROM SportsMeta s WHERE LOWER(TRIM(s.name)) = LOWER(TRIM(:name)) AND " +
        "((:communityId IS NULL AND s.communityId IS NULL) OR s.communityId = :communityId) " +
        "ORDER BY s.id DESC")
    List<SportsMeta> findAllByNameAndCommunity(
        @org.springframework.data.repository.query.Param("name") String name,
        @org.springframework.data.repository.query.Param("communityId") Long communityId
    );

    default Optional<SportsMeta> findByNameAndCommunity(String name, Long communityId) {
        return findAllByNameAndCommunity(name, communityId).stream().findFirst();
    }
}
