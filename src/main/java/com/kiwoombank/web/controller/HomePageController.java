package com.kiwoombank.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.kiwoombank.web.business.sample.service.SampleService;
import com.togate.framework.core.response.ApiResponses;

@Controller
public class HomePageController {
	//private final SampleService service;
    private final ApiResponses responses;


	public HomePageController(ApiResponses responses) {

		this.responses = responses;
	}

	@GetMapping("/")
	public String goMain() {
		System.out.println("maind");
		return "home/index";

	}






}
