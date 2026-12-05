package com.yesys.org;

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
public class OrgController {
	private final OrgDAO orgDAO = new OrgDAO();

	@InitBinder("orgForm")
	public void initWriteBinder(WebDataBinder binder) {
		binder.setAllowedFields("year", "parentId", "id", "nm", "sort", "comment", "useYn");
	}

	@RequestMapping(value = "/org/list", method = {RequestMethod.GET, RequestMethod.POST})
	public String list(@ModelAttribute("orgSearch") OrgDTO search, HttpServletRequest req, Model model) {
        if (req.getParameter("searchYear") == null) {
            search.setSearchYear(String.valueOf(java.time.LocalDate.now(java.time.ZoneId.of("Asia/Seoul")).getYear()));
        }
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));


        model.addAttribute("orgYears", orgDAO.getYears());
		return CommUtil.getLoginUser(req).getContextSubPath()+"/org/list";
	}

	@RequestMapping(value = "/org/listContent", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> listContent(@ModelAttribute("orgSearch") OrgDTO search, HttpServletRequest req) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));

		com.yesys.comm.PageDTO pageInfo = new com.yesys.comm.PageDTO(search.getPage(), orgDAO.getCount(search), CommUtil.getLoginUser(req).getContextSubPath(), search.getRecordPerPage());
		search.setPage(pageInfo.getPage());
		search.setRecordPerPage(pageInfo.getRecordPerPage());
		List<OrgDTO> list = orgDAO.getList(search);

		return ResponseEntity.ok(Map.of(
			"orgList", list,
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

	@RequestMapping(value = "/org/detail", method = {RequestMethod.GET, RequestMethod.POST})
	public String detail(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		OrgDTO org = orgDAO.getDetail(id, req.getParameter("year"));
		model.addAttribute("org", org);
		return CommUtil.getLoginUser(req).getContextSubPath()+"/org/detail";
	}

	@RequestMapping(value = "/org/write", method = RequestMethod.GET)
	public String writeForm(HttpServletRequest req, Model model) {
		return CommUtil.getLoginUser(req).getContextSubPath()+"/org/write";
	}

	@RequestMapping(value = "/org/doWrite", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doWrite(@ModelAttribute("orgForm") OrgDTO org, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		String validationError = validateRequiredFields(org);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}

		org.setDelYn("N");
		org.setRegUserId(loginUser.getId());
		if (orgDAO.getDetail(org.getId(), org.getYear()) != null) return SaveResponse.validation("duplicateId");
		orgDAO.insert(org);
		
		return SaveResponse.success(req, "/org/list" + buildListQuery(req));
	}

	@RequestMapping(value = "/org/update", method = {RequestMethod.GET, RequestMethod.POST})
	public String updateForm(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		OrgDTO org = orgDAO.getDetail(id, req.getParameter("year"));
		model.addAttribute("org", org);
		return CommUtil.getLoginUser(req).getContextSubPath()+"/org/update";
	}

	@RequestMapping(value = "/org/doUpdate", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doUpdate(@ModelAttribute("orgForm") OrgDTO org, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		String validationError = validateRequiredFields(org);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}

		org.setUpdUserId(loginUser.getId());

		if (orgDAO.getDetail(org.getId(), org.getYear()) == null) return ResponseEntity.status(404).body(Map.of("message", "부서를 찾을 수 없습니다."));
		orgDAO.update(org);
		
		return SaveResponse.success(req, "/org/detail" + buildDetailQuery(req, org.getId()));
	}

    @RequestMapping(value = "/org/delete", method = RequestMethod.POST, produces = "application/json")
    public ResponseEntity<Map<String, Object>> deleteOrg(HttpServletRequest req) throws UnsupportedEncodingException {
        String id = req.getParameter("id");
        OrgDTO org = orgDAO.getDetail(id, req.getParameter("year"));
        if (org == null) return ResponseEntity.status(404).body(Map.of("message", "부서를 찾을 수 없습니다."));
        OrgDTO children = new OrgDTO();
        children.setSearchParentId(id);
        children.setSearchYear(org.getYear());
        children.setSearchDelYn("N");
        if (orgDAO.getCount(children) > 0) return ResponseEntity.badRequest().body(Map.of("message", "하위 부서를 먼저 삭제하거나 이동하세요."));
        org.setDelYn("Y");
        org.setUpdUserId(CommUtil.getLoginUser(req).getId());
        orgDAO.delete(org);
        return SaveResponse.success(req, "/org/list" + buildListQuery(req));
    }
    @RequestMapping(value = "/org/createNextYear", method = RequestMethod.POST, produces = "application/json")
    public ResponseEntity<Map<String, Object>> createNextYear(HttpServletRequest req) {
        int year = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Seoul")).getYear();
        try {
            int count = orgDAO.createNextYear(String.valueOf(year), String.valueOf(year + 1), CommUtil.getLoginUser(req).getId());
            return ResponseEntity.ok(Map.of("year", year + 1, "count", count));
        } catch (IllegalStateException error) {
            return ResponseEntity.badRequest().body(Map.of("message", error.getMessage()));
        }
    }

    @ModelAttribute
    public void requireManager(HttpServletRequest req) {
        UserDTO user = CommUtil.getLoginUser(req);
        if (user == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED);
        if (!"ADMIN".equals(user.getRoleCd()) && !"MANAGER".equals(user.getRoleCd()))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(org.apache.ibatis.exceptions.PersistenceException.class)
    public ResponseEntity<Map<String, Object>> databaseError(org.apache.ibatis.exceptions.PersistenceException error) {
        Throwable cause = error;
        while (cause != null) {
            if (cause instanceof java.sql.SQLException && ((java.sql.SQLException) cause).getErrorCode() == 1062)
                return ResponseEntity.status(409).body(Map.of("message", "부서 ID 또는 정렬 순서가 중복되었습니다."));
            cause = cause.getCause();
        }
        return ResponseEntity.status(500).body(Map.of("message", "부서 처리에 실패했습니다. 다시 시도하세요."));
    }

    private String validateRequiredFields(OrgDTO org) {
        if (isBlank(org.getYear()) || org.getYear().length() > 50) return "invalidValue";
        if (isBlank(org.getId())) return "requiredId";
        if (isBlank(org.getNm())) return "requiredNm";
        if (org.getId().length() > 50 || org.getNm().length() > 50 || (org.getParentId() != null && org.getParentId().length() > 50)) return "fieldTooLong";
        if (!"Y".equals(org.getUseYn()) && !"N".equals(org.getUseYn())) return "invalidValue";
        
        if (isBlank(org.getSort())) org.setSort(null);
        else {
            try { Integer.parseInt(org.getSort()); } catch (NumberFormatException e) { return "invalidValue"; }
        }
        java.util.Set<String> visited = new java.util.HashSet<>();
        visited.add(org.getId().toLowerCase(java.util.Locale.ROOT));
        String parentId = org.getParentId();
        while (!isBlank(parentId)) {
            if (!visited.add(parentId.toLowerCase(java.util.Locale.ROOT))) return "invalidParent";
            OrgDTO parent = orgDAO.getDetail(parentId, org.getYear());
            if (parent == null || "Y".equals(parent.getDelYn())) return "invalidParent";
            parentId = parent.getParentId();
        }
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
		appendQuery(query, "searchYear", req.getParameter("searchYear"));
        appendQuery(query, "searchParentId", req.getParameter("searchParentId"));
		appendQuery(query, "searchId", req.getParameter("searchId"));
		appendQuery(query, "searchNm", req.getParameter("searchNm"));
		appendQuery(query, "searchSort", req.getParameter("searchSort"));
		appendQuery(query, "searchUseYn", req.getParameter("searchUseYn"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private String buildDetailQuery(HttpServletRequest req, String id) throws UnsupportedEncodingException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "id", id);
        appendQuery(query, "year", req.getParameter("year"));
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
        appendQuery(query, "sortField", req.getParameter("sortField"));
        appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchYear", req.getParameter("searchYear"));
        appendQuery(query, "searchParentId", req.getParameter("searchParentId"));
		appendQuery(query, "searchId", req.getParameter("searchId"));
		appendQuery(query, "searchNm", req.getParameter("searchNm"));
		appendQuery(query, "searchSort", req.getParameter("searchSort"));
		appendQuery(query, "searchUseYn", req.getParameter("searchUseYn"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private void appendQuery(StringBuilder query, String name, String value) throws UnsupportedEncodingException {
		if (value == null || (value.isEmpty() && !"searchYear".equals(name))) return;
		if (query.length() > 0) query.append('&');
		query.append(name).append('=').append(java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8));
	}
}
