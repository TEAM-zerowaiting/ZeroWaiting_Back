package com.zerowaiting.zwapi.global.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StoreSubCategory {
    // 한식
    KOREAN_BEEF_GRILL("KOREAN_BEEF_GRILL", "소고기 구이"),
    KOREAN_PORK_GRILL("KOREAN_PORK_GRILL", "돼지구이"),
    KOREAN_BBQ("KOREAN_BBQ", "일반 고기 구이"),
    KOREAN_STEW("KOREAN_STEW", "찌개"),
    KOREAN_HOTPOT("KOREAN_HOTPOT", "전골"),
    GUKBAP("GUKBAP", "국밥"),
    KOREAN_SOUP("KOREAN_SOUP", "탕"),
    KOREAN_NOODLES("KOREAN_NOODLES", "면"),
    KOREAN_PORRIDGE("KOREAN_PORRIDGE", "죽"),
    SNACK_BAR("SNACK_BAR", "분식"),
    KOREAN_CHICKEN("KOREAN_CHICKEN", "치킨/닭"),
    JOKBAL_BOSSAM("JOKBAL_BOSSAM", "족발/보쌈"),
    KOREAN_SET_MENU("KOREAN_SET_MENU", "한정식"),
    KOREAN_RESTAURANT("KOREAN_RESTAURANT", "한식 레스토랑"),
    SSAMBAP_SPECIALTY("SSAMBAP_SPECIALTY", "쌈밥 전문점"),
    TRIPE_GOPCHANG("TRIPE_GOPCHANG", "창 요리"),
    KOREAN_PANCAKE("KOREAN_PANCAKE", "전 요리"),

    // 일식
    SASHIMI("SASHIMI", "회"),
    SUSHI("SUSHI", "스시"),
    DONKATSU("DONKATSU", "돈카츠"),
    RAMEN("RAMEN", "라멘"),
    UDON("UDON", "우동"),
    SOBA("SOBA", "소바"),
    JAPANESE_CURRY("JAPANESE_CURRY", "카레"),
    IZAKAYA("IZAKAYA", "이자카야"),
    DONBURI("DONBURI", "덮밥"),
    TEMPURA("TEMPURA", "튀김"),

    // 중식
    CHINESE_GENERAL("CHINESE_GENERAL", "일반 중식"),
    MARA_TANG("MARA_TANG", "마라탕"),
    HOT_POT("HOT_POT", "훠궈"),
    LAMB_SKEWERS("LAMB_SKEWERS", "양꼬치"),
    DIM_SUM_DUMPLING("DIM_SUM_DUMPLING", "딤섬/만두"),
    MAPO_TOFU("MAPO_TOFU", "마파두부"),
    CHINESE_RESTAURANT("CHINESE_RESTAURANT", "레스토랑"),
    CHINESE_DINING("CHINESE_DINING", "다이닝"),
    TAIWANESE_FOOD("TAIWANESE_FOOD", "대만 요리"),

    // 양식
    PASTA("PASTA", "파스타"),
    PIZZA("PIZZA", "피자"),
    STEAK("STEAK", "스테이크"),
    BURGER("BURGER", "버거"),
    SANDWICH("SANDWICH", "샌드위치"),
    SALAD("SALAD", "샐러드"),
    TACO("TACO", "타코"),
    BURRITO("BURRITO", "브리또"),
    MEDITERRANEAN_FOOD("MEDITERRANEAN_FOOD", "지중해 요리"),
    SPANISH_FOOD("SPANISH_FOOD", "스페인 요리"),
    FRENCH_FOOD("FRENCH_FOOD", "프랑스 요리"),
    FAMILY_RESTAURANT("FAMILY_RESTAURANT", "패밀리 레스토랑"),
    BRUNCH_WESTERN("BRUNCH_WESTERN", "브런치"),

    // 아시안 푸드
    VIETNAMESE_FOOD("VIETNAMESE_FOOD", "베트남 음식"),
    THAI_FOOD("THAI_FOOD", "태국 음식"),
    INDIAN_FOOD("INDIAN_FOOD", "인도 음식"),
    ASIAN_FUSION("ASIAN_FUSION", "아시안 퓨전"),
    INDONESIAN_FOOD("INDONESIAN_FOOD", "인도네시아 음식"),
    SINGAPOREAN_FOOD("SINGAPOREAN_FOOD", "싱가포르 음식"),
    MALAYSIAN_FOOD("MALAYSIAN_FOOD", "말레이시아 음식"),
    MIDDLE_EASTERN_FOOD("MIDDLE_EASTERN_FOOD", "중동 음식"),
    TURKISH_FOOD("TURKISH_FOOD", "터키 음식"),
    HONG_KONG_FOOD("HONG_KONG_FOOD", "홍콩 음식"),

    // 카페
    CAFE_GENERAL("CAFE_GENERAL", "카페"),
    DESSERT("DESSERT", "디저트"),
    BRUNCH_CAFE("BRUNCH_CAFE", "브런치"),
    ROASTERY_CAFE("ROASTERY_CAFE", "로스터리 카페"),
    ESPRESSO_BAR("ESPRESSO_BAR", "에스프레소 바"),
    HAND_DRIP_SPECIALTY("HAND_DRIP_SPECIALTY", "핸드드립 전문점"),
    TEA_SPECIALTY("TEA_SPECIALTY", "차 전문점"),
    ICE_CREAM_GELATO("ICE_CREAM_GELATO", "아이스크림 전문"),
    BOOK_CAFE("BOOK_CAFE", "북카페"),

    // 주점
    WINE_BAR("WINE_BAR", "와인바"),
    CRAFT_BEER_PUB("CRAFT_BEER_PUB", "수제 맥주 전문점"),
    IMPORTED_BEER_BAR("IMPORTED_BEER_BAR", "수입 맥주"),
    GENERAL_HOF("GENERAL_HOF", "일반 호프"),
    APPETIZER_DINING_PUB("APPETIZER_DINING_PUB", "안주 요리 주점"),
    MAKGEOLI_BAR("MAKGEOLI_BAR", "막걸리"),
    POCHA("POCHA", "포장마차"),
    DINING_PUB("DINING_PUB", "다이닝 펍"),
    WHISKY_BAR("WHISKY_BAR", "양주 바"),
    COCKTAIL_BAR("COCKTAIL_BAR", "칵테일 바"),
    HIGHBALL_BAR("HIGHBALL_BAR", "하이볼 바"),
    MUSIC_BAR("MUSIC_BAR", "뮤직 바"),
    IZAKAYA_PUB("IZAKAYA_PUB", "이자카야"),
    ODEN_BAR("ODEN_BAR", "오뎅 바"),
    ROBATA_YAKI("ROBATA_YAKI", "화로구이 주점");

    private final String code;
    private final String displayName;

    @JsonValue
    public String getCode() {
        return this.code;
    }
}
