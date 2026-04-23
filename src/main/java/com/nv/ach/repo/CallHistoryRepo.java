package com.nv.ach.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nv.ach.entity.CallHistory;

public interface CallHistoryRepo extends JpaRepository<CallHistory,Long> {
	
	//@Query("SELECT * FROM call_history c WHERE c.agent_id = :agentId AND c.callStartTime >= :startTime AND c.callEndTime <= :endTime ORDER BY call_start_time desc LIMIT :limit")
	@Query(value = "SELECT * FROM call_history WHERE agent_id = :agentId AND call_date = :date ORDER BY call_start_time DESC", nativeQuery = true)
	List<CallHistory> findByAgentId(@Param("agentId") String agentId, @Param("date") String date);
	
	//@Query("SELECT * FROM call_history c WHERE c.ani like %:ani% AND c.callStartTime >= :startTime AND c.callEndTime <= :endTime ORDER BY call_start_time desc LIMIT :limit")
	@Query(value = "SELECT * FROM call_history WHERE ani LIKE '%' || :ani || '%' AND call_date >= :date ORDER BY call_start_time DESC", nativeQuery = true)
	List<CallHistory> findByANI(@Param("ani") String agentId, @Param("date") String date);
	
	@Query(value = "SELECT * FROM call_history WHERE call_date >= :date ORDER BY call_start_time DESC", nativeQuery = true)
	List<CallHistory> getBackupData(@Param("date") String date);
	
	@Modifying
	@Query(value = "DELETE FROM call_history WHERE call_date < :date", nativeQuery = true)
	int deleteOldData(@Param("date") String date);
}
