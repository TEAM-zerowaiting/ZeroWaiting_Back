package com.zerowaiting.zwapi.member.user.shared;

import java.util.Random;

public class PlausibleNameGenerator {
    // 1. 된소리(ㄲ,ㄸ)를 제외한 부드러운 초성 (ㄱ, ㄴ, ㄷ, ㄹ, ㅁ, ㅂ, ㅅ, ㅇ, ㅈ, ㅊ, ㅋ, ㅌ, ㅍ, ㅎ)
    private static final int[] CHO = {0, 2, 3, 5, 6, 7, 9, 11, 12, 14, 15, 16, 17, 18};

    // 2. 복잡한 이중모음 제외하고 깔끔한 중성 (ㅏ, ㅐ, ㅓ, ㅔ, ㅗ, ㅜ, ㅡ, ㅣ)
    private static final int[] JUNG = {0, 1, 4, 5, 8, 13, 18, 20};

    // 3. 받침(종성)은 아예 없거나, 부드러운 소리(ㄴ, ㄹ, ㅁ, ㅇ)만 사용
    // 0을 여러 개 넣어서 '받침 없는 글자'가 나올 확률을 높임 (소리가 더 예뻐짐)
    private static final int[] JONG = {0, 0, 0, 0, 4, 8, 16, 21};

    public static final int GENERATE_LENGTH = 8;

    public static String generate(int length) {
        Random random = new Random();
        StringBuilder nickname = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int choIdx = CHO[random.nextInt(CHO.length)];
            int jungIdx = JUNG[random.nextInt(JUNG.length)];
            int jongIdx = JONG[random.nextInt(JONG.length)];

            // 유니코드 한글 조합 공식
            char syllable = (char) (0xAC00 + (choIdx * 21 * 28) + (jungIdx * 28) + jongIdx);
            nickname.append(syllable);
        }

        return nickname.toString();
    }
}
