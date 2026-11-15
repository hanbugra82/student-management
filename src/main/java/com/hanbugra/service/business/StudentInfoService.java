package com.hanbugra.service.business;

import com.hanbugra.entity.concretes.business.EducationTerm;
import com.hanbugra.entity.concretes.business.Lesson;
import com.hanbugra.entity.concretes.business.StudentInfo;
import com.hanbugra.entity.concretes.user.User;
import com.hanbugra.entity.enums.Note;
import com.hanbugra.entity.enums.RoleType;
import com.hanbugra.exception.ConflictException;
import com.hanbugra.exception.ResourceNotFoundException;
import com.hanbugra.messages.ErrorMessages;
import com.hanbugra.messages.SuccessMessages;
import com.hanbugra.payload.mappers.StudentInfoMapper;
import com.hanbugra.payload.request.business.StudentInfoRequest;
import com.hanbugra.payload.request.business.UpdateStudentInfoRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.StudentInfoResponse;
import com.hanbugra.repository.business.StudentInfoRepository;
import com.hanbugra.security.service.SecurityContextUtils;
import com.hanbugra.service.helper.MethodHelper;
import com.hanbugra.service.helper.PageableHelper;
import com.hanbugra.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentInfoService {

    private final StudentInfoRepository studentInfoRepository;
    private final MethodHelper methodHelper;
    private final UserService userService;
    private final LessonService lessonService;
    private final EducationTermService educationTermService;
    private final StudentInfoMapper studentInfoMapper;
    private final PageableHelper pageableHelper;

    @Value("${midterm.exam.impact.percentage}")
    private Double midtermExamPercentage;

    @Value("${final.exam.impact.percentage}")
    private Double finalExamPercentage;

    public ResponseMessage<StudentInfoResponse> saveStudentInfo(StudentInfoRequest studentInfoRequest) {

        String teacherUsername = SecurityContextUtils.getAuthenticatedUsername();

        User teacher = userService.getTeacherByUsername(teacherUsername);

        User student = methodHelper.getUserById(studentInfoRequest.getStudentId());

        methodHelper.checkRole(student, RoleType.STUDENT);

        Lesson lesson = lessonService.getLessonById(studentInfoRequest.getLessonId());

        EducationTerm educationTerm = educationTermService.getEducationTermById(studentInfoRequest.getEducationTermId());

        checkSameLesson(studentInfoRequest.getStudentId(), lesson.getLessonName());

        Double averageNote = calculateExamAverage(
                studentInfoRequest.getMidtermExam(),
                studentInfoRequest.getFinalExam()
        );

        Note letterNote = checkLetterGrade(averageNote);

        StudentInfo studentInfo = studentInfoMapper.mapStudentInfoRequestToStudentInfo(
                studentInfoRequest,
                letterNote,
                averageNote,
                lesson,
                educationTerm
        );

        studentInfo.setStudent(student);
        studentInfo.setTeacher(teacher);

        StudentInfo savedStudentInfo = studentInfoRepository.save(studentInfo);

        return ResponseMessage.<StudentInfoResponse>builder()
                .message(SuccessMessages.STUDENT_INFO_SAVED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.CREATED)
                .object(studentInfoMapper.mapStudentInfoToStudentInfoResponse(savedStudentInfo))
                .build();

    }

    private void checkSameLesson(Long studentId, String lessonName) {

        boolean isLessonDuplicateExist = studentInfoRepository.findByStudent_Id(studentId)
                .stream()
                .anyMatch(s -> s.getLesson().getLessonName().equalsIgnoreCase(lessonName));

        if (isLessonDuplicateExist) {
            throw new ConflictException(
                    String.format(ErrorMessages.LESSON_ALREADY_EXISTS_WITH_NAME_MESSAGE, lessonName));
        }
    }

    private Double calculateExamAverage(Double midtermExam, Double finalExam) {
        return ((midtermExamPercentage * midtermExam) + (finalExamPercentage * finalExam));
    }

    private Note checkLetterGrade(Double average) {

        if (average < 50.00) return Note.FF;
        if (average < 60.00) return Note.DD;
        if (average < 65.00) return Note.CC;
        if (average < 70.00) return Note.CB;
        if (average < 75.00) return Note.BB;
        if (average < 80.00) return Note.BA;
        return Note.AA;
    }

    public ResponseMessage deleteById(Long studentInfoId) {

        isStudentInfoExistsById(studentInfoId);

        studentInfoRepository.deleteById(studentInfoId);

        return ResponseMessage.builder()
                .message(SuccessMessages.STUDENT_INFO_DELETED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .build();

    }

    public StudentInfo isStudentInfoExistsById(Long id) {
        return studentInfoRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException(
                        String.format(ErrorMessages.STUDENT_INFO_NOT_FOUND_MESSAGE, id)));
    }

    public ResponseMessage<StudentInfoResponse> update(UpdateStudentInfoRequest studentInfoRequest, Long studentInfoId) {

        StudentInfo studentInfo = isStudentInfoExistsById(studentInfoId);

        Lesson lesson = lessonService.getLessonById(studentInfoRequest.getLessonId());

        EducationTerm educationTerm = educationTermService.getEducationTermById(studentInfoRequest.getEducationTermId());

        Double noteAverage = calculateExamAverage(
                studentInfoRequest.getMidtermExam(),
                studentInfoRequest.getFinalExam()
        );

        Note note = checkLetterGrade(noteAverage);

        studentInfo.setLesson(lesson);
        studentInfo.setEducationTerm(educationTerm);
        studentInfo.setMidtermExam(studentInfoRequest.getMidtermExam());
        studentInfo.setFinalExam(studentInfoRequest.getFinalExam());
        studentInfo.setInfoNote(studentInfoRequest.getInfoNote());
        studentInfo.setExamAverage(noteAverage);
        studentInfo.setLetterGrade(note);

        StudentInfo updatedStudentInfo = studentInfoRepository.save(studentInfo);

        return ResponseMessage.<StudentInfoResponse>builder()
                .message(SuccessMessages.STUDENT_INFO_UPDATED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .object(studentInfoMapper.mapStudentInfoToStudentInfoResponse(updatedStudentInfo))
                .build();

    }

    public Page<StudentInfoResponse> getAllForTeacher(int page, int size) {

        Pageable pageable = pageableHelper.getPageableWithProperties(page, size);
        String username = SecurityContextUtils.getAuthenticatedUsername();

        return studentInfoRepository
                .findByTeacher_Username(username, pageable)
                .map(studentInfoMapper::mapStudentInfoToStudentInfoResponse);

    }

    public Page<StudentInfoResponse> getAllForStudent(int page, int size) {

        Pageable pageable = pageableHelper.getPageableWithProperties(page, size);
        String username = SecurityContextUtils.getAuthenticatedUsername();

        return studentInfoRepository
                .findByStudent_Username(username, pageable)
                .map(studentInfoMapper::mapStudentInfoToStudentInfoResponse);
    }

    public Page<StudentInfoResponse> getAllStudentInfoByPage(int page, int size, String sort, String type) {
        Pageable pageable = pageableHelper.getPageableWithProperties(page, size, sort, type);

        return studentInfoRepository.findAll(pageable)
                .map(studentInfoMapper::mapStudentInfoToStudentInfoResponse);
    }

}
