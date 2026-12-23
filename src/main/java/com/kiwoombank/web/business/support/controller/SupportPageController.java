package com.kiwoombank.web.business.support.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.kiwoombank.web.business.support.dto.NoticeLists;
import com.kiwoombank.web.business.support.service.NoticeService;
import com.togate.framework.core.code.CoreResponseCode;
import com.togate.framework.core.exception.TogateException;
import com.togate.framework.utils.pagination.TogatePageRequest;
import com.togate.framework.utils.pagination.TogatePageable;

@Controller
public class SupportPageController {
	private final NoticeService service;


	public SupportPageController(NoticeService service) {
		this.service = service;
	}

	//고객센터 -> 자주묻는질문 -> 금융상품
	@GetMapping("/support/faq")
	public String faq() {
		System.out.println("support/faq");
		return "support/faq";
	}
	// 고객센터 -> 공지사항
	@GetMapping("/support/notice")
	public String notice(@RequestParam(name="keyword", defaultValue = "") String keyword ,
						 @RequestParam(name="pageIndex" , defaultValue = "1") int pageIndex,
						 @RequestParam(name="kubun" , defaultValue = "0") int kubun,
						 Model model) {

		var noticePage = service.searchPage(keyword, pageIndex , kubun);


		model.addAttribute("notices" , noticePage.items());
		model.addAttribute("noticePage" , noticePage);
		model.addAttribute("keyword" , keyword);
		model.addAttribute("kubun" , kubun);
		System.out.println(model.toString());
		return "support/notice";

	}
	//공지사항 상세
	@GetMapping("/support/notice/{id}")
	public String noticeDetail(@PathVariable("id") long id ,
			@RequestParam(name="keyword" , defaultValue="" )String keyword ,
			@RequestParam(name="pageIndex" , defaultValue = "1") int pageIndex,
			@RequestParam(name="kubun" , defaultValue = "0") int kubun,
			@TogatePageable(allowedSort = {"id" , "name"}) TogatePageRequest page,
			Model model) {

		Optional<NoticeLists> notice = service.findById(id);
		if(notice.isEmpty()) {
			throw new TogateException(CoreResponseCode.NOT_FOUND);
		}

		model.addAttribute("notice" , notice.get());
		model.addAttribute("pageIndex" ,pageIndex );
		model.addAttribute("keyword" , keyword);
		model.addAttribute("kubun" , kubun);
		model.addAttribute("sides" , service.findNeighbor(id, keyword, kubun));


		return "support/notice_detail";

	}










}
