package com.spotme.match.repository;

import com.spotme.match.domain.Spot;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SpotRepository extends JpaRepository<Spot, UUID> {
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Spot s
               set s.confirmedCount = s.confirmedCount + 1
             where s.id = :spotId
               and s.status = com.spotme.match.domain.SpotStatus.OPEN
               and s.confirmedCount < s.capacity
            """)
    int reserveSeat(@Param("spotId") UUID spotId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Spot s
               set s.status = com.spotme.match.domain.SpotStatus.FULL
             where s.id = :spotId
               and s.status = com.spotme.match.domain.SpotStatus.OPEN
               and s.confirmedCount = s.capacity
            """)
    int closeWhenFull(@Param("spotId") UUID spotId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Spot s
               set s.confirmedCount = s.confirmedCount - 1,
                   s.status = com.spotme.match.domain.SpotStatus.OPEN
             where s.id = :spotId
               and s.confirmedCount > 0
               and s.schedule.startsAt > CURRENT_TIMESTAMP
               and s.status in (
                    com.spotme.match.domain.SpotStatus.OPEN,
                    com.spotme.match.domain.SpotStatus.FULL
               )
            """)
    int releaseSeat(@Param("spotId") UUID spotId);

    @Query("""
            select s from Spot s
             where (:hideClosed = false or s.status = com.spotme.match.domain.SpotStatus.OPEN)
               and (:startsAfter is null
                    or s.schedule.startsAt > :startsAfter
                    or (s.schedule.startsAt = :startsAfter and s.id > :cursorId))
             order by s.schedule.startsAt asc, s.id asc
            """)
    List<Spot> findFeed(@Param("hideClosed") boolean hideClosed,
                        @Param("startsAfter") Instant startsAfter,
                        @Param("cursorId") UUID cursorId,
                        Pageable pageable);
}
