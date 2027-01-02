package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsDugoutComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SportsDugoutCommentRepository extends JpaRepository<SportsDugoutComment, Long> {
    List<SportsDugoutComment> findByPostIdOrderByCreatedAtAsc(Long postId);
}
