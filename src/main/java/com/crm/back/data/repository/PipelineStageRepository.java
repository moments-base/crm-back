package com.crm.back.data.repository;

import com.crm.back.data.entity.PipelineStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PipelineStageRepository extends JpaRepository<PipelineStage, String> {
    List<PipelineStage> findByPipelineIdOrderByPositionAsc(String pipelineId);
    List<PipelineStage> findAllByOrderByPositionAsc();
}
