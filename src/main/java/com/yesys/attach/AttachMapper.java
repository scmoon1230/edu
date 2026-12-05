package com.yesys.attach;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AttachMapper {
    List<AttachDTO> selectAttachList(@Param("parentTable") String parentTable, @Param("parentId") String parentId,
        @Param("filePurpose") String filePurpose);

    AttachDTO selectAttachForUpdate(@Param("id") String id,
        @Param("parentTable") String parentTable, @Param("parentId") String parentId,
        @Param("filePurpose") String filePurpose);

    java.util.Map<String, Object> selectMenuSummary(@Param("menu") String menu);

    long selectMaxAttachNumber();

    int insertAttach(@Param("file") AttachDTO file, @Param("userId") String userId,
        @Param("parentTable") String parentTable, @Param("parentId") String parentId,
        @Param("filePurpose") String filePurpose);

    int deleteAttach(@Param("id") String id,
        @Param("parentTable") String parentTable, @Param("parentId") String parentId,
        @Param("filePurpose") String filePurpose);

    Integer acquireIdLock();

    Integer releaseIdLock();
}
