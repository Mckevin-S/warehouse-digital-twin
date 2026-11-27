package com.mckevin.warehousetwin.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface SpringDataScenarioRepository extends JpaRepository<ScenarioEntity, UUID> {

    List<ScenarioEntity> findAllByOrderByCreatedAtDesc();

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);
}
