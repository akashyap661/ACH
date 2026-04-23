package com.nv.ach.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.ToString;

@Entity
@Data
@ToString
public class CallHistory {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long callId;
	
	private String agentId;
    private String agentName;
    private String teamId;
    private String teamName;
    private String callDate;
    private String callStartTime;
    private String callEndTime;
    private String callStartDateTime;
    private String callEndDateTime;
    private String callDuration;
    private String direction;
    private String ani;
    private String status;
    private String webexCallId;
    private String dialedNumber;
	
}
