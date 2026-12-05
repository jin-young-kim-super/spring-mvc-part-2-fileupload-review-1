package hello.fileuploads.controller;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


/**
 * 상품 등록 DTO
 */
@Data
public class ItemForm {

    private Long itemId;
    private String itemName;
    private MultipartFile attachFile;
    private List<MultipartFile> imageFiles;

}
