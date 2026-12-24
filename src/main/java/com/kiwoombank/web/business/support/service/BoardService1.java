package com.kiwoombank.web.business.support.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.stereotype.Service;

import com.kiwoombank.web.business.support.dto.BoardRequest;
import com.togate.framework.utils.format.Formats;
import com.togate.framework.utils.pagination.TogatePage;
import com.togate.framework.utils.pagination.TogatePageRequest;

import jakarta.annotation.PostConstruct;

@Service
public class BoardService1 {


    private static final String EVENT_BOARD_ID = "BBSMSTR_000000000052";
    private static final int PAGE_SIZE = 10;

    private final Map<String , Object > boards = new LinkedHashMap<>();




    @PostConstruct
    private void createTestData() {
    	List<Map<String, Object>> list = new ArrayList<>();
    	int count = 0;
    	for(int i = 0 ;i < 30 ; i++) {
        	Map<String, Object > tempMap = new HashMap<String, Object>();

    		tempMap.put("bbsId", i );
    		tempMap.put("nttId", i);
    		tempMap.put("bbsCode", "");
    		tempMap.put("authFlag", "");
    		tempMap.put("retPage", "");
    		tempMap.put("beginDate", "");
    		tempMap.put("endDate", "");
    		tempMap.put("progYn", "진행중");
    		tempMap.put("nttSj", "테스트 + " + i);
    		tempMap.put("nttCon", "테스트 게시글입니다. " + i);
    		tempMap.put("regDate", "2026-12-11");
    		tempMap.put("atchFileCnt", "");
    		tempMap.put("inqireCo", (int)(Math.random() * 199 ) + 1 );
    		list.add(tempMap);
    		count++;
    		System.out.println(list.toString());
    	}
    	boards.put("list", list);

    }


    public List<Map<String, Object >> findAll(){

    	List<Map<String, Object>> result = new ArrayList<>();
    	Map<String,Object> map = new HashMap<>();

    	result = (List<Map<String, Object>>) boards.get("list");
    	//System.out.println(result.toString());

    	return result;
    }

    public TogatePage<?> findPage(int index){
    	List<?> all = (List<?>) boards.get("list");

    	int total = all.size();

    	TogatePageRequest request =  TogatePageRequest.of(index, PAGE_SIZE);

    	List<?> items = all.stream().skip(request.offset()).limit(request.size()).toList();


    	return TogatePage.of(items, request, total);

    }


	public  List<Map<String, Object>> findById(long id) {
		System.out.println("id  " + id);
		System.out.println("list  "  + findAll().stream().toList().toString());
		return findAll().stream().filter(m-> m.get("nttId") instanceof Number nttId && nttId.longValue() == id ).toList();

	}


	public TogatePage<Map<String,Object>> searchPage(String keyword, int pageIndex, int kubun) {
		String search = keyword.trim();

		List<Map<String,Object>> list =  findAll().stream().filter(board-> {
													String sj = board.get("nttSj").toString();
													String cont = board.get("nttCon").toString();

													return switch(kubun) {
															case 0 -> sj.contains(search);
															case 1 -> cont.contains(search);
															case 2 -> sj.contains(search) || cont.contains(search);
															default -> sj.contains(search);
													};
										}).toList();

		 int lastPage = Math.max(1, Math.ceilDiv(list.size(), PAGE_SIZE));
		 int currPage = Math.max(1, Math.min(pageIndex, lastPage));
		 TogatePageRequest req = TogatePageRequest.of(currPage, PAGE_SIZE);

		 List item = list.stream().skip(req.offset()).limit(req.size()).toList();

		 return TogatePage.of(item, req, list.size());
	}









}
