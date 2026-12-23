package com.kiwoombank.web.business.deposit.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class DepositService {

	private final DepositRepository repository;

	public DepositService() {
		this.repository = new DepositRepository();

		// TODO Auto-generated constructor stub
	}

	public Map<String,Object> getInterest(String id) {
		System.out.println(repository.findById(id));
		return repository.findById(id);

	}
	private Map<String, Object> testDeposit(String cn1 , String cn2 , String cn3){
		Map<String,Object> cnt = new LinkedHashMap<>();

		cnt.put("goodsClass", "TEST");
		cnt.put("goodsCode", "101");
		cnt.put("applyDate", "2026-12-15");

		cnt.put("cnt1", "가입대상");
		cnt.put("cn1", 	cn1);
		cnt.put("cnt2", "계약기간");
		cnt.put("cn2", 	cn2);
		cnt.put("cnt3", "이율");
		cnt.put("cn3", cn3);

		for(int i = 1 ; i<= 24 ; i++) {
			if(i > 1 && i < 3) {

			}else if( i >= 3 && i < 6) {

			}else if( i >= 7 && i < 12) {

			}else if(i >=12) {

			}
			createRate(cnt, i ,0,  "0.00" , "0.00" , "0.00" , "N");
		}

		createRate(cnt, 1, 1, "2.20", "2.20", "2.20", "Y");
		createRate(cnt, 2, 3, "2.40", "2.41", "2.40", "N");
		createRate(cnt, 3, 6, "2.70", "2.72", "2.70", "Y");
		createRate(cnt, 4, 12, "3.00", "3.04", "3.00", "Y");

		for(int i = 0 ; i < cnt.size(); i++) {
			System.out.println(cnt.toString());

		}
		System.out.println(cnt.size());

		return cnt;

	}

	private static void createRate(
			Map<String, Object> map , int slot , int month ,
			String isolation , String welfare , String interest , String showDetail) {
		String suffix = String.format(Locale.KOREA, "%02d", slot);

		map.put("period" + suffix , month);
		map.put("isolation"+ suffix , isolation);
		map.put("welfare"+ suffix , welfare);
		map.put("interest" + suffix, interest);
		map.put("showdetail" + suffix, showDetail);

	}


	public Map<String,Object> getDeposit(){
		Map<String,Object> deposit = testDeposit(
				"누구나" , "1개월 이상\r\n"+"24개월 이하" ,"연 3.75%" );

		List<Map<String , Object>> interestList = new ArrayList<>();

		for(int i = 1 ; i <= 24 ; i++) {
			String suff = String.format(Locale.KOREA, "%02d" , i);
			if(!"Y".equals(deposit.get("showdetail" + suff))) {
				continue;
			}
			int period = (int) deposit.get("period" + suff);

			if(period > 0) {
				interestList.add(Map.of(
						"period" , period,
						"isolation" , deposit.get("isolation" + suff),
						"welfare" , deposit.get("welfare" + suff)));

			}

		}

		deposit.put("interestList", interestList);
		return deposit;

	}




}
