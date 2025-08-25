package com.client_data.controller;

import com.client_data.model.Client;
import com.client_data.model.ClientDto;
import com.client_data.repository.ClientRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/clients")
public class ClientsController {

    private final ClientRepository clientRepository;

    // Constructor injection
    public ClientsController(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    // GET all clients
    @GetMapping({"", "/"})
    public String getClients(Model model) {
        var clients = clientRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        model.addAttribute("clients", clients);
        return "clients/index";
    }

    // GET the creation form
    @GetMapping("/create")
    public String createClient(Model model) {
        model.addAttribute("clientDto", new ClientDto());
        return "clients/create";
    }

    // POST form submission
    @PostMapping("/create")
    public String saveClient(@Valid @ModelAttribute("clientDto") ClientDto clientDto,
                             BindingResult result,
                             Model model) {

        // Check for duplicate email
        Optional<Client> existingClient = clientRepository.findByEmail(clientDto.getEmail());
        if (existingClient.isPresent()) {
            result.rejectValue("email", "error.clientDto", "Email already exists");
        }

        // Return to form if validation fails
        if (result.hasErrors()) {
            return "clients/create";
        }

        // Map DTO to Entity
        Client client = new Client();
        client.setFirstName(clientDto.getFirstName());
        client.setLastName(clientDto.getLastName());
        client.setEmail(clientDto.getEmail());
        client.setPhone(clientDto.getPhone());
        client.setAddress(clientDto.getAddress());
        client.setStatus(clientDto.getStatus());

        // Save to database
        clientRepository.save(client);

        // Redirect to clients list
        return "redirect:/clients";
    }
}
