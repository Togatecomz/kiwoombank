package com.kiwoombank.web.loans.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class LoansPageController {

	@GetMapping("/loans/{path}")
	public String loansPage(@PathVariable("path") String path ,
												  Model model) {
		System.out.println("loans controller" + " " + path);
		return "loans/" + path;

	}
}
