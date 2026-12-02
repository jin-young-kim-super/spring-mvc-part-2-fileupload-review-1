package hello.fileuploads.controller;


import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * 스프링은 MultipartFile 인터페이스로 multipart/form-data를 매우 편리하게 제공한다.
 * -> 그래봤자 우리가 이전 시간에 배웠던 서블릿 코드들이 내부에 그대로 동작할 뿐이다.
 */

@Slf4j
@Controller
@RequestMapping("/spring")
public class SpringUploadController {

    @Value("${file.dir}")
    private String fileDir;

    @GetMapping("/upload")
    public String newFile() {
        return "upload-form";
    }

    @PostMapping("/upload")
    public String upload(
            @RequestParam("itemName") String itemName, // 상품명은 form 태그에서 itemName!
            @RequestParam("file") MultipartFile file, // 파일은 form 태그에서 file!!
            HttpServletRequest request
    ) throws IOException {

        log.info("requests={}",request);
        log.info("상품명={}",itemName);
        log.info("multipartFile={}",file);

        if(!file.isEmpty()) {
            String fullPath = fileDir + file.getOriginalFilename();
            log.info("파일 저장 fullPath={}",fullPath);
            file.transferTo(new File(fullPath));
        }

        return "upload-form";
    }
}
