package vn.edu.fpt.model.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import vn.edu.fpt.model.requests.GuardScheduleRequest;

public class GuardScheduleRequestValidator
        implements ConstraintValidator<ValidGuardScheduleRequest, GuardScheduleRequest> {

    @Override
    public void initialize(ValidGuardScheduleRequest constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(GuardScheduleRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return false;
        }

        boolean hasSimpleSchedule = request.isSimpleSchedule();
        boolean hasDetailedSchedule = request.isDetailedSchedule();

        // Must have exactly one format
        if (!hasSimpleSchedule && !hasDetailedSchedule) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Either provide (daysOfWeek, startTime, endTime) for simple schedule or daySchedules for detailed schedule")
                    .addConstraintViolation();
            return false;
        }

        if (hasSimpleSchedule && hasDetailedSchedule) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Cannot provide both simple and detailed schedule formats. Choose one format only")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}
