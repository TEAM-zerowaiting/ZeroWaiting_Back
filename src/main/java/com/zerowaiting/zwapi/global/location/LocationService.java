package com.zerowaiting.zwapi.global.location;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class LocationService {
    @Value("${kakao.rest.api.key}")
    private String KAKAO_API_KEY;

    public GeoJsonPoint getPoint(String address) {
        String addr = URLEncoder.encode(address, StandardCharsets.UTF_8);
        String api = "https://dapi.kakao.com/v2/local/search/address.json?query=" + addr;

        try {
            URL url = URI.create(api).toURL();
            HttpsURLConnection http = (HttpsURLConnection) url.openConnection();
            System.out.println("KAKAO_API_KEY " + KAKAO_API_KEY);
            http.setRequestProperty("Authorization", "KakaoAK " + KAKAO_API_KEY);
            http.setRequestMethod("GET");

            try (InputStreamReader in = new InputStreamReader(http.getInputStream(), StandardCharsets.UTF_8);
                 BufferedReader br = new BufferedReader(in)) {

                ObjectMapper mapper = new ObjectMapper();
                JsonNode rootNode = mapper.readTree(br);

                JsonNode documentsNode = rootNode.path("documents");

                if (documentsNode.isArray() && !documentsNode.isEmpty()) {
                    JsonNode firstResult = documentsNode.get(0);

                    // 3. 좌표 값 추출 (카카오는 바로 x, y 필드를 제공)
                    double x = firstResult.path("x").asDouble(); // 경도 (Longitude)
                    double y = firstResult.path("y").asDouble(); // 위도 (Latitude)

                    // MongoDB GeoJSON 순서 준수 [경도, 위도]
                    return new GeoJsonPoint(x, y);
                } else {
                    throw new RuntimeException("해당 주소에 대한 검색 결과가 없습니다: " + address);
                }
            } finally {
                http.disconnect();
            }

        } catch (Exception e) {
            throw new RuntimeException("카카오 API 좌표 변환 중 오류 발생: " + e.getMessage(), e);
        }
    }
}
