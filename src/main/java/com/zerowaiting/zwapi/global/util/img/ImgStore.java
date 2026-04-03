package com.zerowaiting.zwapi.global.util.img;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.zerowaiting.zwapi.global.exception.IOException;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;

@Slf4j
@Getter
@Setter
@Component
@ConfigurationProperties("file")
@RequiredArgsConstructor
public class ImgStore {
    @Value("${file.business-declaration-img}")
    private String businessDeclarationImg;
    @Value("${file.thumbnail-img}")
    private String thumbnailImg;
    @Value("${file.menu-img}")
    private String menuImg;
    @Value("${file.personal-inquiry-img}")
    private String personalInquiryImg;
    @Value("${file.improvement-inquiry-img}")
    private String improvementInquiryImg;

    public final static String MENU = "menu";
    public final static String DECLARATION = "declaration";
    public final static String THUMBNAILS = "thumbnails";
    public final static String PERSONAL = "personal";
    public final static String IMPROVEMENT = "improvement";


    private final LocalDate now = LocalDate.now();
    private final static String DEFAULT_NAME = "default.png";
    private final static String DEFAULT_PATH = System.getProperty("user.dir") + "userImages/";

    public ImgData getStorageImgName(MultipartFile imgFile, String type)  {
        if (imgFile == null || imgFile.isEmpty()) {
            return new ImgData(DEFAULT_NAME, DEFAULT_PATH);
        }

        String storeFilename = createStoreFileName(imgFile.getOriginalFilename());
        String fullPath = "";

        switch (type) {
            case MENU -> {
                fullPath = getNewFullPath(menuImg, storeFilename);
            }
            case DECLARATION -> {
                fullPath = getNewFullPath(businessDeclarationImg, storeFilename);
            }
        }

        makeFileDir(fullPath);
        makeFile(fullPath);

        try {
            imgFile.transferTo(new File(fullPath));
        } catch (Exception e) {
            throw new IOException("쓰기 실패");
        }

        return new ImgData(imgFile.getOriginalFilename(), getRelativePath(fullPath));
    }

    public List<ImgData> getStorageSubFileName(List<MultipartFile> subFiles, String imgType) {
        if (subFiles.stream().allMatch(MultipartFile::isEmpty))
            return subFiles.stream()
                    .map(file -> new ImgData("default.png", DEFAULT_PATH))
                    .toList();

        List<ImgData> imgDataList = new ArrayList<>();

        for (MultipartFile subFile : subFiles) {
            String storeFilename = createStoreFileName(subFile.getOriginalFilename());
            switch (imgType) {
                case THUMBNAILS: imgType = thumbnailImg; break;
                case MENU: imgType = menuImg; break;
                case PERSONAL: imgType = personalInquiryImg; break;
                case IMPROVEMENT: imgType = improvementInquiryImg; break;
            }
            String fullSubPath = getNewFullPath(imgType, storeFilename);
            makeFileDir(fullSubPath);

            try {
                subFile.transferTo(new File(fullSubPath));
            } catch (IOException | java.io.IOException e) {
                throw new IOException("사진 등록에 실패하였습니다.");
            }

            imgDataList.add(new ImgData(subFile.getOriginalFilename(), getRelativePath(fullSubPath)));
        }

        return imgDataList;
    }

    public ImgData updateImgName(Imageable entity, MultipartFile updateImg, String type) {
        if (updateImg.isEmpty())
            return new ImgData(entity.getImgName(), entity.getImgPath());

        String updateImgName = createStoreFileName(updateImg.getOriginalFilename());
        String updateImgFullPath = "";

        switch (type) {
            case MENU -> {
                updateImgFullPath = getNewFullPath(menuImg, updateImgName);
            }
            case DECLARATION -> {
                updateImgFullPath = getNewFullPath(businessDeclarationImg, updateImgName);
            }
        }
        updateImg(updateImg, updateImgFullPath);
        deleteImg(entity.getImgPath());

        return new ImgData(updateImgName, getRelativePath(updateImgFullPath));
    }

    public List<ImgData> updateSubFileName(
            List<ImgData> deleteList,
            List<ImgData> keepList,
            List<MultipartFile> inputFiles
    ) {
        if (inputFiles.stream().allMatch(MultipartFile::isEmpty))
            return new ArrayList<>();

        if (!deleteList.isEmpty()) {
            // 기존 이미지 삭제
            for (ImgData delete : deleteList) {
                deleteImg(getOldFullPath(deleteList.getFirst().getImgPath()));
            }
        }

        String updatedSubImgPath = "";
        if (!keepList.isEmpty())
            updatedSubImgPath = getOldFullPath(keepList.getFirst().getImgPath());

        // keepList에 들어가있는거면 여기 들어온거라도 업데이트에서 빼줘야 한다.

        List<MultipartFile> updateFiles = inputFiles.stream()
                .filter(f -> keepList.stream()
                        .noneMatch(keepObj -> keepObj.getImgName().equals(f.getOriginalFilename())))
                .toList();

        // 이미지 업데이트
        List<ImgData> imgDataList = new ArrayList<>();
        for (MultipartFile updateFile : updateFiles) {
            String updatedSubImgName = createStoreFileName(updateFile.getOriginalFilename());
            updateImg(updateFile, updatedSubImgPath);
            imgDataList.add(new ImgData(updatedSubImgName, getRelativePath(updatedSubImgPath)));
        }

        return imgDataList;
    }

    public <E, I> void updateSubFilesDB(
            List<E> updateTargetList,              // 기존 엔티티 목록
            List<E> deleteList,
            List<I> imgDataList,
            BiFunction<E, I, E> entityUpdater,  // 기존 엔티티 + 새 값 -> 수정된 엔티티
            JpaRepository<E, Long> repository
    ) {
        List<E> updatedList = new ArrayList<>();

        for (int i = 0; i < updateTargetList.size(); i++) {
            E updated = entityUpdater.apply(updateTargetList.get(i), imgDataList.get(i));
            updatedList.add(updated);
        }
        repository.deleteAll(deleteList);
        repository.saveAll(updatedList);
    }

    private String createStoreFileName(String originalFilename) {
        String ext = extractExt(originalFilename);
        String uuid = UUID.randomUUID().toString();
        return uuid + "." + ext;
    }

    private String extractExt(String originalFilename) {
        int pos = originalFilename.lastIndexOf("."); // example.png에서 .을 선택하겠다는 의미
        return originalFilename.substring(pos + 1); // png
    }

    private void updateImg(MultipartFile updateImg, String updatedSubImgName) {
        Path updatedSubImgPath = Paths.get(updatedSubImgName);
        try {
            Files.write(updatedSubImgPath, updateImg.getBytes());
        } catch (Exception e) {
            throw new IOException("업데이트 실패");
        }
    }

    public void deleteImg(String pastImgName) {
        String oldFullPath = getOldFullPath(pastImgName);
        Path oldImgPath = Paths.get(oldFullPath);
        if (Files.exists(oldImgPath)) {
            try {
                Files.delete(oldImgPath);
            } catch (Exception e) {
                throw new IOException("삭제 실패");
            }
        }
    }

    private void makeFileDir(String fullPath) {
        Path path = Paths.get(fullPath);

        if (!Files.exists(path)) {
            try {
                Files.createDirectories(path);
            } catch (Exception e) {
                throw new IOException(e.getMessage());
            }
        }
    }

    private void makeFile(String fullPath) {
        Path path = Paths.get(fullPath);
        if (!Files.exists(path)) {
            try {
                Files.createFile(path);
            } catch (Exception e) {
                throw new IOException(e.getMessage());
            }
        }
    }

    private String getNewFullPath(String Img, String storeFilename) {
        return Paths.get(
                System.getProperty("user.dir"),
                "userImages",
                String.valueOf(now.getYear()),
                String.format("%02d", now.getMonthValue()),
                String.format("%02d", now.getDayOfMonth()),
                Img,
                storeFilename
        ).toString();
    }

    private String getOldFullPath(String oldPath) {
        return Paths.get(
                System.getProperty("user.dir"),
                oldPath
        ).toString();
    }

    private String getRelativePath(String fullPath) {
        return fullPath.replace(System.getProperty("user.dir"), "");
    }
}
