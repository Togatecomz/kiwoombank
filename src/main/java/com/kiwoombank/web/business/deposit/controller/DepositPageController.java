package com.kiwoombank.web.business.deposit.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.kiwoombank.web.business.deposit.service.DepositService;

@Controller
public class DepositPageController {
	private final DepositService service;

	public DepositPageController(DepositService service) {
		this.service = service;

	}

	//정기예금
	@GetMapping("/deposit/{path}")
	public String deposit01p(@PathVariable("path") String path,
								Model model) {
		System.out.println(path);

		Map<String, Object> map = service.getInterest(path);

		List<Map<String, Object >> listmap = new ArrayList<Map<String,Object>>();

		for(int i = 1  ; i < map.size() ; i++ ) {
			Map<String,Object> temp = new HashMap<>();

			if(map.get("period" + i) != null) {
				temp.put("period"  ,  map.get("period" + i));
				temp.put("isolation"   ,  map.get("isolation" + i));
				temp.put("welfare"   ,  map.get("welfare" + i));
				temp.put("interest"  ,  map.get("interest" + i));
			}

			 if(map.get("showDetail" + i) != null ) {
				 temp.put("showDetail" , map.get("showDetail" + i));
			 }else {
				 temp.put("showDetail", "N");
			 }

			 if(temp.get("showDetail").toString().equals("Y")) {
				 listmap.add(temp);
			 }
		}

		model.addAttribute("interList" , listmap);
		model.addAttribute("deposit" , map);


		return "deposit/" + path;

	}




}
