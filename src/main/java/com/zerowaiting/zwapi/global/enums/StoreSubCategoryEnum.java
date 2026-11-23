package com.zerowaiting.zwapi.global.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum StoreSubCategoryEnum {
    // 한식
    KOREAN_BEEF_GRILL(StoreCategoryEnum.KOREAN, "KOREAN_BEEF_GRILL", "소고기 구이"),
    KOREAN_PORK_GRILL(StoreCategoryEnum.KOREAN, "KOREAN_PORK_GRILL", "돼지구이"),
    KOREAN_BBQ(StoreCategoryEnum.KOREAN, "KOREAN_BBQ", "일반 고기 구이"),
    KOREAN_STEW(StoreCategoryEnum.KOREAN, "KOREAN_STEW", "찌개"),
    KOREAN_HOTPOT(StoreCategoryEnum.KOREAN, "KOREAN_HOTPOT", "전골"),
    GUKBAP(StoreCategoryEnum.KOREAN, "GUKBAP", "국밥"),
    KOREAN_SOUP(StoreCategoryEnum.KOREAN, "KOREAN_SOUP", "탕"),
    KOREAN_NOODLES(StoreCategoryEnum.KOREAN, "KOREAN_NOODLES", "면"),
    KOREAN_PORRIDGE(StoreCategoryEnum.KOREAN, "KOREAN_PORRIDGE", "죽"),
    SNACK_BAR(StoreCategoryEnum.KOREAN, "SNACK_BAR", "분식"),
    KOREAN_CHICKEN(StoreCategoryEnum.KOREAN, "KOREAN_CHICKEN", "치킨/닭"),
    JOKBAL_BOSSAM(StoreCategoryEnum.KOREAN, "JOKBAL_BOSSAM", "족발/보쌈"),
    KOREAN_SET_MENU(StoreCategoryEnum.KOREAN, "KOREAN_SET_MENU", "한정식"),
    KOREAN_RESTAURANT(StoreCategoryEnum.KOREAN, "KOREAN_RESTAURANT", "한식 레스토랑"),
    SSAMBAP_SPECIALTY(StoreCategoryEnum.KOREAN, "SSAMBAP_SPECIALTY", "쌈밥 전문점"),
    TRIPE_GOPCHANG(StoreCategoryEnum.KOREAN, "TRIPE_GOPCHANG", "창 요리"),
    KOREAN_PANCAKE(StoreCategoryEnum.KOREAN, "KOREAN_PANCAKE", "전 요리"),

    // 일식
    SASHIMI(StoreCategoryEnum.JAPANESE, "SASHIMI", "회"),
    SUSHI(StoreCategoryEnum.JAPANESE, "SUSHI", "스시"),
    DONKATSU(StoreCategoryEnum.JAPANESE, "DONKATSU", "돈카츠"),
    RAMEN(StoreCategoryEnum.JAPANESE, "RAMEN", "라멘"),
    UDON(StoreCategoryEnum.JAPANESE, "UDON", "우동"),
    SOBA(StoreCategoryEnum.JAPANESE, "SOBA", "소바"),
    JAPANESE_CURRY(StoreCategoryEnum.JAPANESE, "JAPANESE_CURRY", "카레"),
    IZAKAYA(StoreCategoryEnum.JAPANESE, "IZAKAYA", "이자카야"),
    DONBURI(StoreCategoryEnum.JAPANESE, "DONBURI", "덮밥"),
    TEMPURA(StoreCategoryEnum.JAPANESE, "TEMPURA", "튀김"),

    // 중식
    CHINESE_GENERAL(StoreCategoryEnum.CHINESE, "CHINESE_GENERAL", "일반 중식"),
    MARA_TANG(StoreCategoryEnum.CHINESE, "MARA_TANG", "마라탕"),
    HOT_POT(StoreCategoryEnum.CHINESE, "HOT_POT", "훠궈"),
    LAMB_SKEWERS(StoreCategoryEnum.CHINESE, "LAMB_SKEWERS", "양꼬치"),
    DIM_SUM_DUMPLING(StoreCategoryEnum.CHINESE, "DIM_SUM_DUMPLING", "딤섬/만두"),
    MAPO_TOFU(StoreCategoryEnum.CHINESE, "MAPO_TOFU", "마파두부"),
    CHINESE_RESTAURANT(StoreCategoryEnum.CHINESE, "CHINESE_RESTAURANT", "레스토랑"),
    CHINESE_DINING(StoreCategoryEnum.CHINESE, "CHINESE_DINING", "다이닝"),
    TAIWANESE_FOOD(StoreCategoryEnum.CHINESE, "TAIWANESE_FOOD", "대만 요리"),

    // 양식
    PASTA(StoreCategoryEnum.WESTERN, "PASTA", "파스타"),
    PIZZA(StoreCategoryEnum.WESTERN, "PIZZA", "피자"),
    STEAK(StoreCategoryEnum.WESTERN, "STEAK", "스테이크"),
    BURGER(StoreCategoryEnum.WESTERN, "BURGER", "버거"),
    SANDWICH(StoreCategoryEnum.WESTERN, "SANDWICH", "샌드위치"),
    SALAD(StoreCategoryEnum.WESTERN, "SALAD", "샐러드"),
    TACO(StoreCategoryEnum.WESTERN, "TACO", "타코"),
    BURRITO(StoreCategoryEnum.WESTERN, "BURRITO", "브리또"),
    MEDITERRANEAN_FOOD(StoreCategoryEnum.WESTERN, "MEDITERRANEAN_FOOD", "지중해 요리"),
    SPANISH_FOOD(StoreCategoryEnum.WESTERN, "SPANISH_FOOD", "스페인 요리"),
    FRENCH_FOOD(StoreCategoryEnum.WESTERN, "FRENCH_FOOD", "프랑스 요리"),
    FAMILY_RESTAURANT(StoreCategoryEnum.WESTERN, "FAMILY_RESTAURANT", "패밀리 레스토랑"),
    BRUNCH_WESTERN(StoreCategoryEnum.WESTERN, "BRUNCH_WESTERN", "브런치"),

    // 아시안 푸드
    VIETNAMESE_FOOD(StoreCategoryEnum.ASIAN, "VIETNAMESE_FOOD", "베트남 음식"),
    THAI_FOOD(StoreCategoryEnum.ASIAN, "THAI_FOOD", "태국 음식"),
    INDIAN_FOOD(StoreCategoryEnum.ASIAN, "INDIAN_FOOD", "인도 음식"),
    ASIAN_FUSION(StoreCategoryEnum.ASIAN, "ASIAN_FUSION", "아시안 퓨전"),
    INDONESIAN_FOOD(StoreCategoryEnum.ASIAN, "INDONESIAN_FOOD", "인도네시아 음식"),
    SINGAPOREAN_FOOD(StoreCategoryEnum.ASIAN, "SINGAPOREAN_FOOD", "싱가포르 음식"),
    MALAYSIAN_FOOD(StoreCategoryEnum.ASIAN, "MALAYSIAN_FOOD", "말레이시아 음식"),
    MIDDLE_EASTERN_FOOD(StoreCategoryEnum.ASIAN, "MIDDLE_EASTERN_FOOD", "중동 음식"),
    TURKISH_FOOD(StoreCategoryEnum.ASIAN, "TURKISH_FOOD", "터키 음식"),
    HONG_KONG_FOOD(StoreCategoryEnum.ASIAN, "HONG_KONG_FOOD", "홍콩 음식"),

    // 카페
    CAFE_GENERAL(StoreCategoryEnum.CAFE, "CAFE_GENERAL", "카페"),
    DESSERT(StoreCategoryEnum.CAFE, "DESSERT", "디저트"),
    BRUNCH_CAFE(StoreCategoryEnum.CAFE, "BRUNCH_CAFE", "브런치"),
    ROASTERY_CAFE(StoreCategoryEnum.CAFE, "ROASTERY_CAFE", "로스터리 카페"),
    ESPRESSO_BAR(StoreCategoryEnum.CAFE, "ESPRESSO_BAR", "에스프레소 바"),
    HAND_DRIP_SPECIALTY(StoreCategoryEnum.CAFE, "HAND_DRIP_SPECIALTY", "핸드드립 전문점"),
    TEA_SPECIALTY(StoreCategoryEnum.CAFE, "TEA_SPECIALTY", "차 전문점"),
    ICE_CREAM_GELATO(StoreCategoryEnum.CAFE, "ICE_CREAM_GELATO", "아이스크림 전문"),
    BOOK_CAFE(StoreCategoryEnum.CAFE, "BOOK_CAFE", "북카페"),

    // 주점
    WINE_BAR(StoreCategoryEnum.PUB_BAR, "WINE_BAR", "와인바"),
    CRAFT_BEER_PUB(StoreCategoryEnum.PUB_BAR, "CRAFT_BEER_PUB", "수제 맥주 전문점"),
    IMPORTED_BEER_BAR(StoreCategoryEnum.PUB_BAR, "IMPORTED_BEER_BAR", "수입 맥주"),
    GENERAL_HOF(StoreCategoryEnum.PUB_BAR, "GENERAL_HOF", "일반 호프"),
    APPETIZER_DINING_PUB(StoreCategoryEnum.PUB_BAR, "APPETIZER_DINING_PUB", "안주 요리 주점"),
    MAKGEOLI_BAR(StoreCategoryEnum.PUB_BAR, "MAKGEOLI_BAR", "막걸리"),
    POCHA(StoreCategoryEnum.PUB_BAR, "POCHA", "포장마차"),
    DINING_PUB(StoreCategoryEnum.PUB_BAR, "DINING_PUB", "다이닝 펍"),
    WHISKY_BAR(StoreCategoryEnum.PUB_BAR, "WHISKY_BAR", "양주 바"),
    COCKTAIL_BAR(StoreCategoryEnum.PUB_BAR, "COCKTAIL_BAR", "칵테일 바"),
    HIGHBALL_BAR(StoreCategoryEnum.PUB_BAR, "HIGHBALL_BAR", "하이볼 바"),
    MUSIC_BAR(StoreCategoryEnum.PUB_BAR, "MUSIC_BAR", "뮤직 바"),
    IZAKAYA_PUB(StoreCategoryEnum.PUB_BAR, "IZAKAYA_PUB", "이자카야"),
    ODEN_BAR(StoreCategoryEnum.PUB_BAR, "ODEN_BAR", "오뎅 바"),
    ROBATA_YAKI(StoreCategoryEnum.PUB_BAR, "ROBATA_YAKI", "화로구이 주점");

    private final StoreCategoryEnum mainCategory; // 메인 카테고리 참조
    private final String code;
    private final String displayName;

    @JsonValue
    public String getCode() {
        return this.code;
    }

    public static List<StoreSubCategoryEnum> getByMainCategory(StoreCategoryEnum main) {
        return Arrays.stream(values())
                .filter(sub -> sub.mainCategory == main)
                .collect(Collectors.toList());
    }
}
