package com.humancloud.repository;

import com.humancloud.entity.Projects;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Projects, Long> {

    List<Projects> findByNameContainingIgnoreCase(String name);
}