package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.KarateExam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KarateExamRepository extends JpaRepository<KarateExam, Long> {
    List<KarateExam> findByBatchIdOrderByExamDateAsc(Long batchId);
}
