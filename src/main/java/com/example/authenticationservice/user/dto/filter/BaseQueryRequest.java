package com.example.authenticationservice.user.dto.filter;

import com.example.authenticationservice.global.enums.ErrorCode;
import com.example.authenticationservice.global.enums.TimezoneId;
import com.example.authenticationservice.global.exception.ApplicationException;
import com.example.authenticationservice.global.validation.DateRangeValid;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED)
@DateRangeValid
public abstract class BaseQueryRequest<T> {
    String page = "0";
    String pageSize = "10";
    String sort = "";
    String order = "";
    String isDeleted = "false";

    /** Format: yyyy-MM-dd HH:mm:ss in the given timezone */
    String fromTime = "";

    /** Format: yyyy-MM-dd HH:mm:ss in the given timezone */
    String toTime = "";

    TimezoneId timezone = TimezoneId.UTC;

    String organizationId = "";
    String employeeId = "";

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public abstract Specification<T> build();

    public Pageable getPageable() {
        return PageRequest.of(this.getPage(), this.getPageSize(), this.getSortObject());
    }

    public Instant getFromInstant() {
        return toUtcInstant(this.fromTime);
    }

    public Instant getToInstant() {
        return toUtcInstant(this.toTime);
    }

    private Instant toUtcInstant(String dateTimeStr) {
        if (!StringUtils.hasText(dateTimeStr)) return null;
        try {
            TimezoneId tz = this.timezone != null ? this.timezone : TimezoneId.UTC;
            return LocalDateTime.parse(dateTimeStr, DATE_FORMATTER)
                    .atZone(ZoneId.of(tz.getIanaId()))
                    .toInstant();
        } catch (DateTimeParseException e) {
            throw new ApplicationException(ErrorCode.VALIDATION_ERROR,
                    "Invalid date format '" + dateTimeStr + "'. Expected: yyyy-MM-dd HH:mm:ss");
        }
    }

    int getPage() {
        try {
            return Integer.parseInt(this.page);
        } catch (Exception e) {
            return 0;
        }
    }

    int getPageSize() {
        try {
            return Integer.parseInt(this.pageSize);
        } catch (Exception e) {
            return 10;
        }
    }

    public Sort getSortObject() {
        if (!StringUtils.hasText(this.sort)) {
            return Sort.unsorted();
        }
        return "asc".equalsIgnoreCase(this.order)
                ? Sort.by(Sort.Order.asc(this.sort))
                : Sort.by(Sort.Order.desc(this.sort));
    }

    public boolean isDeleted() {
        return "true".equalsIgnoreCase(this.isDeleted) || "1".equals(this.isDeleted);
    }
}
