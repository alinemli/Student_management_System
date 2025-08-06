package com.tpe.student_management.payload.messages;

public class ErrorMessages {
    public static final String OLD_PASSWORD_MISMATCH = "The old password does not match the records.";

    public static final String NOT_PERMITTED_ACTION = "You are not allowed to do this operation.";

    public static final String USERNAME_ALREADY_IN_USE = "The username: %s is already in use! Please try another one.";

    public static final String EMAIL_ALREADY_IN_USE = "The email: %s is already in use! Please try another one.";

    public static final String SSN_ALREADY_IN_USED = "The ssn: %s is already in use!";

    public static final String PHONE_ALREADY_IN_USE = "The phone number: %s is already in use! Please try another one.";

    public static final String ROLE_NOT_FOUND = "Role not found!";

    public static final String ROLE_DEFINITION_NOT_FOUND = "No such role: %s exists";

    public static final String USER_ID_NOT_FOUND = "No user found with ID: %s";

    public static final String NOT_FOUND_ADVISOR_MESSAGE = "Error: Advisor Teacher with id : %s not found";

    public static final String NOT_FOUND_USER_WITH_ROLE_MESSAGE = "Error: The role information of the user with id %s is not role: %s" ;
    public static final String TEACHER_ALREADY_ADVISOR = "Teacher with id: %s is already an advisor teacher.";
    public static final String EDUCATION_TERM_NOT_FOUND = "No education term was found with ID: %s";
    public static final String EDUCATION_TERM_ALREADY_EXISTS = "Education Term with Term And Year already exists!";
    public static final String TERM_CONFLICTS = "Term dates are conflicting!";
    public static final String TERM_START_EARLIER_THAN_LAST_REGISTRATION = "Term start date cannot be earlier than " +
            "the last registration date";
    public static final String TERM_END_EARLIER_THAN_START = "Term end date cannot be earlier than start date!";

    public static final String LESSON_NAME_ALREADY_EXISTS = "A lesson with name: %s already exists!";
    public static final String LESSON_ID_NOT_FOUND = "No Lesson found with ID: %s";
    public static final String LESSON_NAME_NOT_FOUND = "No Lesson found with name: %s";
    public static final String LESSON_PROGRAM_TIME_CONFLICT = "Start and end times are conflicting!";
    public static final String LESSON_PROGRAM_ID_NOT_FOUND = "No Lesson Program found with ID: %s";
    public static final String STUDENT_INFO_ID_NOT_FOUND = "No Student Info found with ID: %s";
    public static final String NO_LESSON_PROGRAM_FOUND = "Error: Lesson program with this field not found";
    public static final String LESSON_PROGRAM_ALREADY_EXISTS = "Error: Lesson program can not be selected for the " +
            "same hour and date";
    public static final String MEET_HOURS_CONFLICT = "Error: Meet hours are conflicting.";
    public static final String MEET_ID_NOT_FOUND = "No Meet found with ID: %s";


    private ErrorMessages(){}
}
