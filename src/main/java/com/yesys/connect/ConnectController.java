package com.yesys.connect;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.yesys.comm.CommUtil;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class ConnectController {
	private final ConnectDAO connectDAO = new ConnectDAO();

	@RequestMapping(value = "/connect/list", method = {RequestMethod.GET, RequestMethod.POST})
	public String list(@ModelAttribute("connectSearch") ConnectDTO search, HttpServletRequest req, Model model) {




		return CommUtil.getLoginUser(req).getContextSubPath()+"/connect/list";
	}

	@RequestMapping(value = "/connect/listContent", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> listContent(@ModelAttribute("connectSearch") ConnectDTO search, HttpServletRequest req) {



		com.yesys.comm.PageDTO pageInfo = new com.yesys.comm.PageDTO(search.getPage(), connectDAO.getCount(search), CommUtil.getLoginUser(req).getContextSubPath(), search.getRecordPerPage());
		search.setPage(pageInfo.getPage());
		search.setRecordPerPage(pageInfo.getRecordPerPage());
		List<ConnectDTO> list = connectDAO.getList(search);

		return ResponseEntity.ok(Map.of(
			"connectList", list,
			"pageInfo", Map.of(
				"page", pageInfo.getPage(),
                "recordPerPage", pageInfo.getRecordPerPage(),
				"totalRecordCount", pageInfo.getTotalRecordCount(),
				"startPage", pageInfo.getStartPage(),
				"endPage", pageInfo.getEndPage(),
				"prev", pageInfo.isPrev(),
				"next", pageInfo.isNext(),
				"sortField", search.getSortField(),
				"sortDirection", search.getSortDirection())));
	}

	@RequestMapping(value = "/connect/detail", method = {RequestMethod.GET, RequestMethod.POST})
	public String detail(HttpServletRequest req, Model model) {
		ConnectDTO key = new ConnectDTO();
		key.setSeq(req.getParameter("seq"));
		ConnectDTO connect = connectDAO.getDetail(key);
		model.addAttribute("connect", connect);
		return CommUtil.getLoginUser(req).getContextSubPath()+"/connect/detail";
	}

}
