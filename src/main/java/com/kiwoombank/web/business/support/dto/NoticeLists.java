package com.kiwoombank.web.business.support.dto;

import java.time.LocalDate;
import java.util.List;

public record NoticeLists(long id , int number, String title,
		List<String> hasAcctachment , String registDate , int viewCount ,String content) {


}
