package com.yesys.attach;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.sql.SQLException;
import org.apache.ibatis.exceptions.PersistenceException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.apache.ibatis.session.SqlSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.yesys.comm.MyBatisUtil;



public class AttachService {
    // globalPrprtList와 동일한 캐시를 사용한다. 캐시 로딩 전에는 생성 시 읽지 않는다.
    public static Path storageRoot() {
        java.util.List<com.yesys.prprt.PrprtDTO> globalPrprtList =
            com.yesys.prprt.PrprtCache.getPrprtList();
        for (com.yesys.prprt.PrprtDTO prprt : globalPrprtList) {
            if (!"UPLOAD_ROOT".equals(prprt.getPrprtKey())) continue;
            String configured = prprt.getPrprtValue();
            if (configured == null || configured.isBlank()) configured = prprt.getDefaultValue();
            if (configured == null || configured.isBlank()) break;
            try {
                return Path.of(configured.trim()).toAbsolutePath().normalize();
            } catch (InvalidPathException e) {
                throw new IllegalStateException("환경설정 UPLOAD_ROOT 경로가 올바르지 않습니다.", e);
            }
        }
        throw new IllegalStateException("환경설정 UPLOAD_ROOT 값을 지정하세요.");
    }
    static String formatTotalMb(Object totalKb) {
        return new java.math.BigDecimal(Objects.toString(totalKb, "0"))
            .divide(java.math.BigDecimal.valueOf(1024), 2, java.math.RoundingMode.HALF_UP)
            .toPlainString();
    }
    public Map<String, Object> menuSummary(String menu) {
        Map<String, Object> summary = new HashMap<>();
        summary.put("fileCount", 0L);
        summary.put("totalKb", 0L);
        if (Set.of("board", "user", "student").contains(menu)) {
            try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
                Map<String, Object> result = session.getMapper(AttachMapper.class).selectMenuSummary(menu);
                if (result != null) summary.putAll(result);
            }
        }
        summary.put("totalMbDisplay", formatTotalMb(summary.get("totalKb")));
        return summary;
    }
    public List<AttachDTO> list(String parentTable, String parentId) {
        return list(parentTable, parentId, null);
    }

    public List<AttachDTO> list(String parentTable, String parentId, String filePurpose) {
        if (parentTable == null || parentTable.isBlank() || parentId == null || parentId.isBlank()) return Collections.emptyList();
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.getMapper(AttachMapper.class).selectAttachList(parentTable, parentId, filePurpose);
        } catch (PersistenceException e) {
            throw new IllegalStateException("첨부 조회에 실패했습니다.", e);
        }
    }

    public Path resolve(AttachDTO file) {
        Path root = storageRoot();
        Path path = root.resolve(file.getPath()).resolve(file.getSaveFileNm()).normalize();
        if (!path.startsWith(root) || !Files.isRegularFile(path))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "첨부파일을 찾을 수 없습니다.");
        return path;
    }

    private static final Set<String> EXECUTABLE_EXTENSIONS = Set.of(
        "exe", "com", "dll", "sys", "scr", "cpl", "msi", "msp", "mst",
        "bat", "cmd", "ps1", "psm1", "psd1", "vbs", "vbe", "js", "jse", "wsf", "wsh", "hta",
        "sh", "bash", "zsh", "ksh", "run", "bin", "app", "dmg", "pkg", "deb", "rpm",
        "jar", "war", "class", "jsp", "jspx", "php", "phtml", "asp", "aspx", "cgi", "pl", "py", "rb"
    );

    private static void validateUpload(MultipartFile file) throws IOException {
        String name = file.getOriginalFilename();
        if (name == null || name.isBlank()) return;
        name = name.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).stripTrailing();
        // Ignore trailing dots/spaces that Windows may discard when resolving filenames.
        name = name.replaceAll("[. ]+$", "");
        int dot = name.lastIndexOf('.');
        String extension = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (EXECUTABLE_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("실행파일은 첨부할 수 없습니다.");
        }
        // Inspect content too, so renaming a native executable does not bypass the check.
        try (InputStream input = file.getInputStream()) {
            byte[] header = input.readNBytes(4);
            if (header.length >= 2 && ((header[0] == 'M' && header[1] == 'Z')
                    || (header[0] == '#' && header[1] == '!'))) {
                throw new IllegalArgumentException("실행파일은 첨부할 수 없습니다.");
            }
            if (header.length == 4) {
                int magic = (header[0] & 0xff) << 24 | (header[1] & 0xff) << 16
                    | (header[2] & 0xff) << 8 | (header[3] & 0xff);
                if (magic == 0x7f454c46 || magic == 0xfeedface || magic == 0xcefaedfe
                        || magic == 0xfeedfacf || magic == 0xcffaedfe
                        || magic == 0xcafebabe || magic == 0xbebafeca
                        || magic == 0xcafebabf || magic == 0xbfbafeca) {
                    throw new IllegalArgumentException("실행파일은 첨부할 수 없습니다.");
                }
            }
        }
    }

    public void save(AttachTarget target, List<MultipartFile> files, List<String> deleteIds, String userId) throws IOException {
        save(target, files, deleteIds, userId, "DEFAULT");
    }

    public void save(AttachTarget target, List<MultipartFile> files, List<String> deleteIds,
                     String userId, String attachmentPurpose) throws IOException {
        saveGroupsInternal(target, List.of(new UploadGroup(attachmentPurpose, files, deleteIds)), () -> userId);
    }

    public record UploadGroup(String purpose, List<MultipartFile> files, List<String> deleteIds) {}

    /** Save all purpose groups together with the owning record in one transaction. */
    public void save(AttachTarget target, List<MultipartFile> files, List<String> deleteIds, java.util.function.Supplier<String> userId) throws IOException {
        saveGroupsInternal(target, List.of(new UploadGroup("DEFAULT", files, deleteIds)), userId);
    }
    public void saveGroups(AttachTarget target, List<UploadGroup> uploads, String userId) throws IOException {
        saveGroupsInternal(target, uploads, () -> userId);
    }
    private void saveGroupsInternal(AttachTarget target, List<UploadGroup> uploads, java.util.function.Supplier<String> userId) throws IOException {
        List<UploadGroup> groups = new ArrayList<>();
        for (UploadGroup upload : uploads) {
            String purpose = upload.purpose() == null || upload.purpose().isBlank()
                ? "DEFAULT" : upload.purpose().trim();
            if (purpose.codePointCount(0, purpose.length()) > 50
                    || purpose.codePoints().anyMatch(Character::isISOControl)) {
                throw new IllegalArgumentException("첨부파일 용도는 제어문자 없이 50자 이내로 입력하세요.");
            }
            for (MultipartFile file : upload.files()) validateUpload(file);
            groups.add(new UploadGroup(purpose, upload.files(), upload.deleteIds()));
        }
        boolean managesFiles = groups.stream().anyMatch(group -> !group.deleteIds().isEmpty()
            || group.files().stream().anyMatch(file -> file.getOriginalFilename() != null
                && !file.getOriginalFilename().isBlank()));
        Path root = managesFiles ? storageRoot() : null;
        List<Path> written = new ArrayList<>();
        Map<Path, Path> deleted = new LinkedHashMap<>();
        boolean committed = false;
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(false)) {
            AttachMapper mapper = session.getMapper(AttachMapper.class);
            boolean locked = false;
            try {
                // A database-wide lock protects sequential IDs across application instances.
                if (!Integer.valueOf(1).equals(mapper.acquireIdLock()))
                    throw new IOException("첨부 저장이 지연되고 있습니다. 다시 시도하세요.");
                locked = true;
                target.lockForUpdate(session);
                Map<String, AttachDTO> selectedFiles = new LinkedHashMap<>();
                Map<String, String> selectedPurposes = new LinkedHashMap<>();
                // Match both owner and purpose before changing any files or menu data.
                for (UploadGroup group : groups) {
                    for (String id : new LinkedHashSet<>(group.deleteIds())) {
                        AttachDTO attachment = mapper.selectAttachForUpdate(
                            id, target.parentTable(), target.parentId(), group.purpose());
                        if (attachment == null) {
                            throw new IllegalArgumentException("현재 항목과 용도에 속한 첨부파일만 삭제할 수 있습니다.");
                        }
                        selectedFiles.put(id, attachment);
                        selectedPurposes.put(id, group.purpose());
                    }
                }
                target.save(session);
                String parentTable = target.parentTable();
                String parentId = target.parentId();
                if (parentTable == null || parentTable.isBlank() || parentId == null || parentId.isBlank()
                        || parentId.codePointCount(0, parentId.length()) > 50) {
                    throw new IllegalArgumentException("첨부파일 부모 정보가 올바르지 않습니다.");
                }
                long next = mapper.selectMaxAttachNumber();
                String relative = "attach/" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
                for (UploadGroup group : groups) {
                    for (MultipartFile file : group.files()) {
                        String original = file.getOriginalFilename();
                        if (original == null || original.isBlank()) continue;
                        original = original.replace('\\', '/');
                        original = original.substring(original.lastIndexOf('/') + 1);
                        if (original.isBlank() || original.codePointCount(0, original.length()) > 50 || original.chars().anyMatch(c -> c < 32))
                            throw new IllegalArgumentException("원래 파일명은 1~50자로 입력하세요.");
                        int dot = original.lastIndexOf('.');
                        String extension = dot > 0 ? original.substring(dot + 1) : "";
                        if (!extension.isEmpty() && !extension.matches("[A-Za-z0-9]{1,13}"))
                            throw new IllegalArgumentException("파일 확장자는 영문 또는 숫자 13자 이내여야 합니다.");
                        String saved = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);
                        Path directory = root.resolve(relative);
                        Files.createDirectories(directory);
                        Path destination = directory.resolve(saved);
                        written.add(destination);
                        long sizeBytes;
                        try (InputStream input = file.getInputStream()) { sizeBytes = Files.copy(input, destination); }
                        // Store whole KB, rounding up any partial KB (an empty file remains 0).
                        long sizeKb = sizeBytes / 1024 + (sizeBytes % 1024 == 0 ? 0 : 1);
                        String id = String.format(Locale.ROOT, "at%010d", ++next);
                        mapper.insertAttach(new AttachDTO(id, relative, original, saved, sizeKb), userId.get(), parentTable, parentId, group.purpose());
                    }
                    }
                // Allocate new IDs before hard deletion so replacements get distinct IDs.
                for (Map.Entry<String, AttachDTO> entry : selectedFiles.entrySet()) {
                    AttachDTO attachment = entry.getValue();
                    Path path = root.resolve(attachment.getPath()).resolve(attachment.getSaveFileNm()).normalize();
                    deleteFile(root, path, deleted);
                    mapper.deleteAttach(entry.getKey(), parentTable, parentId, selectedPurposes.get(entry.getKey()));
                }
                session.commit(true);
                committed = true;
            } catch (SQLException | PersistenceException e) {
                session.rollback(true);
                throw new IOException("첨부 저장에 실패했습니다.", e);
            } catch (IOException | RuntimeException e) {
                session.rollback(true);
                throw e;
            } finally {
                finishDeletedFiles(deleted, committed);
                if (locked) {
                    try {
                        mapper.releaseIdLock();
                    } catch (PersistenceException e) {
                        org.apache.logging.log4j.LogManager.getLogger(AttachService.class).error("첨부 ID 잠금 해제 실패", e);
                    }
                }
            }
        } finally {
            if (!committed) for (Path path : written) {
                try { Files.deleteIfExists(path); }
                catch (IOException e) { org.apache.logging.log4j.LogManager.getLogger(AttachService.class).error("첨부파일 정리 실패: {}", path, e); }
            }
        }
    }

    /**
     * Keep a recovery copy until the database transaction completes.
     * Missing files do not prevent removal of stale attachment records.
     */
    private static void deleteFile(Path root, Path path, Map<Path, Path> backups) throws IOException {
        root = root.toAbsolutePath().normalize();
        path = path.toAbsolutePath().normalize();
        if (!path.startsWith(root) || path.equals(root))
            throw new IOException("첨부 저장 경로 밖의 파일은 삭제할 수 없습니다.");
        java.nio.file.attribute.BasicFileAttributes attributes;
        try {
            attributes = Files.readAttributes(path, java.nio.file.attribute.BasicFileAttributes.class,
                LinkOption.NOFOLLOW_LINKS);
        } catch (NoSuchFileException e) {
            return;
        }
        if (!attributes.isRegularFile() || !path.toRealPath().startsWith(root.toRealPath()))
            throw new IOException("첨부파일 삭제 경로가 올바르지 않습니다.");
        Path backup = Files.createTempFile(path.getParent(), ".attach-delete-", ".bak");
        try {
            Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
        } catch (IOException e) {
            try { Files.deleteIfExists(backup); } catch (IOException cleanup) { e.addSuppressed(cleanup); }
            throw e;
        }
        backups.put(path, backup);
        Files.delete(path);
    }

    private static void finishDeletedFiles(Map<Path, Path> backups, boolean committed) {
        for (Map.Entry<Path, Path> entry : backups.entrySet()) {
            try {
                if (committed) {
                    Files.deleteIfExists(entry.getValue());
                } else {
                    Files.move(entry.getValue(), entry.getKey(), StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                // Preserve the recovery copy if restoration fails.
                org.apache.logging.log4j.LogManager.getLogger(AttachService.class).error(
                    "첨부파일 삭제 후 정리/복구 실패 (commit={}): {} -> {}",
                    committed, entry.getValue(), entry.getKey(), e);
            }
        }
    }

}
