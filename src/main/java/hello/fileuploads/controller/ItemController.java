package hello.fileuploads.controller;


import hello.fileuploads.domain.Item;
import hello.fileuploads.domain.ItemRepository;
import hello.fileuploads.domain.UploadFile;
import hello.fileuploads.file.FileStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ItemController {

    private final ItemRepository itemRepository;
    private final FileStore fileStore;


    @GetMapping("/items/new")
    public String newItem(@ModelAttribute ItemForm form) {
        return "item-form";
    }

    @PostMapping("/items/new")
    public String saveItem(@ModelAttribute ItemForm form, RedirectAttributes redirectAttributes) throws IOException {

        MultipartFile attachFile = form.getAttachFile();
        UploadFile uploadAttachFile = fileStore.storeFile(attachFile);

        List<MultipartFile> imageFiles = form.getImageFiles();
        List<UploadFile> uploadImageFiles = fileStore.storeFiles(imageFiles);

        //데이터베이스에 저장
        Item item = new Item();
        item.setItemName(form.getItemName());
        item.setAttachFile(uploadAttachFile);
        item.setImageFiles(uploadImageFiles);
        itemRepository.save(item);

        redirectAttributes.addAttribute("itemId", item.getId());

        return "redirect:/items/{itemId}";
    }

    @GetMapping("/items/{itemId}")
    public String items(@PathVariable("itemId") Long id, Model model) {
        Item findItem = itemRepository.findById(id);
        model.addAttribute("item",findItem);
        return "item-view";
    }
    /**
     * 첨부 파일 다운로드 컨트롤러
     */
    @GetMapping("/attach/{itemId}")
    public ResponseEntity<Resource> downloadAttach(@PathVariable Long itemId) throws MalformedURLException {

        Item item = itemRepository.findById(itemId);
        String uploadFileName = item.getAttachFile().getUploadFileName();
        String storeFileName = item.getAttachFile().getStoreFileName();

        UrlResource urlResource = new UrlResource("file:" + fileStore.getFullPath(storeFileName));

        log.info("uploadFilename={}",uploadFileName);

        // contentDispositon을 헤더에 넣어 주기 않으면 item-view에서 첨부파일 클릭 시 다운로드가 안된다.
        // -> 반드시 "attachment..."를 헤더에 넣어 줘야지 웹 브라우저가 클릭 시 다운로드라는 걸 안다.
        // 만약 contentDisposition이 없으면 클릭 시 첨부파일의 내용이 웹 브라우저가 보여지기만 한다.
        // 사실 헤더 파일 설정을 하고 싶어서 @ResponseBody를 사용하지 않고, ResponseEntitty<>를 사용함
        String contentDisposition = "attachment; filename=\"" + uploadFileName + "\"";

        return   ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,contentDisposition) // 헤더 설정
                .body(urlResource);
    }

    /**
     * 이미지 파일 컨트롤러(첨부파일 처럼 이미지 클릭 시 다운로드를 위한 것이 아닌, 웹 브라우저에 보여주기만 하면 된다)
     * item-view.html중 th:src="|/images/${imageFile.getStoreFileName()}를 위한 컨트롤러
     * -> 웹 브라우저는 html파일을 렌더링 시 th:src = /images/${imageFile.getStoreFileName() 부분을 보고 서버 아래 컨트롤러에 이미지를 위한 재호출을 한다.
     */
    @ResponseBody
    @GetMapping("/images/{filename}")
    public Resource downloadImage(@PathVariable String filename) throws MalformedURLException {
        return new UrlResource("file:" + fileStore.getFullPath(filename));
    }

}
