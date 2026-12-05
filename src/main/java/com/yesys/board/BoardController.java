package com.yesys.board;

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
public class BoardController {
	private final BoardDAO boardDAO = new BoardDAO();
    private final com.yesys.attach.AttachService attachService = new com.yesys.attach.AttachService();

	@InitBinder("boardForm")
	public void initWriteBinder(WebDataBinder binder) {
		binder.setAllowedFields("id", "title", "content");
	}

	@RequestMapping(value = "/board/list", method = {RequestMethod.GET, RequestMethod.POST})
	public String list(@ModelAttribute("boardSearch") BoardDTO search, HttpServletRequest req, Model model) {

		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));


		return CommUtil.getLoginUser(req).getContextSubPath()+"/board/list";
	}

	@RequestMapping(value = "/board/listContent", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> listContent(@ModelAttribute("boardSearch") BoardDTO search, HttpServletRequest req) {

		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));

		com.yesys.comm.PageDTO pageInfo = new com.yesys.comm.PageDTO(search.getPage(), boardDAO.getCount(search), CommUtil.getLoginUser(req).getContextSubPath(), search.getRecordPerPage());
		search.setPage(pageInfo.getPage());
		search.setRecordPerPage(pageInfo.getRecordPerPage());
		List<BoardDTO> list = boardDAO.getList(search);

		return ResponseEntity.ok(Map.of(
			"boardList", list,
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

	@RequestMapping(value = "/board/detail", method = {RequestMethod.GET, RequestMethod.POST})
	public String detail(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		BoardDTO board = boardDAO.getDetail(id);
		model.addAttribute("board", board);
        model.addAttribute("attachments", attachService.list("board", board == null ? null : board.getId()));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/board/detail";
	}

	@RequestMapping(value = "/board/write", method = RequestMethod.GET)
	public String writeForm(HttpServletRequest req, Model model) {
		return CommUtil.getLoginUser(req).getContextSubPath()+"/board/write";
	}

	@RequestMapping(value = "/board/doWrite", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doWrite(@ModelAttribute("boardForm") BoardDTO board, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		if (isBlank(req.getParameter("title"))) {
			return SaveResponse.validation("requiredTitle");
		}

		board.setDelYn("N");
		board.setRegUserId(loginUser.getId());
		try {
            saveAttachments(req, board, loginUser, true);
        } catch (IllegalArgumentException | java.io.IOException e) {
            return SaveResponse.failure(e);
        }
		return SaveResponse.success(req, "/board/list" + buildListQuery(req));
	}

	@RequestMapping(value = "/board/update", method = {RequestMethod.GET, RequestMethod.POST})
	public String updateForm(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		BoardDTO board = boardDAO.getDetail(id);
		model.addAttribute("board", board);
        model.addAttribute("attachments", attachService.list("board", board == null ? null : board.getId()));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/board/update";
	}

	@RequestMapping(value = "/board/doUpdate", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doUpdate(@ModelAttribute("boardForm") BoardDTO board, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		if (isBlank(req.getParameter("id"))) {
			return SaveResponse.validation("requiredId");
		}
		if (isBlank(req.getParameter("title"))) {
			return SaveResponse.validation("requiredTitle");
		}

		board.setUpdUserId(loginUser.getId());

		try {
            saveAttachments(req, board, loginUser, false);
        } catch (IllegalArgumentException | java.io.IOException e) {
            return SaveResponse.failure(e);
        }
		return SaveResponse.success(req, "/board/detail" + buildDetailQuery(req, board.getId()));
	}

	@RequestMapping(value = "/board/delete", method = {RequestMethod.POST})
	public String deleteBoard(HttpServletRequest req) throws UnsupportedEncodingException {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) return "redirect:/login";

		BoardDTO board = new BoardDTO();
		board.setId(req.getParameter("id"));
		board.setUpdUserId(loginUser.getId());
		board.setDelYn("Y");
		boardDAO.update(board);

		return "redirect:/board/list" + buildListQuery(req);
	}

	private void saveAttachments(HttpServletRequest req, BoardDTO board, UserDTO user, boolean create) throws java.io.IOException {
        java.util.List<org.springframework.web.multipart.MultipartFile> files =
            req instanceof org.springframework.web.multipart.MultipartHttpServletRequest multipart
                ? multipart.getFiles("files") : java.util.Collections.emptyList();
        String[] selected = req.getParameterValues("deleteAttachIds");
        java.util.List<String> deleted = create || selected == null
            ? java.util.Collections.emptyList() : java.util.Arrays.asList(selected);
        attachService.save(BoardAttachments.target(board, user, create), files, deleted, user.getId());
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
		appendQuery(query, "searchId", req.getParameter("searchId"));
		appendQuery(query, "searchTitle", req.getParameter("searchTitle"));
		appendQuery(query, "searchContent", req.getParameter("searchContent"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private String buildDetailQuery(HttpServletRequest req, String id) throws UnsupportedEncodingException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "id", id);
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
        appendQuery(query, "sortField", req.getParameter("sortField"));
        appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchId", req.getParameter("searchId"));
		appendQuery(query, "searchTitle", req.getParameter("searchTitle"));
		appendQuery(query, "searchContent", req.getParameter("searchContent"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private void appendQuery(StringBuilder query, String name, String value) throws UnsupportedEncodingException {
		if (value == null || value.isEmpty()) return;
		if (query.length() > 0) query.append('&');
		query.append(name).append('=').append(java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8));
	}
}
