package br.com.baozistore.controller;

import br.com.baozistore.model.Cliente;
import br.com.baozistore.repository.ClienteRepository;
import br.com.baozistore.repository.PedidoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Endpoints REST da entidade Cliente: /clientes
 */
@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;

    public ClienteController(ClienteRepository clienteRepository, PedidoRepository pedidoRepository) {
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
    }

    // POST /clientes - cadastra um novo cliente
    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Cliente cliente) {
        String erro = validar(cliente);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro));
        }
        cliente.setId(null);
        if (cliente.getClienteDesde() == null) {
            cliente.setClienteDesde(LocalDate.now());
        }
        Cliente salvo = clienteRepository.save(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    // GET /clientes - lista todos os clientes
    @GetMapping
    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    // GET /clientes/{id} - consulta um cliente pelo id
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        Optional<Cliente> cliente = clienteRepository.findById(id);
        if (cliente.isEmpty()) {
            return naoEncontrado(id);
        }
        return ResponseEntity.ok(cliente.get());
    }

    // PUT /clientes/{id} - atualiza os dados de um cliente
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Cliente dados) {
        Optional<Cliente> existente = clienteRepository.findById(id);
        if (existente.isEmpty()) {
            return naoEncontrado(id);
        }
        String erro = validar(dados);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro));
        }
        Cliente cliente = existente.get();
        cliente.setNome(dados.getNome());
        if (dados.getClienteDesde() != null) {
            cliente.setClienteDesde(dados.getClienteDesde());
        }
        return ResponseEntity.ok(clienteRepository.save(cliente));
    }

    // DELETE /clientes/{id} - exclui um cliente
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!clienteRepository.existsById(id)) {
            return naoEncontrado(id);
        }
        if (pedidoRepository.existsByClienteId(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "erro", "O cliente " + id + " possui pedidos registrados. Exclua os pedidos antes do cliente."));
        }
        clienteRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("mensagem", "Cliente " + id + " excluído com sucesso."));
    }

    private String validar(Cliente cliente) {
        if (cliente.getNome() == null || cliente.getNome().isBlank()) {
            return "O nome do cliente é obrigatório.";
        }
        return null;
    }

    private ResponseEntity<?> naoEncontrado(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Cliente com id " + id + " não encontrado."));
    }
}
