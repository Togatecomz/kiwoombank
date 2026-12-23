package com.kiwoombank.web.business.support.dto;

public record BoardRequest(
		long bbsId ,long nttId , String bbsCode , String bbsAttrCode ,
		String authFlag , String retPage , String progYn , String nttSj,
		String nttCon, int atchFileCnt , String inqireCo ) {

	}
