package hello.fileuploads.controller;


import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.util.Collection;

@Slf4j
@Controller
@RequestMapping("/servlet/v1")
public class ServletUploadControllerV1 {

    @GetMapping("/upload")
    public String newFile() {
        return "upload-form";
    }

    @PostMapping("/upload")
    public String saveFileV1(HttpServletRequest request) throws ServletException, IOException {
        log.info("request={}",request); // RequestFacade 객체가 아닌 StandarMultiPartHttpServletRequest 객체 출력됨

        String itemName = request.getParameter("itemName");
        log.info("itemName={}",itemName);

        //첨부 파일
        Collection<Part> parts = request.getParts();
        log.info("parts={}",parts);

        return "upload-form";
    }
}
