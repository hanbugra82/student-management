package com.hanbugra.controller.business;

import com.hanbugra.payload.request.business.MeetRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.MeetResponse;
import com.hanbugra.service.business.MeetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/meets")
@RequiredArgsConstructor
public class MeetController {

    private final MeetService meetService;

    /**
     * 1. Toplanti Kaydetme (CREATE)
     */

    @PostMapping
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<ResponseMessage<MeetResponse>> saveMeet(
            HttpServletRequest httpServletRequest,
            @RequestBody @Valid MeetRequest meetRequest) {
        String username = (String) httpServletRequest.getAttribute("username");
        return ResponseEntity.ok(meetService.saveMeet(username, meetRequest));
    }

    /**
     * 2. ID ile toplanti getirme (READ)
     */

    @GetMapping("/{meetId}")
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public ResponseEntity<ResponseMessage<MeetResponse>> getMeetById(@PathVariable Long meetId) {
        return ResponseEntity.ok(meetService.getMeetById(meetId));
    }

    /**
     * 3. Tum toplantilari sayfali listeleme
     */

    @GetMapping("/page")
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public ResponseEntity<Page<MeetResponse>> getAllMeetByPage(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(meetService.getAllMeetByPage(page, size));
    }

    /**
     * 4. Ogretmenin kendi toplantilarini sayfali getirme (READ)
     */

    @GetMapping("/me/teacher/page")
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<Page<MeetResponse>> getAllMeetByTeacher(
            HttpServletRequest httpServletRequest,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        String username = (String) httpServletRequest.getAttribute("username");
        return ResponseEntity.ok(meetService.getAllMeetByTeacher(username, page, size));
    }

    /**
     * 5. Ogrencinin kendi toplantilarini getirme (READ)
     */

    @GetMapping("/me/student")
    @PreAuthorize("hasAnyAuthority('STUDENT')")
    public ResponseEntity<List<MeetResponse>> getAllMeetByStudent(HttpServletRequest httpServletRequest) {
        String username = (String) httpServletRequest.getAttribute("username");
        return ResponseEntity.ok(meetService.getAllMeetByStudent(username));
    }

    /**
     * 6. Toplanti guncelleme (UPDATE)
     */

    @PutMapping("/{meetId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public ResponseEntity<ResponseMessage<MeetResponse>> updateMeetById(
            @RequestBody @Valid MeetRequest meetRequest,
            @PathVariable Long meetId,
            HttpServletRequest httpServletRequest) {
        String username = (String) httpServletRequest.getAttribute("username");
        return ResponseEntity.ok(meetService.updateMeet(meetRequest, meetId, username));
    }

    /**
     * 7. Toplanti silme (DELETE)
     */

    @DeleteMapping("/{meetId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public ResponseEntity<ResponseMessage<?>> delete(
            @PathVariable Long meetId,
            HttpServletRequest httpServletRequest) {
        String username = (String) httpServletRequest.getAttribute("username");
        return ResponseEntity.ok(meetService.delete(meetId, username));
        //return ResponseEntity.<ResponseMessage<?>>ok(meetService.delete(meetId, username));
    }

    /*
    Ödev: Meet Endpoint Güvenlik İyileştirmesi
    Senaryo: Bir öğrenci sisteme giriş yapıp toplantılarını görüntülüyor.
    Ancak dönen response içinde toplantıya katılan diğer öğrencilerin kişisel bilgileri de görünmektedir.
    Bu durum veri gizliliği açısından bir güvenlik açığı olarak kabul edilir.
    Problem: Bir öğrenci yalnızca kendi görmesi gereken bilgileri görebilmelidir.
    Başka öğrencilere ait bilgiler response içinde yer almamalıdır.

    Görev: GET /meets/me/student endpointini güvenli hale getiriniz.
    Yapılması Gerekenler
    1- Yeni bir DTO oluşturun. Örnek: StudentMeetResponse
    Bu DTO sadece şu bilgileri içersin: id, description, date, startTime, stopTime, teacherName.
     students listesi response içinde bulunmamalıdır.
    2- Service katmanını düzenleyin: Meet verileri yeni DTO’ya map edilerek döndürülmelidir.
    3- Controller dönüş tipini güncelleyin: Örnek: ResponseEntity<List<StudentMeetResponse>>

    Beklenen Sonuç
    Öğrenci sadece kendi meetlerini ve gereken minimum bilgileri görebilmelidir.
     */

}
