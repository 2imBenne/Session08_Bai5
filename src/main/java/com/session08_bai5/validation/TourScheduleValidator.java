package com.session08_bai5.validation;

import com.session08_bai5.dto.TourDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TourScheduleValidator implements ConstraintValidator<ValidTourSchedule, TourDto> {

    @Override
    public boolean isValid(TourDto tourDto, ConstraintValidatorContext context) {
        if (tourDto == null || tourDto.getStartDate() == null || tourDto.getEndDate() == null) {
            return true; // Let @NotNull handle this
        }
        
        if (!tourDto.getEndDate().isAfter(tourDto.getStartDate())) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                   .addPropertyNode("endDate")
                   .addConstraintViolation();
            return false;
        }
        return true;
    }
}
