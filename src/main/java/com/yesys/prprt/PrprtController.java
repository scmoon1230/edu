package com.yesys.prprt;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.yesys.comm.CommUtil;
import com.yesys.comm.SaveResponse;
import com.yesys.user.UserDTO;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class PrprtController {
	private final PrprtDAO prprtDAO = new PrprtDAO();

	@InitBinder("prprtForm")
	public void initWriteBinder(WebDataBinder binder) {
		binder.setAllowedFields("prprtKey", "prprtValue", "defaultValue", "comment", "useYn");
	}

	@RequestMapping(value = "/prprt/list", method = {RequestMethod.GET, RequestMethod.POST})
	public String list(@ModelAttribute("prprtSearch") PrprtDTO search, HttpServletRequest req, Model model) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));


		return CommUtil.getLoginUser(req).getContextSubPath()+"/prprt/list";
	}

	@RequestMapping(value = "/prprt/listContent", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> listContent(@ModelAttribute("prprtSearch") PrprtDTO search, HttpServletRequest req) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));

		com.yesys.comm.PageDTO pageInfo = new com.yesys.comm.PageDTO(search.getPage(), prprtDAO.getCount(search), CommUtil.getLoginUser(req).getContextSubPath(), search.getRecordPerPage());
		search.setPage(pageInfo.getPage());
		search.setRecordPerPage(pageInfo.getRecordPerPage());
		List<PrprtDTO> list = prprtDAO.getList(search);

		return ResponseEntity.ok(Map.of(
			"prprtList", list,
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

	@RequestMapping(value = "/prprt/detail", method = {RequestMethod.GET, RequestMethod.POST})
	public String detail(HttpServletRequest req, Model model) {
		String prprtKey = req.getParameter("prprtKey");
		PrprtDTO prprt = prprtDAO.getDetail(prprtKey);
		if (prprt == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
		model.addAttribute("prprt", prprt);
		return CommUtil.getLoginUser(req).getContextSubPath()+"/prprt/detail";
	}

	@RequestMapping(value = "/prprt/write", method = RequestMethod.GET)
	public String writeForm(HttpServletRequest req, Model model) {
		return CommUtil.getLoginUser(req).getContextSubPath()+"/prprt/write";
	}

	@RequestMapping(value = "/prprt/doWrite", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doWrite(@ModelAttribute("prprtForm") PrprtDTO prprt, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		String validationError = validateRequiredFields(req);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}

		prprt.setDelYn("N");
		prprt.setRegUserId(loginUser.getId());
		if (prprtDAO.getDetail(prprt.getPrprtKey()) != null) return ResponseEntity.status(409).body(Map.of("message", "이미 등록된 설정 키입니다."));
        try { prprtDAO.insert(prprt); } catch (org.apache.ibatis.exceptions.PersistenceException ex) { if (prprtDAO.getDetail(prprt.getPrprtKey()) != null) return ResponseEntity.status(409).body(Map.of("message", "이미 등록된 설정 키입니다.")); throw ex; }
		PrprtCache.refresh();
		return SaveResponse.success(req, "/prprt/list" + buildListQuery(req));
	}

	@RequestMapping(value = "/prprt/update", method = {RequestMethod.GET, RequestMethod.POST})
	public String updateForm(HttpServletRequest req, Model model) {
		String prprtKey = req.getParameter("prprtKey");
		PrprtDTO prprt = prprtDAO.getDetail(prprtKey);
		if (prprt == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
		model.addAttribute("prprt", prprt);
		return CommUtil.getLoginUser(req).getContextSubPath()+"/prprt/update";
	}

	@RequestMapping(value = "/prprt/doUpdate", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doUpdate(@ModelAttribute("prprtForm") PrprtDTO prprt, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		String validationError = validateRequiredFields(req);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}

		prprt.setUpdUserId(loginUser.getId());

		prprtDAO.update(prprt);
		PrprtCache.refresh();
		return SaveResponse.success(req, "/prprt/detail" + buildDetailQuery(req, prprt.getPrprtKey()));
	}

	@RequestMapping(value = "/prprt/delete", method = {RequestMethod.POST})
	public String deletePrprt(HttpServletRequest req) throws UnsupportedEncodingException {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) return "redirect:/login";

		PrprtDTO prprt = new PrprtDTO();
		prprt.setPrprtKey(req.getParameter("prprtKey"));
		prprt.setUpdUserId(loginUser.getId());
		prprt.setDelYn("Y");
		prprtDAO.update(prprt);

		PrprtCache.refresh();
		return "redirect:/prprt/list" + buildListQuery(req);
	}

	private String validateRequiredFields(HttpServletRequest req) {
		if (isBlank(req.getParameter("prprtKey"))) return "requiredPrprtKey";
		for (String field : new String[]{"prprtKey", "prprtValue", "defaultValue"}) { String value = req.getParameter(field); if (value != null && value.length() > 50) return "fieldTooLong"; }
        if (!"Y".equals(req.getParameter("useYn")) && !"N".equals(req.getParameter("useYn"))) return "invalidUseYn";
        return null;
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private String buildListQuery(HttpServletRequest req) throws UnsupportedEncodingException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
        appendQuery(query, "sortField", req.getParameter("sortField"));
        appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchPrprtKey", req.getParameter("searchPrprtKey"));
		appendQuery(query, "searchPrprtValue", req.getParameter("searchPrprtValue"));
		appendQuery(query, "searchDefaultValue", req.getParameter("searchDefaultValue"));
		appendQuery(query, "searchUseYn", req.getParameter("searchUseYn"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private String buildDetailQuery(HttpServletRequest req, String prprtKey) throws UnsupportedEncodingException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "prprtKey", prprtKey);
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
        appendQuery(query, "sortField", req.getParameter("sortField"));
        appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchPrprtKey", req.getParameter("searchPrprtKey"));
		appendQuery(query, "searchPrprtValue", req.getParameter("searchPrprtValue"));
		appendQuery(query, "searchDefaultValue", req.getParameter("searchDefaultValue"));
		appendQuery(query, "searchUseYn", req.getParameter("searchUseYn"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private void appendQuery(StringBuilder query, String name, String value) throws UnsupportedEncodingException {
		if (value == null || value.isEmpty()) return;
		if (query.length() > 0) query.append('&');
		query.append(name).append('=').append(java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8));
	}
}
