package com.example.yaho.configuration.util;

import com.example.yaho.configuration.constants.ConstFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ImgUploadManager {
    private final ConstFile constFile;
    private final MyFileUtils myFileUtils;


    // Store 진입 메서드
    public String saveStorePic(long storeId, MultipartFile pic) {
        return savePic(constFile.getStorePic(), storeId, pic);
    }

    public void removeStoreDirectory(long storeId) {
        removeDirectory(constFile.getStorePic(), storeId);
    }

    // Menu 진입 메서드
    public String saveMenuPic(long menuId, MultipartFile pic) {
        return savePic(constFile.getMenuPic(), menuId, pic);
    }

    public void removeMenuDirectory(long menuId) {
        removeDirectory(constFile.getMenuPic(), menuId);
    }


    // 리뷰 이미지 복수 저장
    public List<String> saveReviewPics(long reviewId, List<MultipartFile> pics) {
        List<String> fileNames = new ArrayList<>(pics.size());

        for (MultipartFile pic : pics) {
            fileNames.add(savePic(constFile.getReviewPic(), reviewId, pic));
        }

        return fileNames;
    }

    // 리뷰 폴더 삭제
    public void removeReviewPics(long reviewId) {
        removeDirectory(constFile.getReviewPic(), reviewId);
    }


    // 이미지 저장
    private String savePic(String folder, long id, MultipartFile pic) {
        String directory = makeDirectoryPath(folder, id);
        myFileUtils.makeFolders(directory);

        String randomFileName = myFileUtils.makeRandomFileName(pic);
        String savePath = directory + "/" + randomFileName;

        try {
            myFileUtils.transferTo(pic, savePath);
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "이미지 저장에 실패하였습니다."
            );
        }

        return randomFileName;
    }

    // 폴더 삭제
    private void removeDirectory(String folder, long id) {
        String directory = makeDirectoryPath(folder, id);
        myFileUtils.deleteFolder(directory, true);
    }

    // 디렉터리 경로 생성
    private String makeDirectoryPath(String folder, long id) {
        return String.format("%s/%s/%d",
                constFile.getUploadDirectory(), folder, id);
    }
}