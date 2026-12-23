package com.kiwoombank.web.business.board.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class BoardService {
	private final BoardRepository repository;

	public BoardService() {
		this.repository = new BoardRepository();

		// TODO Auto-generated constructor stub
	}

	public List<Map<String,Object>> findAll(){

		return repository.getList();
	}
}
