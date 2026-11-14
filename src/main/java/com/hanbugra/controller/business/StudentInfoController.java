package com.hanbugra.controller.business;

import com.hanbugra.payload.request.business.StudentInfoRequest;
import com.hanbugra.payload.request.business.UpdateStudentInfoRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.StudentInfoResponse;
import com.hanbugra.service.business.StudentInfoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/studentInfo") // @RequestMapping("/student-info")
@RequiredArgsConstructor
public class StudentInfoController {

    private final StudentInfoService studentInfoService;

    /**
     * 1. Ogrenci not girisi (CREATE)
     */

    @PostMapping("/save")
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<ResponseMessage<StudentInfoResponse>> saveStudentInfo(
            HttpServletRequest httpServletRequest,
            @RequestBody @Valid StudentInfoRequest studentInfoRequest) {
        return ResponseEntity.ok(studentInfoService.saveStudentInfo(httpServletRequest, studentInfoRequest));
    }

    /**
     * 2. Not bilgisi silme (DELETE)
     */

    @DeleteMapping("/delete/{studentInfoId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public ResponseEntity<ResponseMessage<?>> deleteById(@PathVariable Long studentInfoId) {
        return ResponseEntity.ok(studentInfoService.deleteById(studentInfoId));
    }

    /**
     * 3. Not guncelleme (UPDATE)
     */

    @PutMapping("/update/{studentInfoId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public ResponseEntity<ResponseMessage<StudentInfoResponse>> update(
            @RequestBody @Valid UpdateStudentInfoRequest studentInfoRequest,
            @PathVariable Long studentInfoId) {
        return ResponseEntity.ok(studentInfoService.update(studentInfoRequest, studentInfoId));
    }

    /**
     * 4. Ogretmenin kendi girdigi notlari listelemesi (READ)
     */

    @GetMapping("/getAllForTeacher") // get-all-for-teacher, /search/..
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<Page<StudentInfoResponse>> getAllForTeacher(
            HttpServletRequest httpServletRequest,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(studentInfoService.getAllForTeacher(httpServletRequest, page, size));
    }

    /**
     * 5. Ogrencinin kendi notlarini listelemesi (READ)
     */

    @GetMapping("/getAllForStudent") // get-all-for-student, /search/..
    @PreAuthorize("hasAnyAuthority('STUDENT')")
    public ResponseEntity<Page<StudentInfoResponse>> getAllForStudent(
            HttpServletRequest httpServletRequest,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(studentInfoService.getAllForStudent(httpServletRequest, page, size));
    }

    /**
     * 6. Tum not kayitlarini sayfali getirme (Yoneticiler icin)
     */

    @GetMapping("/getAllStudentInfoByPage")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<Page<StudentInfoResponse>> getAllStudentInfoByPage(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort", defaultValue = "id") String sort,
            @RequestParam(value = "type", defaultValue = "desc") String type
    ) {
        return ResponseEntity.ok(studentInfoService.getAllStudentInfoByPage(page, size, sort, type));
    }

    /*
    🔍 ODEV: Diğer "Görüntüleme" Seçenekleri
    Kodunda sadece öğrenci için değil, hoca ve admin için de karne görme yolları var:
    1- Ahmet Hoca Kendi Girdiği Notları Görmek İsterse:
    URL: GET http://localhost:8080/studentInfo/getAllForTeacher
    Yetki: Ahmet Hoca'nın Token'ı.
    Sonuç: Hoca, Ayşe'ye ve diğer tüm öğrencilerine verdiği notların listesini topluca görür.
    2- Sen (Admin) Tüm Okulun Notlarını Görmek İstersen:
    URL: GET http://localhost:8080/studentInfo/getAllStudentInfoByPage
    Yetki: Admin Token'ı.
    Sonuç: Sistemdeki tüm öğrencilerin, tüm derslerden aldığı notlar dökülür.
     */
}
