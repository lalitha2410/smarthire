package com.smarthire.repository;

import com.smarthire.entity.StageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StageHistoryRepository extends JpaRepository<StageHistory, Long> {
    List<StageHistory> findByApplicationIdOrderByChangedAtDesc(Long applicationId);
}
