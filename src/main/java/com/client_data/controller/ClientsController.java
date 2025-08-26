    package com.client_data.controller;

    import com.client_data.model.Client;
    import com.client_data.model.ClientDto;
    import com.client_data.repository.ClientRepository;
    import jakarta.validation.Valid;
    import org.springframework.data.domain.Sort;
    import org.springframework.stereotype.Controller;
    import org.springframework.ui.Model;
    import org.springframework.validation.BindingResult;
    import org.springframework.web.bind.annotation.*;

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

        // ======================
        // EDIT CLIENT
        // ======================

        // GET edit form
        @GetMapping("/edit/{id}")
        public String editClient(@PathVariable int id, Model model) {
            Optional<Client> clientOpt = clientRepository.findById(id);
            if (clientOpt.isEmpty()) {
                return "redirect:/clients"; // Redirect if not found
            }

            Client client = clientOpt.get();
            ClientDto clientDto = new ClientDto();

            // Map entity to DTO
            clientDto.setFirstName(client.getFirstName());
            clientDto.setLastName(client.getLastName());
            clientDto.setEmail(client.getEmail());
            clientDto.setPhone(client.getPhone());
            clientDto.setAddress(client.getAddress());
            clientDto.setStatus(client.getStatus());

            model.addAttribute("clientDto", clientDto);
            model.addAttribute("clientId", id); // To track which client is being edited
            return "clients/edit";
        }

        // POST update client
        @PostMapping("/edit/{id}")
        public String updateClient(@PathVariable Long id,
                                   @Valid @ModelAttribute("clientDto") ClientDto clientDto,
                                   BindingResult result,
                                   Model model) {
            Optional<Client> existingClient = clientRepository.findById(Math.toIntExact(id));
            if (existingClient.isEmpty()) {
                return "redirect:/clients"; // Redirect if client not found
            }

            // Check for duplicate email with different client
            Optional<Client> duplicateEmail = clientRepository.findByEmail(clientDto.getEmail());
            if (duplicateEmail.isPresent() && duplicateEmail.get().getId() != id.intValue()) {
                result.rejectValue("email", "error.clientDto", "Email already exists");
            }


            if (result.hasErrors()) {
                model.addAttribute("clientId", id);
                return "clients/edit";
            }

            Client client = existingClient.get();
            client.setFirstName(clientDto.getFirstName());
            client.setLastName(clientDto.getLastName());
            client.setEmail(clientDto.getEmail());
            client.setPhone(clientDto.getPhone());
            client.setAddress(clientDto.getAddress());
            client.setStatus(clientDto.getStatus());

            clientRepository.save(client);

            return "redirect:/clients";
        }

        // ======================
// DELETE CLIENT
// ======================
        @GetMapping("/delete/{id}")
        public String deleteClient(@PathVariable int id) {
            Optional<Client> clientOpt = clientRepository.findById(id);
            if (clientOpt.isPresent()) {
                clientRepository.delete(clientOpt.get());
            }
            // Redirect back to the clients list
            return "redirect:/clients";
        }

    }
