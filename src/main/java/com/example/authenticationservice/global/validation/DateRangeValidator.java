package com.example.authenticationservice.global.validation;

import com.example.authenticationservice.user.dto.filter.BaseQueryRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateRangeValidator implements ConstraintValidator<DateRangeValid, BaseQueryRequest<?>> {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int MAX_MONTHS = 2;

    @Override
    public boolean isValid(BaseQueryRequest<?> request, ConstraintValidatorContext context) {
        if (request == null) return true;

        String from = request.getFromTime();
        String to = request.getToTime();

        if (!StringUtils.hasText(from) || !StringUtils.hasText(to)) return true;

        try {
            LocalDateTime fromDate = LocalDateTime.parse(from, FORMATTER);
            LocalDateTime toDate = LocalDateTime.parse(to, FORMATTER);

            if (fromDate.isAfter(toDate)) {
                buildConstraintViolation(context, "fromTime must be before toTime", "fromTime");
                return false;
            }

            LocalDateTime maxTo = fromDate.plusMonths(MAX_MONTHS);
            if (toDate.isAfter(maxTo)) {
                buildConstraintViolation(context, "Date range must not exceed 2 months", "toTime");
                return false;
            }

            return true;
        } catch (DateTimeParseException e) {
            buildConstraintViolation(context, "Invalid date format. Expected: yyyy-MM-dd HH:mm:ss", "fromTime");
            return false;
        }
    }

    private void buildConstraintViolation(ConstraintValidatorContext ctx, String message, String field) {
        ctx.disableDefaultConstraintViolation();
        ctx.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
