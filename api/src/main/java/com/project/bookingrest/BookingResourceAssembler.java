package com.project.bookingrest;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class BookingResourceAssembler implements RepresentationModelAssembler<Booking, EntityModel<Booking>> {

    @Override
    public EntityModel<Booking> toModel(Booking booking) {
        return EntityModel.of(booking,
                linkTo(methodOn(BookingController.class).oneBooking(booking.getId())).withSelfRel(),
                linkTo(methodOn(BookingController.class).allBookings()).withRel("bookings"));
    }
}
