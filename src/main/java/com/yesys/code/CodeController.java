package com.yesys.code;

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
public class CodeController {
	private final CodeDAO codeDAO = new CodeDAO();

	@InitBinder("codeForm")
	public void initWriteBinder(WebDataBinder binder) {
		binder.setAllowedFields("grp", "cd", "nm", "sort", "useYn");
	}

	@RequestMapping(value = "/code/list", method = {RequestMethod.GET, RequestMethod.POST})
	public String list(@ModelAttribute("codeSearch") CodeDTO search, HttpServletRequest req, Model model) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));


		return CommUtil.getLoginUser(req).getContextSubPath()+"/code/list";
	}

	@RequestMapping(value = "/code/listContent", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> listContent(@ModelAttribute("codeSearch") CodeDTO search, HttpServletRequest req) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));

		com.yesys.comm.PageDTO pageInfo = new com.yesys.comm.PageDTO(search.getPage(), codeDAO.getCount(search), CommUtil.getLoginUser(req).getContextSubPath(), search.getRecordPerPage());
		search.setPage(pageInfo.getPage());
		search.setRecordPerPage(pageInfo.getRecordPerPage());
		List<CodeDTO> list = codeDAO.getList(search);

		return ResponseEntity.ok(Map.of(
			"codeList", list,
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

	@RequestMapping(value = "/code/detail", method = {RequestMethod.GET, RequestMethod.POST})
	public String detail(HttpServletRequest req, Model model) {
		String cd = req.getParameter("cd");
		CodeDTO code = codeDAO.getDetail(cd);
		model.addAttribute("code", code);
		return CommUtil.getLoginUser(req).getContextSubPath()+"/code/detail";
	}

	@RequestMapping(value = "/code/write", method = RequestMethod.GET)
	public String writeForm(HttpServletRequest req, Model model) {
		return CommUtil.getLoginUser(req).getContextSubPath()+"/code/write";
	}

	@RequestMapping(value = "/code/doWrite", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doWrite(@ModelAttribute("codeForm") CodeDTO code, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		String validationError = validateRequiredFields(req);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}

		code.setDelYn("N");
		code.setRegUserId(loginUser.getId());
		codeDAO.insert(code);
		CodeCache.refresh();
		return SaveResponse.success(req, "/code/list" + buildListQuery(req));
	}

	@RequestMapping(value = "/code/update", method = {RequestMethod.GET, RequestMethod.POST})
	public String updateForm(HttpServletRequest req, Model model) {
		String cd = req.getParameter("cd");
		CodeDTO code = codeDAO.getDetail(cd);
		model.addAttribute("code", code);
		return CommUtil.getLoginUser(req).getContextSubPath()+"/code/update";
	}

	@RequestMapping(value = "/code/doUpdate", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doUpdate(@ModelAttribute("codeForm") CodeDTO code, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		String validationError = validateRequiredFields(req);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}

		code.setUpdUserId(loginUser.getId());

		codeDAO.update(code);
		CodeCache.refresh();
		return SaveResponse.success(req, "/code/detail" + buildDetailQuery(req, code.getCd()));
	}

	@RequestMapping(value = "/code/delete", method = {RequestMethod.POST})
	public String deleteCode(HttpServletRequest req) throws UnsupportedEncodingException {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) return "redirect:/login";

		CodeDTO code = new CodeDTO();
		code.setCd(req.getParameter("cd"));
		code.setUpdUserId(loginUser.getId());
		code.setDelYn("Y");
		codeDAO.update(code);

		CodeCache.refresh();
		return "redirect:/code/list" + buildListQuery(req);
	}

	private String validateRequiredFields(HttpServletRequest req) {
		if (isBlank(req.getParameter("grp"))) return "requiredGrp";
		if (isBlank(req.getParameter("cd"))) return "requiredCd";
		return null;
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private String encode(String value) {
		return java.net.URLEncoder.encode(value == null ? "" : value, java.nio.charset.StandardCharsets.UTF_8);
	}

	private String buildListQuery(HttpServletRequest req) throws UnsupportedEncodingException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
        appendQuery(query, "sortField", req.getParameter("sortField"));
        appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchGrp", req.getParameter("searchGrp"));
		appendQuery(query, "searchCd", req.getParameter("searchCd"));
		appendQuery(query, "searchNm", req.getParameter("searchNm"));
		appendQuery(query, "searchSort", req.getParameter("searchSort"));
		appendQuery(query, "searchUseYn", req.getParameter("searchUseYn"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private String buildDetailQuery(HttpServletRequest req, String cd) throws UnsupportedEncodingException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "cd", cd);
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
        appendQuery(query, "sortField", req.getParameter("sortField"));
        appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchGrp", req.getParameter("searchGrp"));
		appendQuery(query, "searchCd", req.getParameter("searchCd"));
		appendQuery(query, "searchNm", req.getParameter("searchNm"));
		appendQuery(query, "searchSort", req.getParameter("searchSort"));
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
