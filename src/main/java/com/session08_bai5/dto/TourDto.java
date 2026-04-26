package com.session08_bai5.dto;

import com.session08_bai5.validation.ValidTourCode;
import com.session08_bai5.validation.ValidTourPrice;
import com.session08_bai5.validation.ValidTourSchedule;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@ValidTourSchedule
@ValidTourPrice
public class TourDto {

    @NotNull(message = "Mã Tour không được để trống")
    @ValidTourCode
    private String tourCode;

    @NotNull(message = "Giá người lớn không được để trống")
    @Positive(message = "Giá người lớn phải lớn hơn 0")
    private Double adultPrice;

    @NotNull(message = "Giá trẻ em không được để trống")
    @Positive(message = "Giá trẻ em phải lớn hơn 0")
    private Double childPrice;

    @NotNull(message = "Ngày khởi hành không được để trống")
    @FutureOrPresent(message = "Ngày khởi hành phải từ ngày hôm nay trở đi")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull(message = "Ngày kết thúc không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    // Getters and Setters

    public String getTourCode() {
        return tourCode;
    }

    public void setTourCode(String tourCode) {
        this.tourCode = tourCode;
    }

    public Double getAdultPrice() {
        return adultPrice;
    }

    public void setAdultPrice(Double adultPrice) {
        this.adultPrice = adultPrice;
    }

    public Double getChildPrice() {
        return childPrice;
    }

    public void setChildPrice(Double childPrice) {
        this.childPrice = childPrice;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
