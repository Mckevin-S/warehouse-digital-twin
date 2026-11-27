package com.mckevin.warehousetwin.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

interface SpringDataRunRepository extends JpaRepository<RunEntity, UUID> {

    List<RunEntity> findByScenarioIdOrderByExecutedAtDesc(UUID scenarioId);

    @Modifying
    @Query("delete from RunEntity r where r.scenarioId = :scenarioId")
    void deleteByScenarioId(UUID scenarioId);
}
