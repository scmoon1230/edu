package com.yesys.attach;

public class AttachDTO {
    private final String id, path, orgFileNm, saveFileNm;
    private final Long fileSize;
    public AttachDTO(String id, String path, String orgFileNm, String saveFileNm) {
        this(id, path, orgFileNm, saveFileNm, null);
    }
    public AttachDTO(String id, String path, String orgFileNm, String saveFileNm, Long fileSize) {
        this.id = id;
        this.path = path;
        this.orgFileNm = orgFileNm;
        this.saveFileNm = saveFileNm;
        this.fileSize = fileSize;
    }
    public Long getFileSize() { return fileSize; }
    public String getId() { return id; }
    public String getPath() { return path; }
    public String getOrgFileNm() { return orgFileNm; }
    public String getSaveFileNm() { return saveFileNm; }
    public boolean isImage() {
        return saveFileNm.toLowerCase(java.util.Locale.ROOT).matches(".*\\.(png|jpg|jpeg|gif|webp|bmp)");
    }
}
