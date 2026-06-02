package com.cseams.repository;

import com.cseams.model.PointsConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PointsConfigRepository extends JpaRepository<PointsConfig, Long> {
    Optional<PointsConfig> findByLevelAndPosition(PointsConfig.Level level, PointsConfig.Position position);
}
