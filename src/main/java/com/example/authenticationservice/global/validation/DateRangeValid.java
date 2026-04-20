package com.example.authenticationservice.global.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = DateRangeValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface DateRangeValid {
    String message() default "Date range must not exceed 2 months";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
