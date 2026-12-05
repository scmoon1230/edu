package com.yesys.attach;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Locale;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class AttachController {
    private final AttachService service = new AttachService();

    private final java.util.Map<String, AttachOwner> owners = new java.util.HashMap<>();

    public AttachController(java.util.List<AttachOwner> providers) {
        for (AttachOwner provider : providers) {
            if (owners.putIfAbsent(provider.menu(), provider) != null)
                throw new IllegalStateException("Duplicate attachment menu: " + provider.menu());
        }
    }

    @GetMapping("/attach/file")
    public void download(@RequestParam("menu") String menu,
                         @RequestParam("key") String key,
                         @RequestParam(value="subKey", defaultValue="") String subKey,
                         @RequestParam("id") String id,
                         @RequestParam(value="preview", defaultValue="false") boolean preview,
                         jakarta.servlet.http.HttpServletRequest request,
                         HttpServletResponse response) throws IOException {
        AttachOwner owner = owners.get(menu);
        if (owner == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        String parentId = owner.parentId(key, subKey, request);
        AttachDTO file = service.list(owner.parentTable(), parentId).stream().filter(a -> a.getId().equals(id)).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Path path = service.resolve(file);
        boolean inline = preview && file.isImage();
        String mime = "application/octet-stream";
        if (inline) {
            String extension = file.getSaveFileNm().substring(file.getSaveFileNm().lastIndexOf('.')+1).toLowerCase(Locale.ROOT);
            mime = "image/" + (extension.equals("jpg") ? "jpeg" : extension);
        }
        response.setContentType(mime);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "private, no-store");
        response.setHeader("Content-Disposition", (inline ? ContentDisposition.inline() : ContentDisposition.attachment())
            .filename(file.getOrgFileNm(), StandardCharsets.UTF_8).build().toString());
        response.setContentLengthLong(Files.size(path));
        Files.copy(path, response.getOutputStream());
    }
}
