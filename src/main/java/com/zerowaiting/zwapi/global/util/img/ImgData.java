package com.zerowaiting.zwapi.global.util.img;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImgData {
    private String imgName;
    private String imgPath;
}
