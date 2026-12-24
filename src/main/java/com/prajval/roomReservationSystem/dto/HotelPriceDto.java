package com.prajval.roomReservationSystem.dto;

import com.prajval.roomReservationSystem.entity.Hotel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;

@Data
@NoArgsConstructor
public class HotelPriceDto {

    private HotelDto hotel;
    private Double price;

    public HotelPriceDto(Hotel hotel, Double price) {
        this.hotel = new ModelMapper().map(hotel, HotelDto.class);
        this.price = price;
    }
}
