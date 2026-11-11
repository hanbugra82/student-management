package com.hanbugra.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthTokenFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        try {

            //--Request icinden JWT token'i ayikliyoruz
            String jwt = parseJwt(request);

            //--Eger token null degilse ve gecerliyse
            //kullaniciyi authenticate etmeye devam ederiz
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {

                //--Token icinden username bilgisini aliyoruz
                String username = jwtUtils.getUsernameFromJwtToken(jwt);

                //--username'e gore db'den kullaniciyi yukluyoruz
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                //--request.getAttribute("username"); service
                request.setAttribute("username", username);

                /*
                Ödev:
                AuthTokenFilter içinde request attribute ile taşınan username bilgisini,
                SecurityContext üzerinden erişilecek şekilde refactor edin.

                Öğrenciden beklenenler
                1- request.getAttribute("username") kullanılan yerleri bulmak
                2- bunları Authentication, @AuthenticationPrincipal veya SecurityContextHolder ile değiştirmek
                3- hangi katmanların etkilendiğini açıklamak
                4- neden SecurityContext yaklaşımının daha iyi olduğunu yazmak
                 */

                //--Spring Security'nin kullandigi Authentication objesini olusturuyoruz
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                //--Request ile ilgili detaylari Authentication nesnesine ekliyoruz
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                //--Kullaniciyi SecurityContext icine yerlestiriyoruz
                SecurityContextHolder.getContext().setAuthentication(authentication);

            }

        } catch (Exception e) {
            log.error("User authentication failed in AuthTokenFilter: {}", e.getMessage());
        }
        filterChain.doFilter(request, response); //ONEMLI
    }

    private String parseJwt(HttpServletRequest request) {

        //--Authorization header icerigini aliyoruz
        String headerAuth = request.getHeader("Authorization");

        //--Header kismi bos degilse ve "Bearer" ile basliyorsa
        //--token kismini ayikliyoruz
        //--Authorization: Bearer eyeybsjHddfg1223...

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }

        //--Gecerli formatta token yoksa null doneriz
        return null;

    }
}
