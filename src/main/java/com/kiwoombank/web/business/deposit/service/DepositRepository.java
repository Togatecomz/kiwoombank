package com.kiwoombank.web.business.deposit.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class DepositRepository {
	private final List<Map<String, Object>> interest = new ArrayList<>();
	//테스트데이터 생성
	public DepositRepository() {
		for(int i = 1 ; i < 30 ;i++ ) {
			Map<String, Object> root = new HashMap<String, Object>();
			root.put("goodsCode", "deposit0" +i+"p") ;
			root.put("applyDate" , "2026-12-18");

			for(int j = 1 ; j < 25 ; j++) {
				root.put("period" + j , j ) ;
				root.put("isolation" + j , "2.2" );
				root.put("welfare" + j  , "3.3" );
				root.put("interest"+ j  , "3.5");
				if(j == 1 || j == 6 || j == 12 || j ==24) {
					root.put("showDetail" + j, "Y");
				}else {
					root.put("showDetail" +j, "N");
				}

			}
			root.put("cnt1", "가입대상");
			root.put("cnt2", "계약기간");
			root.put("cnt3", "이율");

			root.put("cn1", "제한없음");
			root.put("cn2", "1개월이상");
			root.put("cn3", "연 3.7%");


			interest.add(root);


		}
		System.out.println(this.interest);
	}

	//상품코드로 이율검색
	public Map<String, Object> findById(String id ){

		return  interest.stream().filter(m -> m.get("goodsCode").toString().equals(id) )
				.findFirst().orElse(null);

	}


}
