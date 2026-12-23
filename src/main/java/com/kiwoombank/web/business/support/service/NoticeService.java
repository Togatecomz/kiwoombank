package com.kiwoombank.web.business.support.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kiwoombank.web.business.support.dto.NoticeLists;
import com.togate.framework.utils.format.Formats;
import com.togate.framework.utils.pagination.TogatePage;
import com.togate.framework.utils.pagination.TogatePageRequest;

@Service
public class NoticeService {

	private static final int PAGE_SIZE = 2;

	public List<NoticeLists> findAll() {
		return List.of(
				new NoticeLists(103L, 3, "시스템점검안내", List.of("notice_test.txt"),
						Formats.date(LocalDate.of(2026, 11, 30), "uuuu-MM-dd", Locale.KOREA), 200, "점검예정안내"),
				new NoticeLists(102L, 2, "이용안내", List.of(),
						Formats.date(LocalDate.of(2026, 9, 9), "uuuu-MM-dd", Locale.KOREA), 150, "이렇게 이용하세요"),
				new NoticeLists(101L, 1, "test", List.of(),
						Formats.date(LocalDate.of(2026, 9, 1), "uuuu-MM-dd", Locale.KOREA), 100, "test test"));

	}

	public List<NoticeLists> searchByKeyword(String word) {
		return searchByKeyword(word, 0);
	}

	public List<NoticeLists> searchByKeyword(String word, int kubun) {

		String keyword = word.trim();

		// 전체 검색
		return findAll().stream().filter(notice -> switch (kubun) {
								case 1 -> notice.content().contains(keyword);
								case 2 -> notice.title().contains(keyword) || notice.content().contains(keyword);
								default -> notice.title().contains(keyword);
								}).toList();

	}

	public Optional<NoticeLists> findById(long id) {
		return findAll().stream().filter(notice -> notice.id() == id).findFirst();

	}

	public TogatePage<NoticeLists> searchPage(String keyword, int pageIndex, int kubun) {
		List<NoticeLists> obj = searchByKeyword(keyword, kubun);

		int lastPage = Math.max(1, Math.ceilDiv(obj.size(), PAGE_SIZE));
		int currentPage = Math.max(1, Math.min(pageIndex, lastPage));
		TogatePageRequest request = TogatePageRequest.of(currentPage, PAGE_SIZE);

		List<NoticeLists> list = obj.stream().skip(request.offset()).limit(request.size()).toList();

		return TogatePage.of(list, request, obj.size());

	}

	public record NoticeNeighbors(NoticeLists prev, NoticeLists next) {
	}

	public NoticeNeighbors findNeighbor(long id, String keyword, int kubun) {
		List<NoticeLists> obj = searchByKeyword(keyword, kubun);
		for (int i = 0; i < obj.size(); i++) {
			if (obj.get(i).id() == id) {
				NoticeLists prev = i > 0 ? obj.get(i - 1) : null;
				NoticeLists next = i + 1 < obj.size() ? obj.get(i + 1) : null;

				return new NoticeNeighbors(prev, next);

			}
		}
		return new NoticeNeighbors(null, null);
	}
}
