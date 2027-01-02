package com.manacommunity.sports.legacy.support;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("legacySportsPostRepository")
public interface PostRepository extends JpaRepository<Post, Long> {
}
