package com.hanbugra.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class AuthEntryPointJwt implements AuthenticationEntryPoint {

    /**
     * Kimlik dogrulama hatasi (401) yasandigi anda otomatik tetiklenen metot
     *
     * @param request Kullanicinin yaptigi hatali/yetkisiz istek
     * @param response Kullaniciya gonderecegimiz cevap paketi
     * @param authException Firlatilan guvenlik hatasinin detayi
     * @throws IOException
     * @throws ServletException
     */

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {

        //--1. Hatayi sunucu konsoluna (log) yazdiriyoruz ki arka planda ne oldugunu bilelim
        log.error("Unauthorized access attempt: {}", authException.getMessage());

        //--2.Istemciye gonderecegimi cevabin formatini belirleyelim
        //Sana HTLM degil JSON gonderiyorum
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        //--3. Htttp Status kodunu ayarlayalim
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); //--401

        //--4. Gonderecegimiz JSON paketinin icini doldurmak icin Map olusturalim
        final Map<String, Object> body = new HashMap<>();
        body.put("status", HttpServletResponse.SC_UNAUTHORIZED); //401
        body.put("error", "Unauthorized"); //Hata basligi
        body.put("message", "Authentication failed"); //Hataya dair mesaj
        body.put("path", request.getServletPath()); //Kullanicinin girmeye calistigi yasakli adres (Orn: meet/save)

        //--Jackson Kutuphanesi
        final ObjectMapper objectMapper = new ObjectMapper();

        //--5.Olusturdugumuz Map'i JSON'a cevirip gonderelim
        objectMapper.writeValue(response.getOutputStream(), body);

    }
}
