package com.hanbugra.service.business;

import com.hanbugra.entity.concretes.business.EducationTerm;
import com.hanbugra.entity.concretes.business.Lesson;
import com.hanbugra.entity.concretes.business.LessonProgram;
import com.hanbugra.exception.BadRequestException;
import com.hanbugra.exception.ResourceNotFoundException;
import com.hanbugra.messages.ErrorMessages;
import com.hanbugra.messages.SuccessMessages;
import com.hanbugra.payload.mappers.LessonProgramMapper;
import com.hanbugra.payload.request.business.LessonProgramRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.LessonProgramResponse;
import com.hanbugra.repository.business.LessonProgramRepository;
import com.hanbugra.service.helper.PageableHelper;
import com.hanbugra.service.validator.DateTimeValidator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonProgramService {

    private final LessonProgramRepository lessonProgramRepository;
    private final LessonService lessonService;
    private final EducationTermService educationTermService;
    private final DateTimeValidator dateTimeValidator;
    private final LessonProgramMapper lessonProgramMapper;
    private final PageableHelper pageableHelper;


    public ResponseMessage<LessonProgramResponse> saveLessonProgram(LessonProgramRequest lessonProgramRequest) {

        Set<Lesson> lessons = lessonService.getLessonByLessonIdSet(lessonProgramRequest.getLessonIdList());

        EducationTerm educationTerm = educationTermService.getEducationTermById(lessonProgramRequest.getEducationTermId());

        if (lessons.isEmpty()) {
            throw new ResourceNotFoundException(ErrorMessages.LESSON_NOT_FOUND_IN_LIST_MESSAGE);
        }

        dateTimeValidator.checkTimeWithException(lessonProgramRequest.getStartTime(), lessonProgramRequest.getStopTime());

        LessonProgram lessonProgram = lessonProgramMapper.
                mapLessonProgramRequestToLessonProgram(lessonProgramRequest, lessons, educationTerm);

        LessonProgram savedLessonProgram = lessonProgramRepository.save(lessonProgram);

        return ResponseMessage.<LessonProgramResponse>builder()
                .message(SuccessMessages.LESSON_PROGRAM_SAVED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.CREATED)
                .object(lessonProgramMapper.mapLessonProgramToLessonProgramResponse(savedLessonProgram))
                .build();
    }

    public List<LessonProgramResponse> getAllLessonPrograms() {
        return lessonProgramRepository
                .findAll()
                .stream()
                .map(lessonProgramMapper::mapLessonProgramToLessonProgramResponse)
                .collect(Collectors.toList());
    }

    public LessonProgramResponse getLessonProgramById(Long id) {

        return lessonProgramMapper.mapLessonProgramToLessonProgramResponse(getLessonProgramEntityById(id));

    }

    public LessonProgram getLessonProgramEntityById(Long id) {
        return lessonProgramRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException(
                        String.format(ErrorMessages.LESSON_PROGRAM_NOT_FOUND_WITH_FIELD_MESSAGE, id)));
    }

    public Set<LessonProgram> getLessonProgramsByIdSet(Set<Long> lessonIdSet) {

        Set<LessonProgram> lessonPrograms = lessonProgramRepository.findByIdIn(lessonIdSet);

        if (lessonPrograms.size() != lessonIdSet.size()) {
            throw new BadRequestException(ErrorMessages.LESSON_PROGRAM_NOT_FOUND_MESSAGE);
        }
        return lessonPrograms;
    }

    public List<LessonProgramResponse> getAllUnassigned() {

        return lessonProgramRepository.findByUsers_IdNull()
                .stream()
                .map(lessonProgramMapper::mapLessonProgramToLessonProgramResponse)
                .collect(Collectors.toList());

    }

    public ResponseMessage<Void> deleteById(Long id) {

        getLessonProgramEntityById(id);

        lessonProgramRepository.deleteById(id);

        return ResponseMessage.<Void>builder()
                .message(SuccessMessages.LESSON_PROGRAM_DELETED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .build();

    }

    public Set<LessonProgramResponse> getAllLessonProgramByUser(HttpServletRequest httpServletRequest) {

        String username = (String) httpServletRequest.getAttribute("username");

        return lessonProgramRepository.findByUsers_Username(username)
                .stream()
                .map(lessonProgramMapper::mapLessonProgramToLessonProgramResponse)
                .collect(Collectors.toSet());

    }


    public List<LessonProgramResponse> getAllAssigned() {

        return lessonProgramRepository.findByUsers_IdNotNull()
                .stream()
                .map(lessonProgramMapper::mapLessonProgramToLessonProgramResponse)
                .collect(Collectors.toList());

    }

    public Page<LessonProgramResponse> getAllLessonProgramByPage(int page, int size, String sort, String type) {
        Pageable pageable = pageableHelper.getPageableWithProperties(page, size, sort, type);

        return lessonProgramRepository.findAll(pageable)
                .map(lessonProgramMapper::mapLessonProgramToLessonProgramResponse);
    }

}
