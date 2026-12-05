package hello.fileuploads.domain;

import lombok.Data;

@Data
public class UploadFile {

    // 사용자가 업로드한 파일/이미지명
    private String uploadFileName;

    // 서버에서 관리하는 파일/이미지명
    // -> 사용자 2명이 똑같은 파일명을 업로드하면 서버에서 파일이 上書き되기 떄문에
    // 서버에서는 UUID 등을 통해 파일명을 안 겹치게 만들어야 한다.
    private String storeFileName;

    public UploadFile(String uploadFileName, String storeFileName) {
        this.uploadFileName = uploadFileName;
        this.storeFileName = storeFileName;
    }
}
