package com.hanbugra.messages;


public class ErrorMessages {

    private ErrorMessages() {

    }

    public static final String PASSWORDS_DO_NOT_MATCH = "Passwords do not match";

    public static final String NOT_PERMITTED_METHOD_MESSAGE = "You do not have permission to perform this operation";

    public static final String USERNAME_ALREADY_REGISTERED_MESSAGE = "User with username '%s' is already registered";

    public static final String SSN_ALREADY_REGISTERED_MESSAGE = "User with SSN '%s' is already registered";

    public static final String EMAIL_ALREADY_REGISTERED_MESSAGE = "User with email '%s' is already registered";

    public static final String PHONE_NUMBER_ALREADY_REGISTERED_MESSAGE = "User with phone number '%s' is already registered";

    public static final String ROLE_NOT_FOUND_MESSAGE = "Role not found in the database";

    public static final String USER_DOES_NOT_HAVE_ROLE_MESSAGE = "User with id '%s' does not have role '%s'";

    public static final String USER_NOT_FOUND_WITH_ID_MESSAGE = "User not found with id: '%s'";

    public static final String USER_NOT_FOUND_WITH_USERNAME_MESSAGE = "User not found with username: '%s'";

    public static final String USER_ROLE_MISMATCH_MESSAGE = "The role of the user with id '%s' is not '%s'";

    public static final String ADVISOR_TEACHER_NOT_FOUND_MESSAGE = "Advisor teacher with id '%s' not found";

    public static final String ADVISOR_TEACHER_ALREADY_EXISTS_MESSAGE = "Advisor teacher with id '%s' already exists";

    public static final String EDUCATION_TERM_NOT_FOUND_MESSAGE = "Education term with id '%s' not found";

    public static final String EDUCATION_START_DATE_BEFORE_LAST_REGISTRATION_DATE_MESSAGE =
            "Start date cannot be earlier than the last registration date";

    public static final String EDUCATION_END_DATE_BEFORE_START_DATE_MESSAGE =
            "End date cannot be earlier than the start date";

    public static final String EDUCATION_TERM_ALREADY_EXISTS_BY_TERM_AND_YEAR_MESSAGE =
            "Education term with this term and year already exists";

    public static final String EDUCATION_TERM_DATE_CONFLICT_MESSAGE =
            "There is a conflict regarding the dates of the education term";

    public static final String LESSON_ALREADY_EXISTS_WITH_NAME_MESSAGE = "Lesson with name '%s' already exists";

    public static final String LESSON_NOT_FOUND_WITH_FIELD_MESSAGE = "Lesson with field '%s' not found";

    public static final String LESSON_ALREADY_REGISTERED_MESSAGE = "Lesson with name '%s' is already registered";

    public static final String LESSON_NOT_FOUND_IN_LIST_MESSAGE = "Lesson not found in the list";

    public static final String TIME_NOT_VALID_MESSAGE = "Incorret time format or value";

    public static final String LESSON_PROGRAM_NOT_FOUND_WITH_FIELD_MESSAGE = "Lesson program with field '%s' not found";

    public static final String LESSON_PROGRAM_NOT_FOUND_MESSAGE = "Lesson program not found";

    public static final String LESSON_PROGRAM_ALREADY_EXISTS_MESSAGE =
            "Course schedule cannot be selected for the same hour and date";

    public static final String STUDENT_INFO_NOT_FOUND_MESSAGE = "Student info with id '%s' not found";

    public static final String MEET_HOURS_CONFLICT_MESSAGE = "Meeting hours conflict with existing meetings";

    public static final String MEET_NOT_FOUND_MESSAGE = "Meet with id '%s' not found";

}
