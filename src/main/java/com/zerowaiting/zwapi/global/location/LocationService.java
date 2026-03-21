package com.zerowaiting.zwapi.global.location;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LocationService {
    private final ObjectMapper objectMapper;

    @Value("${vworld.api-key}")
    private String V_WORLD_API_KEY;

    public GeoJsonPoint getPoint(String address) {
        try {
            String normalizedAddress = normalizeAddress(address);
            String url = getString(normalizedAddress);

            // url = "https://api.vworld.kr/req/address?service=address&request=getcoord&version=2.0&crs=epsg:4326&address=서울특별시+강남구+테헤란로+152&refine=true&simple=false&format=json&type=road&key=1A8C490D-A403-3D81-A721-C949D5FE4A03";

            System.out.println("요청 URL: " + url); // ← 찍어보기

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode point = root.path("response").path("result").path("point");

            // point가 비어있으면 API 호출 자체가 실패한 것
            if (point.isMissingNode() || point.isNull()) {
                throw new RuntimeException("주소를 찾을 수 없습니다: " + normalizedAddress);
            }

            double lng = point.path("x").asDouble(); // 127.036... 깔끔하게 반환
            double lat = point.path("y").asDouble();

            return new GeoJsonPoint(lng, lat);

        } catch (Exception e) {
            throw new RuntimeException("좌표 변환 중 오류 발생", e);
        }
    }

    private @NonNull String getString(String normalizedAddress) {
        String addr = normalizedAddress.replace(" ", "+");

        return "https://api.vworld.kr/req/address"
                + "?service=address"
                + "&request=getcoord"
                + "&version=2.0"
                + "&crs=epsg:4326"
                + "&address=" + addr
                + "&refine=true"
                + "&simple=false"
                + "&format=json"
                + "&type=road"
                + "&key=" + V_WORLD_API_KEY;
    }

    private String normalizeAddress(String address) {
        return address
                .replaceAll("^서울 ", "서울특별시 ")
                .replaceAll("^부산 ", "부산광역시 ")
                .replaceAll("^대구 ", "대구광역시 ")
                .replaceAll("^인천 ", "인천광역시 ")
                .replaceAll("^광주 ", "광주광역시 ")
                .replaceAll("^대전 ", "대전광역시 ")
                .replaceAll("^울산 ", "울산광역시 ")
                .replaceAll("^세종 ", "세종특별자치시 ")
                .replaceAll("^경기 ", "경기도 ")
                .replaceAll("^강원 ", "강원도 ")
                .replaceAll("^충북 ", "충청북도 ")
                .replaceAll("^충남 ", "충청남도 ")
                .replaceAll("^전북 ", "전라북도 ")
                .replaceAll("^전남 ", "전라남도 ")
                .replaceAll("^경북 ", "경상북도 ")
                .replaceAll("^경남 ", "경상남도 ")
                .replaceAll("^제주 ", "제주특별자치도 ");
    }
}
