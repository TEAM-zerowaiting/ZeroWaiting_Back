package com.zerowaiting.zwapi.global.location;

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
    // 주소를 통해 위경도 값 추출 함수

    public GeoJsonPoint getPoint(String address) {
        // 한글 주소를 인터넷(URL) 환경에 안전하게 전송하기 위해 인코딩
        String addr = URLEncoder.encode(address, StandardCharsets.UTF_8);
        String api = "https://naveropenapi.apigw.ntruss.com/map-geocode/v2/geocode?query=" + addr;

        try {
            // 문법적으로 훨씬 더 안전한 URI를 거쳐 URL 객체를 만듦
            URL url = URI.create(api).toURL();
            HttpsURLConnection http = (HttpsURLConnection) url.openConnection(); // https로 변경
            http.setRequestProperty("Content-Type", "application/json");
            http.setRequestProperty("X-NCP-APIGW-API-KEY-ID", "여기에_아이디_입력");
            http.setRequestProperty("X-NCP-APIGW-API-KEY", "여기에_시크릿키_입력");
            http.setRequestMethod("GET");

            // try-with-resources(괄호 안에 Reader 정의를 함으로써 try 구문 종료되면 자동으로 닫히도록) 구문을 사용하여 메모리 누수를 방지
            try (InputStreamReader in = new InputStreamReader(http.getInputStream(), StandardCharsets.UTF_8);
                 BufferedReader br = new BufferedReader(in)) {

                // 3. 복잡한 파싱 없이 Jackson의 ObjectMapper로 한 번에 처리합니다.
                ObjectMapper mapper = new ObjectMapper();
                JsonNode rootNode = mapper.readTree(br);

                // "addresses" 배열 노드를 가져옵니다.
                JsonNode addressesNode = rootNode.path("addresses");

                // 배열에 결과가 하나라도 있는지 확인합니다.
                if (addressesNode.isArray() && !addressesNode.isEmpty()) {
                    JsonNode firstAddress = addressesNode.get(0); // 첫 번째 검색 결과

                    double x = firstAddress.path("x").asDouble(); // 경도
                    double y = firstAddress.path("y").asDouble(); // 위도

                    // 4. 완성된 GeoJsonPoint 반환 (주의: MongoDB는 [경도, 위도] 순서입니다)
                    return new GeoJsonPoint(x, y);
                } else {
                    throw new RuntimeException("해당 주소에 대한 좌표 검색 결과가 없습니다: " + address);
                }
            } finally {
                http.disconnect();
            }

        } catch (Exception e) {
            throw new RuntimeException("네이버 API 위경도 변환 중 오류 발생", e);
        }
    }
}
