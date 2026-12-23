package com.project.bookingrest;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URISyntaxException;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
public class BookingController {

    private final BookingRepository bookingRepository;
    private final BookingResourceAssembler bookingResourceAssembler;

    BookingController(BookingRepository bookingRepository,
                      BookingResourceAssembler bookingResourceAssembler) {
        this.bookingRepository = bookingRepository;
        this.bookingResourceAssembler = bookingResourceAssembler;
    }

    @GetMapping(value = "/reservas", produces = "application/json; charset=UTF-8")
    public CollectionModel<EntityModel<Booking>> allBookings() {

        List<EntityModel<Booking>> bookingsResource = bookingRepository.findAll().stream()
                .map(bookingResourceAssembler::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(bookingsResource,
                linkTo(methodOn(BookingController.class).allBookings()).withSelfRel());
    }

    @GetMapping(value = "/reservas/{idBooking}", produces = "application/json; charset=UTF-8")
    EntityModel<Booking> oneBooking(@PathVariable Long idBooking) {

        Booking booking = bookingRepository.findById(idBooking)
                .orElseThrow(() -> new BookingNotFoundException(idBooking));

        return bookingResourceAssembler.toModel(booking);
    }

    @PostMapping("/reservas")
    ResponseEntity<?> newBooking(@RequestBody Booking newBooking) throws URISyntaxException {

        EntityModel<Booking> resource =
                bookingResourceAssembler.toModel(bookingRepository.save(newBooking));

        return ResponseEntity
                .created(resource.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(resource);
    }

    @DeleteMapping(value = "/reservas/{id_booking}", produces = "application/json; charset=UTF-8")
    ResponseEntity<?> deleteBooking(@PathVariable Long id_booking) {
        bookingRepository.deleteById(id_booking);
        return ResponseEntity.noContent().build();
    }
}
