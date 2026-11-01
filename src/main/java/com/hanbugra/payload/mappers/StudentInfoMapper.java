package com.hanbugra.payload.mappers;

import com.hanbugra.entity.concretes.business.EducationTerm;
import com.hanbugra.entity.concretes.business.Lesson;
import com.hanbugra.entity.concretes.business.StudentInfo;
import com.hanbugra.entity.enums.Note;

import com.hanbugra.payload.request.business.StudentInfoRequest;
import com.hanbugra.payload.request.business.UpdateStudentInfoRequest;
import com.hanbugra.payload.response.business.StudentInfoResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class StudentInfoMapper {

    private final UserMapper studentMapper;

    public StudentInfo mapStudentInfoRequestToStudentInfo(StudentInfoRequest studentInfoRequest,
                                                          Note note,
                                                          Double average,
                                                          Lesson lesson,
                                                          EducationTerm educationTerm) {

        return StudentInfo.builder()

                .infoNote(studentInfoRequest.getInfoNote())
                .absentee(studentInfoRequest.getAbsentee())
                .midtermExam(studentInfoRequest.getMidtermExam())
                .finalExam(studentInfoRequest.getFinalExam())

                .examAverage(average)
                .letterGrade(note)

                .lesson(lesson)
                .educationTerm(educationTerm)
                .build();

    }

    public StudentInfoResponse mapStudentInfoToStudentInfoResponse(StudentInfo studentInfo) {

        return StudentInfoResponse.builder()

                .lessonName(studentInfo.getLesson().getLessonName())
                .creditScore(studentInfo.getLesson().getCreditScore())
                .isCompulsory(studentInfo.getLesson().getIsCompulsory())

                .educationTerm(studentInfo.getEducationTerm().getTerm())

                .id(studentInfo.getId())
                .absentee(studentInfo.getAbsentee())
                .midtermExam(studentInfo.getMidtermExam())
                .finalExam(studentInfo.getFinalExam())
                .infoNote(studentInfo.getInfoNote())
                .note(studentInfo.getLetterGrade())
                .average(studentInfo.getExamAverage())

                .studentResponse(studentMapper.mapUserToStudentResponse(studentInfo.getStudent()))
                .build();

    }

    public void updateStudentInfoFromRequest(StudentInfo studentInfo,
                                             UpdateStudentInfoRequest request,
                                             Lesson lesson,
                                             EducationTerm educationTerm,
                                             Note note,
                                             Double average) {

        studentInfo.setInfoNote(request.getInfoNote());
        studentInfo.setAbsentee(request.getAbsentee());
        studentInfo.setMidtermExam(request.getMidtermExam());
        studentInfo.setFinalExam(request.getFinalExam());

        studentInfo.setExamAverage(average);
        studentInfo.setLetterGrade(note);

        studentInfo.setLesson(lesson);
        studentInfo.setEducationTerm(educationTerm);

    }

}
