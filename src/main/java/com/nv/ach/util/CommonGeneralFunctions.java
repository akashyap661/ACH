package com.nv.ach.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import lombok.extern.log4j.Log4j2;

@Log4j2
public class CommonGeneralFunctions {

	static SimpleDateFormat simpleDateTimeFormat = new SimpleDateFormat(ConstantsUtil.DATETIME_FORMAT);
	static SimpleDateFormat simpleTimeFormat = new SimpleDateFormat(ConstantsUtil.TIME_FORMAT);
	static SimpleDateFormat simpleDateFormat = new SimpleDateFormat(ConstantsUtil.DATE_FORMAT); 
	
	
	public String currentDateTime() {
		Date date = new Date();
		return simpleDateTimeFormat.format(date);
	}
	
	public String currentDate() {
		Date date = new Date();
		return simpleDateFormat.format(date);
	}
	
	public String currentTime() {
		Date date = new Date();
		return simpleTimeFormat.format(date);
	}

	public String last120DaysDate() {
		Date date = new Date();
		Calendar cal = new GregorianCalendar();
		cal.setTime(date);
		cal.add(Calendar.DAY_OF_MONTH, -120);
		date = cal.getTime();
		return simpleDateFormat.format(date);
	}
	
	public String last90DaysDate() {
		Date date = new Date();
		Calendar cal = new GregorianCalendar();
		cal.setTime(date);
		cal.add(Calendar.DAY_OF_MONTH, -90);
		date = cal.getTime();
		return simpleDateFormat.format(date);
	}
	
	public static void main(String[] args) {
		System.out.println(new CommonGeneralFunctions().last120DaysDate());
		System.out.println(new CommonGeneralFunctions().last90DaysDate());
	}
	
	public String timeDifference(String startDateTime, String endDateTime) {
		
		try {
			Date startDate = simpleDateTimeFormat.parse(startDateTime);
		    Date endDate = simpleDateTimeFormat.parse(endDateTime);
			long diffInMillies = Math.abs(endDate.getTime() - startDate.getTime());
			System.out.println(diffInMillies);
			int seconds = (int) diffInMillies / 1000;
			int hours = (seconds / 3600);
			int minutes = (seconds % 3600) / 60;
			seconds = (seconds % 3600) % 60;
			String callDuration = (String.valueOf(hours).length() < 2 ? ConstantsUtil.ZERO + String.valueOf(hours)
					: String.valueOf(hours))
					+ ConstantsUtil.COLON
					+ (String.valueOf(minutes).length() < 2 ? ConstantsUtil.ZERO + String.valueOf(minutes)
							: String.valueOf(minutes))
					+ ConstantsUtil.COLON
					+ (String.valueOf(seconds).length() < 2 ? ConstantsUtil.ZERO + String.valueOf(seconds)
							: String.valueOf(seconds));
			return callDuration;
		} catch (ParseException e) {
			log.atError().withLocation().log("Error in calculating time difference: {}", e.getMessage());
			log.atError().withLocation().log(e.getStackTrace());
			return ConstantsUtil.EMPTY;
		}
		
	}
}
