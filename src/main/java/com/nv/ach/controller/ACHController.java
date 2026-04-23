package com.nv.ach.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nv.ach.entity.CallHistory;
import com.nv.ach.service.CallHistoryService;
import com.nv.ach.util.ConstantsUtil;

import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
public class ACHController {
	
	@Autowired
	CallHistoryService callHistoryService;
	
	@PostMapping(value="/insertCallRecord")
	public CallHistory insertCallRecord(@RequestBody CallHistory call) {
		log.atInfo().withLocation().log(ConstantsUtil.INPUT+"callObject: {}", call);
		return callHistoryService.insertCall(call);
	}
	
	@PostMapping(value="/updateCallEndTime/{callId}")
	public CallHistory updateCallEndTime(@PathVariable("callId") String callId, @RequestBody CallHistory call) {
		log.atInfo().withLocation().log(ConstantsUtil.INPUT+"callId: {} | callObject: {}" , callId, call);
		return callHistoryService.updateCallEndTime(Long.parseLong(callId), call.getStatus());
	}
//	
//	@PostMapping(value="/updateCallWrapUp/{callId}")
//	public CallHistory updateCallWrapUp(@PathVariable("callId") String callId, @RequestBody CallHistory call) {
//		log.atInfo().withLocation().log(ConstantsUtil.INPUT+"callId: {} | callObject: {}" , callId, call);
//		return callHistoryService.updateCallWrapUp(Long.parseLong(callId), call.getWrapup(), call.getWrapupCode(), call.getNotes());
//	}
	
	@GetMapping(value="/CallHistoryByAgent/{agentId}")
	public List<CallHistory> getCallHistoryByAgent(@PathVariable("agentId") String agentId){
		log.atInfo().withLocation().log(ConstantsUtil.INPUT+"agentId: {}" , agentId);
		return callHistoryService.getCallHistoryByAgent(agentId);
	}
	
	@GetMapping(value="/CallHistoryByANI/{ani}")
	public List<CallHistory> getCallHistoryByANI(@PathVariable("ani") String ani){
		log.atInfo().withLocation().log(ConstantsUtil.INPUT+"ani: {}" , ani);
		return callHistoryService.getCallHistoryByANI(ani);
	}
}
