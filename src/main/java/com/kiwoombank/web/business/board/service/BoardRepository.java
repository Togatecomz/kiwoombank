package com.kiwoombank.web.business.board.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

@Repository
public class BoardRepository {

	private final List<Map<String,Object>> bbsList = new ArrayList<>();

	public BoardRepository() {
		int count = 0;
		String bbsOld = "";
		String bbsNew = "";
		for(int i = 0 ; i < 80 ; i++ ) {
			Map<String, Object > map = new HashMap<>();
			if(i < 10 ) {
				map.put("bbsId", "BBSMSTR_AAAAAAAAAAAA"); // 공지사항

			}else if(i < 20) {
				map.put("bbsId", "BBSMSTR_CCCCCCCCCCCC"); //서식자료실
			}else if(i < 30) {
				map.put("bbsId", "BBSMSTR_000000000052"); //이벤트
			}else if(i < 40) {
				map.put("bbsId", "BBSMSTR_000000000016"); //요약공시
			}else if(i < 50) {
				map.put("bbsId", "BBSMSTR_000000000017"); //결산공시
			}else if(i < 60) {
				map.put("bbsId", "BBSMSTR_000000000018"); //수시공시
			}else if(i < 70) {
				map.put("bbsId", "BBSMSTR_000000000019"); //결산공고
			}else {
				map.put("bbsId", "BBSMSTR_000000000020"); //인재채용

			}

			map.put("nttId", i);
			map.put("nttNo" , i);
			map.put("nttSj", "테스트 " + i);
			map.put("frstRegisterId", i);
			map.put("frstRegistPnttn", "2026-12-12");
			map.put("rdcnt" , (int)(Math.random() * 10 ));
			map.put("answerAt", "N");
			map.put("atchFieldId", "");
			map.put("useAt", "Y");
			map.put("password", "1234");
			map.put("spcAt", "N");
			map.put("spcOrder", i);
			map.put("beginDate", "2026-12-12");
			map.put("endDate", "2027-01-30");
			map.put("url", "");
			map.put("isImage", "N" );


			bbsList.add(map);


		}
	}

	public List<Map<String,Object>> getList(){
		return this.bbsList;

	}

	public List<Map<String, Object>> findByBbsId(String bbsId){
		return this.bbsList.stream().filter(m -> m.get("bbsId").toString().equals(bbsId) ).toList();


	}


}
