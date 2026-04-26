package com.session08_bai5.validation;

import com.session08_bai5.dto.TourDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TourPriceValidator implements ConstraintValidator<ValidTourPrice, TourDto> {

    @Override
    public boolean isValid(TourDto tourDto, ConstraintValidatorContext context) {
        if (tourDto == null || tourDto.getAdultPrice() == null || tourDto.getChildPrice() == null) {
            return true; 
        }
        
        if (tourDto.getChildPrice() > tourDto.getAdultPrice()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                   .addPropertyNode("childPrice")
                   .addConstraintViolation();
            return false;
        }
        return true;
    }
}
