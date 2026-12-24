package com.kiwoombank.web.business.support.controller;

import com.kiwoombank.web.business.support.service.BoardService1;
import com.kiwoombank.web.config.AopConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.togate.framework.core.code.CoreResponseCode;
import com.togate.framework.core.exception.TogateException;
import com.togate.framework.utils.pagination.TogatePage;

@Controller
public class EventPageController {
	private final BoardService1 service;

	public EventPageController(BoardService1 service) {
		this.service = service;

	}

	//이벤트페이지
	@GetMapping("/support/event")
	public String event(@RequestParam( name="keyword" ,defaultValue="") String keyword,
				        @RequestParam( name="pageIndex" , defaultValue="1") int pageIndex,
				        @RequestParam( name="kubun" , defaultValue="0") int kubun,

				        Model model) {
		System.out.println("index " +  pageIndex);
		System.out.println("keyword " + keyword);
		//페이지네이션

		// db조회 (서비스
		List<Map<String , Object>> list = new ArrayList<>();


		 TogatePage<Map<String,Object>> page = service.searchPage(keyword, pageIndex, kubun);

		model.addAttribute("boards" , page.items());
		model.addAttribute("page" , page);
		model.addAttribute("keyword", keyword);
	    model.addAttribute("kubun", kubun);
		return "support/customer02p";
	}

	@GetMapping("/support/event/{id}")
	public String eventDetail(
			@PathVariable("id") long id,
			@RequestParam(name="pageIndex", defaultValue = "1") int pageIndex,
			Model model) {
		List<Map<String, Object>> list = service.findById(id);
		if(list.isEmpty()) {
			throw new TogateException(CoreResponseCode.NOT_FOUND);
		}

		model.addAttribute("pageIndex" , pageIndex);
		model.addAttribute("result" , list.get(0));
		System.out.println(list.get(0));



		return "support/customer02_1p";


	}


}
