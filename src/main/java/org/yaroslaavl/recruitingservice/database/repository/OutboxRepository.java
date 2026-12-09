package org.yaroslaavl.recruitingservice.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.yaroslaavl.recruitingservice.database.entity.Outbox;

import java.util.UUID;

@Repository
public interface OutboxRepository extends JpaRepository<Outbox, UUID> {

    @Modifying
    @Query("UPDATE Outbox o SET o.attemptCount = o.attemptCount + 1 WHERE o.id = :id")
    void incrementAttemptCount(@Param("id") UUID id);
}
