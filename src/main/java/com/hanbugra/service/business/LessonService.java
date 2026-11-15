package com.hanbugra.service.business;

import com.hanbugra.entity.concretes.business.Lesson;
import com.hanbugra.exception.ConflictException;
import com.hanbugra.exception.ResourceNotFoundException;
import com.hanbugra.messages.ErrorMessages;
import com.hanbugra.messages.SuccessMessages;
import com.hanbugra.payload.mappers.LessonMapper;
import com.hanbugra.payload.request.business.LessonRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.LessonResponse;
import com.hanbugra.repository.business.LessonRepository;
import com.hanbugra.service.helper.PageableHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final LessonMapper lessonMapper;
    private final PageableHelper pageableHelper;


    public ResponseMessage<LessonResponse> saveLesson(LessonRequest lessonRequest) {

        checkLessonExistenceByName(lessonRequest.getLessonName());

        Lesson savedLesson = lessonRepository.save(lessonMapper.mapLessonRequestToLesson(lessonRequest));

        return ResponseMessage.<LessonResponse>builder()
                .object(lessonMapper.mapLessonToLessonResponse(savedLesson))
                .message(SuccessMessages.LESSON_SAVED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.CREATED)
                .build();
    }

    private void checkLessonExistenceByName(String lessonName) {
        boolean lessonExist = lessonRepository.existsByLessonNameEqualsIgnoreCase(lessonName);

        if (lessonExist) {
            throw new ConflictException(
                    String.format(ErrorMessages.LESSON_ALREADY_EXISTS_WITH_NAME_MESSAGE, lessonName));
        }

    }

    public ResponseMessage<?> deleteLesson(Long id) {

        getLessonById(id);

        lessonRepository.deleteById(id);

        return ResponseMessage.builder()
                .message(SuccessMessages.LESSON_DELETED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .build();
    }

    public Lesson getLessonById(Long id) {
        return lessonRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException(String.format(ErrorMessages.LESSON_NOT_FOUND_WITH_FIELD_MESSAGE, id)));
    }

    public ResponseMessage<LessonResponse> getLessonByLessonName(String lessonName) {

        Optional<Lesson> lessonOptinal = lessonRepository.findByLessonNameIgnoreCase(lessonName);

        if (lessonOptinal.isPresent()) {
            return ResponseMessage.<LessonResponse>builder()
                    .message(SuccessMessages.LESSON_FOUND_SUCCESSFULLY_MESSAGE)
                    .object(lessonMapper.mapLessonToLessonResponse(lessonOptinal.get()))
                    .httpStatus(HttpStatus.OK)
                    .build();
        } else {
            return ResponseMessage.<LessonResponse>builder()
                    .message(String.format(ErrorMessages.LESSON_NOT_FOUND_WITH_FIELD_MESSAGE, lessonName))
                    .httpStatus(HttpStatus.NOT_FOUND)
                    .build();
        }
    }

    public Page<LessonResponse> findLessonByPage(int page, int size, String sort, String type) {
        Pageable pageable = pageableHelper.getPageableWithProperties(page, size, sort, type);
        return lessonRepository.findAll(pageable).map(lessonMapper::mapLessonToLessonResponse);
    }

    public Set<Lesson> getLessonEntitiesByLessonIdSet(Set<Long> idSet) {
        Set<Lesson> lessons = lessonRepository.findByLessonIdIn(idSet);

        if (lessons.size() != idSet.size()) {
            throw new ResourceNotFoundException(
                    String.format(ErrorMessages.LESSON_NOT_FOUND_WITH_FIELD_MESSAGE, idSet));
        }

        return lessons;
    }

    public Set<LessonResponse> getLessonResponsesByLessonIdSet(Set<Long> idSet) {
        return getLessonEntitiesByLessonIdSet(idSet).stream()
                .map(lessonMapper::mapLessonToLessonResponse)
                .collect(Collectors.toSet());
    }

    public LessonResponse updateLessonById(Long lessonId, LessonRequest lessonRequest) {

        Lesson lesson = getLessonById(lessonId);

        if (!(lesson.getLessonName().equalsIgnoreCase(lessonRequest.getLessonName())) &&
        lessonRepository.existsByLessonNameEqualsIgnoreCase(lessonRequest.getLessonName())) {
            throw new ConflictException(
                    String.format(ErrorMessages.LESSON_ALREADY_EXISTS_WITH_NAME_MESSAGE, lessonRequest.getLessonName())
            );
        }

        Lesson updatedLesson = lessonMapper.mapLessonRequestToUpdatedLesson(lessonId, lessonRequest);

        updatedLesson.setLessonPrograms(lesson.getLessonPrograms());

        Lesson savedLesson = lessonRepository.save(updatedLesson);

        return lessonMapper.mapLessonToLessonResponse(savedLesson);

    }
}
