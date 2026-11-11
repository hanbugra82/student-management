package com.hanbugra.service.business;

import com.hanbugra.entity.concretes.business.EducationTerm;
import com.hanbugra.exception.BadRequestException;
import com.hanbugra.exception.ResourceNotFoundException;
import com.hanbugra.messages.ErrorMessages;
import com.hanbugra.messages.SuccessMessages;
import com.hanbugra.payload.mappers.EducationTermMapper;
import com.hanbugra.payload.request.business.EducationTermRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.EducationTermResponse;
import com.hanbugra.repository.business.EducationTermRepository;
import com.hanbugra.service.helper.PageableHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EducationTermService {

    private final EducationTermRepository educationTermRepository;
    private final EducationTermMapper educationTermMapper;
    private final PageableHelper pageableHelper;


    public ResponseMessage<EducationTermResponse> saveEducationTerm(EducationTermRequest educationTermRequest) {

        validateEducationTermDates(educationTermRequest);

        EducationTerm savedEducationTerm =
                educationTermRepository.save(educationTermMapper.mapEducationTermRequestToEducationTerm(educationTermRequest));

        return ResponseMessage.<EducationTermResponse>builder()
                .message(SuccessMessages.EDUCATION_TERM_SAVED_SUCCESSFULLY_MESSAGE)
                .object(educationTermMapper.mapEducationTermToEducationTermResponse(savedEducationTerm))
                .httpStatus(HttpStatus.CREATED)
                .build();
    }

    private void validateEducationTermDatesForRequest(EducationTermRequest request) {

        if (request.getLastRegistrationDate().isAfter(request.getStartDate())) {
            throw new ResourceNotFoundException(ErrorMessages.EDUCATION_START_DATE_BEFORE_LAST_REGISTRATION_DATE_MESSAGE);
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new ResourceNotFoundException(ErrorMessages.EDUCATION_END_DATE_BEFORE_START_DATE_MESSAGE);
        }

    }

    private void validateEducationTermDates(EducationTermRequest request) {

        validateEducationTermDatesForRequest(request);

        if (educationTermRepository.existsByTermAndYear(request.getTerm(), request.getStartDate().getYear())) {
            throw new ResourceNotFoundException(ErrorMessages.EDUCATION_TERM_ALREADY_EXISTS_BY_TERM_AND_YEAR_MESSAGE);
        }

        boolean isOverlap = educationTermRepository.findByYear(request.getStartDate().getYear())
                .stream()
                .anyMatch(existingTerm ->

                        existingTerm.getStartDate().equals(request.getStartDate()) ||
                                (existingTerm.getStartDate().isBefore(request.getStartDate()) &&
                                        existingTerm.getEndDate().isAfter(request.getStartDate())) ||
                                (existingTerm.getStartDate().isBefore(request.getEndDate()) &&
                                        existingTerm.getEndDate().isAfter(request.getEndDate())) ||
                                (existingTerm.getStartDate().isAfter(request.getStartDate())
                                && existingTerm.getEndDate().isBefore(request.getEndDate()))

                );
        if (isOverlap) {
            throw new BadRequestException(ErrorMessages.EDUCATION_TERM_DATE_CONFLICT_MESSAGE);
        }

    }

    public EducationTermResponse getEducationTermResponseById(Long id) {

        EducationTerm term = getEducationTermById(id);

        return educationTermMapper.mapEducationTermToEducationTermResponse(term);

    }

    public EducationTerm getEducationTermById(Long id) {
        return educationTermRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException(String.format(ErrorMessages.EDUCATION_TERM_NOT_FOUND_MESSAGE, id)));
    }

    public List<EducationTermResponse> getAllEducationTerms() {
        return educationTermRepository.findAll()
                .stream()
                .map(educationTermMapper::mapEducationTermToEducationTermResponse)
                .collect(Collectors.toList());
    }

    public Page<EducationTermResponse> getAllEducationTermsByPage(int page, int size, String sort, String type) {
        Pageable pageable = pageableHelper.getPageableWithProperties(page, size, sort, type);
        return educationTermRepository.findAll(pageable)
                .map(educationTermMapper::mapEducationTermToEducationTermResponse);
    }

    public ResponseMessage<?> deleteEducationTermById(Long id) {

        getEducationTermById(id);

        educationTermRepository.deleteById(id);

        return ResponseMessage.builder()
                .message(SuccessMessages.EDUCATION_TERM_DELETED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .build();

    }
    public ResponseMessage<EducationTermResponse> updateEducationTerm(Long id, EducationTermRequest request) {

        getEducationTermById(id);

        validateEducationTermDates(request);

        EducationTerm educationTermUpdated =
                educationTermRepository.save(
                        educationTermMapper.mapEducationTermRequestToUpdatedEducationTerm(id, request)
                );

        return ResponseMessage.<EducationTermResponse>builder()
                .message(SuccessMessages.EDUCATION_TERM_UPDATED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .object(educationTermMapper.mapEducationTermToEducationTermResponse(educationTermUpdated))
                .build();

    }
}
