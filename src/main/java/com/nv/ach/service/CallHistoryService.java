package com.nv.ach.service;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.nv.ach.entity.CallHistory;
import com.nv.ach.repo.CallHistoryRepo;
import com.nv.ach.util.CommonGeneralFunctions;
import com.nv.ach.util.ConstantsUtil;

import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
@EnableScheduling
public class CallHistoryService {

   @Autowired
   private CallHistoryRepo callHistoryRepo;
   
   @Value("${ach.record.limit}")
   String recordLimit;
   
   @Value("${ach.backup.location}")
   String backupLocation;
   
   CommonGeneralFunctions function = new CommonGeneralFunctions();
   

   public CallHistory insertCall(CallHistory call) {
	   call.setCallDate(function.currentDate());
	   call.setCallStartTime(function.currentTime());
	   call.setCallStartDateTime(function.currentDateTime());
	   CallHistory result = callHistoryRepo.save(call);
	   log.atDebug().withLocation().log(ConstantsUtil.PROCESS+"Call Added with callId: {}", result.getCallId());
       return result;
   }

   
   public CallHistory updateCallEndTime(Long callId, String status) {
	   Optional<CallHistory> exisitingCallRecord =  callHistoryRepo.findById(callId);
	   if(exisitingCallRecord.isPresent()) {
		   CallHistory record = exisitingCallRecord.get();
		   
		   record.setStatus(status);
		   record.setCallEndTime(function.currentTime());
		   record.setCallEndDateTime(function.currentDateTime());
		   record.setCallDuration(function.timeDifference(record.getCallStartDateTime(), function.currentDateTime()));
		   
		   CallHistory result = callHistoryRepo.save(record);

		   log.atDebug().withLocation().log(ConstantsUtil.PROCESS+"Call End Update with callId: {}", result.getCallId());

		   return result;
	   } else {
		   log.atError().withLocation().log(ConstantsUtil.ERROR+"Issue with the Call End Update | Call Record not found with callId: {}", callId);
		   return null;
	   }
   }
   
//   public CallHistory updateCallWrapUp(Long callId,String wrapup, String wrapupCode , String notes) {
//	   Optional<CallHistory> exisitingCallRecord =  callHistoryRepo.findById(callId);
//	   if(exisitingCallRecord.isPresent()) {
//		   CallHistory record = exisitingCallRecord.get();
//		   
//		   record.setWrapup(wrapup);
//		   record.setWrapupCode(wrapupCode);
//		   record.setNotes(notes);
//		   
//		   CallHistory result = callHistoryRepo.save(record);
//
//		   log.atDebug().withLocation().log(ConstantsUtil.PROCESS+"Call Wrapup Update with callId: {}", callId);
//
//		   return result;
//	   } else {
//		   log.atError().withLocation().log(ConstantsUtil.ERROR+"Issue with the Call Wrapup Update | Call Record not found with callId: {}", callId);
//		   return null;
//	   }
//   }

   public List<CallHistory> getCallHistoryByAgent(String dataId){
	   List<CallHistory> result = callHistoryRepo.findByAgentId(dataId, function.currentDate());
	   log.atDebug().withLocation().log(ConstantsUtil.OUTPUT+"Successfully fetch Call History with AgentId: {} and History Size: {}", dataId, result.size());
	   return result;
   }
   
   public List<CallHistory> getCallHistoryByANI(String dataId){
	   
	   List<CallHistory> result = callHistoryRepo.findByANI(dataId, function.last90DaysDate());
	   log.atDebug().withLocation().log(ConstantsUtil.OUTPUT+"Successfully fetch Call History with ANI: {} and History Size: {}", dataId, result.size());
	   return result;
   }
   
   // Keep only 4 month data
   @Scheduled(cron = "0 0 4 * * ?")
   public void removeOlderData() {
	   
       int deletedRow = callHistoryRepo.deleteOldData(function.last120DaysDate());
	   log.atDebug().withLocation().log(ConstantsUtil.OUTPUT+"Removing older Call History | deleted count: {}", deletedRow);
   }

   @Scheduled(cron = "0 0 0 * * ?")
   public void backupDatabase() {
       try {
           List<CallHistory> callHistoryData = callHistoryRepo.getBackupData(function.last90DaysDate());
           log.atInfo().withLocation().log("Data Backup | data size: {}", callHistoryData.size());

           File backupFile = new File(backupLocation + "/AgentCustomerHistory_backup_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM")) + ".db");
           log.atInfo().withLocation().log("File exists: {}", backupFile.exists());

           if (backupFile.exists()) {
               backupFile.delete();
               log.atInfo().withLocation().log("File exists after deletion: {}", backupFile.exists());
           }

           Connection connection = DriverManager.getConnection("jdbc:sqlite:" + backupFile.getPath());
           log.atInfo().withLocation().log("Connection: {}", connection);
           Statement statement = connection.createStatement();

           // Create the table with updated structure
           statement.execute("CREATE TABLE call_history (" +
                   "call_id INTEGER PRIMARY KEY, " +
                   "agent_id VARCHAR(255), " +
                   "agent_name VARCHAR(255), " +
                   "team_id VARCHAR(255), " +
                   "team_name VARCHAR(255), " +
                   "ani VARCHAR(255), " +
                   "call_date VARCHAR(255), " +
                   "call_start_time VARCHAR(255), " +
                   "call_end_time VARCHAR(255), " +
                   "call_start_date_time VARCHAR(255), " +
                   "call_end_date_time VARCHAR(255), " +
                   "call_duration VARCHAR(255), " +
                   "dialed_number VARCHAR(255), " +
                   "direction VARCHAR(255), " +
                   "status VARCHAR(255), " +
                   "webex_call_id VARCHAR(255)");

           for (CallHistory record : callHistoryData) {
               statement.executeUpdate("INSERT INTO call_history (call_id, agent_id, agent_name, team_id, team_name, ani, call_date, call_start_time, call_end_time, call_start_date_time, call_end_date_time, call_duration, dialed_number, direction, status, webex_call_id) VALUES ('" +
                       record.getCallId() + "', '" +
                       record.getAgentId() + "', '" +
                       record.getAgentName() + "', '" +
                       record.getTeamId() + "', '" +
                       record.getTeamName() + "', '" +
                       record.getAni() + "', '" +
                       record.getCallDate() + "', '" +
                       record.getCallStartTime() + "', '" +
                       record.getCallEndTime() + "', '" +
                       record.getCallStartDateTime() + "', '" +
                       record.getCallEndDateTime() + "', '" +
                       record.getCallDuration() + "', '" +
                       record.getDialedNumber() + "', '" +
                       record.getDirection() + "', '" +
                       record.getStatus() + "', '" +
                       record.getWebexCallId() + "');");
           }

           statement.close();
           connection.close();
       } catch (SQLException e) {
           log.atError().withLocation().log(ConstantsUtil.ERROR + "Issue with backup | error message: {}", e.getMessage());
           e.printStackTrace();
       }
   }

}