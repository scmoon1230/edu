# 첨부파일 관리

첨부파일은 attach.parent_table과 attach.parent_id로 소유 항목에 연결합니다.
일반 메뉴의 부모 ID는 해당 테이블의 id이며, 프로젝트 수행은 project_id:run_seq입니다.
현재 화면의 첨부는 file_purpose DEFAULT로 저장합니다.
파라미터를 생략하거나 빈 값을 보내면 DEFAULT이며, 50자 이내의 다른 용도도 전달할 수 있습니다.
현재 각 화면은 attachmentPurpose=DEFAULT를 전달합니다.

## 조회와 다운로드
AttachService.list(parentTable, parentId)는 해당 항목의 삭제되지 않은 첨부를 반환합니다.
각 메뉴의 AttachOwner는 menu(), parentTable(), parentId(key, subKey, request)를 구현합니다.
parentId는 항목 존재와 조회 권한을 확인한 뒤 DB에서 읽은 키를 반환합니다.
다운로드는 이 부모 정보로 조회한 첨부에만 허용됩니다.

## 저장과 삭제
AttachService.save(target, files, deleteIds, userId, attachmentPurpose)를 호출합니다.
AttachTarget.lockForUpdate(session)는 기존 항목을 잠그고 수정 권한을 검사합니다.
AttachTarget.save(session)는 메뉴 데이터를 저장하며 생성된 기본키를 DTO에 반영합니다.
부모 정보를 반환하는 parentTable(), parentId()도 구현해야 합니다.
콜백에서 별도의 세션을 열거나 commit/rollback하지 않습니다.

서비스는 같은 트랜잭션에서 메뉴를 저장한 뒤 생성된 부모 키를 첨부 INSERT에 지정합니다.
삭제 대상은 부모 테이블과 부모 ID까지 일치하는 첨부만 허용합니다.
첨부 ID 발급 잠금과 파일 삭제 복구본을 유지하며 저장 실패 시 DB와 파일을 복구합니다.
이미 없는 파일은 첨부 레코드만 정리합니다.
프로세스 강제 종료 또는 복구 I/O 실패 시 수동 정리가 필요할 수 있습니다.

## 화면
모델의 attachments에 AttachService.list(parentTable, parentId) 결과를 지정합니다.
공통 attachList.jsp에 attachmentMenu, attachmentKey, attachmentSubKey를 전달합니다.
수정 화면에서는 allowAttachmentDelete=true를 지정합니다.
업로드 폼은 multipart/form-data이며 파일 필드명은 files, 삭제 체크박스는 deleteAttachIds입니다.
userId는 요청 파라미터가 아닌 로그인 사용자에서 가져옵니다.

## 저장 경로
PrprtCache의 UPLOAD_ROOT 설정을 사용하며 값이 비어 있으면 default_value를 사용합니다.
둘 다 비어 있으면 파일 작업을 중단합니다.
설정 변경은 다음 파일 작업부터 적용되며 진행 중인 저장은 시작 시 읽은 경로를 사용합니다.
