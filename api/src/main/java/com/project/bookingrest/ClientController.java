package com.project.bookingrest;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClientBuilder;
import com.google.gson.Gson;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
public class ClientController {

    private final ClientRepository clientRepository;
    private final BookingRepository bookingRepository;
    private final ClientResourceAssembler clientResourceAssembler;

    ClientController(ClientRepository clientRepository, BookingRepository bookingRepository,
                     ClientResourceAssembler clientResourceAssembler) {
        this.clientRepository = clientRepository;
        this.bookingRepository = bookingRepository;
        this.clientResourceAssembler = clientResourceAssembler;
    }

    private void postClientToHotel(Client client, Long hotelId, int bedroomNum) throws IOException {
        String postUrl = "http://localhost:9090/hotel/" + hotelId + "/quartos/" + bedroomNum;
        sendPost(postUrl, client);
    }

    private <T> void sendPost(String postUrl, T object) throws IOException {
        Gson gson = new Gson();
        HttpClient httpClient = HttpClientBuilder.create().build();
        HttpPost post = new HttpPost(postUrl);
        StringEntity postingString = new StringEntity(gson.toJson(object));

        post.setEntity(postingString);
        post.setHeader("Content-Type", "application/json");

        HttpResponse response = httpClient.execute(post);
    }

    private void postClientToFlight(Client client, Long flightId) throws IOException {
        String postUrl = "http://localhost:8080/voos/" + flightId;
        sendPost(postUrl, client);
    }

    @GetMapping(value = "/clientes", produces = "application/json; charset=UTF-8")
    public CollectionModel<EntityModel<Client>> allClients() {
        List<EntityModel<Client>> clientsResource = clientRepository.findAll().stream()
                .map(clientResourceAssembler::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(clientsResource,
                linkTo(methodOn(ClientController.class).allClients()).withSelfRel());
    }

    @GetMapping(value = "/clientes/{idClient}", produces = "application/json; charset=UTF-8")
    public EntityModel<Client> oneClient(@PathVariable Long idClient) {
        Client client = clientRepository.findById(idClient)
                .orElseThrow(() -> new ClientNotFoundException(idClient));

        return clientResourceAssembler.toModel(client);
    }

    @PostMapping("/reservas/{idBooking}")
    ResponseEntity<?> newClientWithBooking(@RequestBody Client newClient,
                                           @PathVariable Long idBooking)
            throws URISyntaxException, IOException {

        Booking booking = bookingRepository.findById(idBooking)
                .orElseThrow(() -> new BookingNotFoundException(idBooking));

        newClient.setBooking(booking);
        EntityModel<Client> resource =
                clientResourceAssembler.toModel(clientRepository.save(newClient));

        postClientToHotel(newClient, booking.getHotelId(), booking.getBedroomNum());
        postClientToFlight(newClient, booking.getFlightId());

        return ResponseEntity
                .created(resource.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(resource);
    }
}
