package br.com.baozistore.controller;

import br.com.baozistore.model.Pedido;
import br.com.baozistore.model.Produto;
import br.com.baozistore.repository.ClienteRepository;
import br.com.baozistore.repository.PedidoRepository;
import br.com.baozistore.repository.ProdutoRepository;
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

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Endpoints REST da entidade Pedido: /pedidos
 * Antes de salvar, o pedido e validado: o cliente e o produto precisam
 * existir, o produto precisa estar em estoque e a quantidade deve ser maior que zero.
 */
@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoController(PedidoRepository pedidoRepository,
                            ClienteRepository clienteRepository,
                            ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    // POST /pedidos - registra um novo pedido
    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Pedido pedido) {
        String erro = validar(pedido);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro));
        }
        pedido.setId(null);
        Pedido salvo = pedidoRepository.save(pedido);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    // GET /pedidos - lista todos os pedidos
    @GetMapping
    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    // GET /pedidos/{id} - consulta um pedido pelo id
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        Optional<Pedido> pedido = pedidoRepository.findById(id);
        if (pedido.isEmpty()) {
            return naoEncontrado(id);
        }
        return ResponseEntity.ok(pedido.get());
    }

    // PUT /pedidos/{id} - atualiza um pedido
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Pedido dados) {
        Optional<Pedido> existente = pedidoRepository.findById(id);
        if (existente.isEmpty()) {
            return naoEncontrado(id);
        }
        String erro = validar(dados);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro));
        }
        Pedido pedido = existente.get();
        pedido.setClienteId(dados.getClienteId());
        pedido.setProdutoId(dados.getProdutoId());
        pedido.setQuantidade(dados.getQuantidade());
        return ResponseEntity.ok(pedidoRepository.save(pedido));
    }

    // DELETE /pedidos/{id} - exclui um pedido
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!pedidoRepository.existsById(id)) {
            return naoEncontrado(id);
        }
        pedidoRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("mensagem", "Pedido " + id + " excluído com sucesso."));
    }

    private String validar(Pedido pedido) {
        if (pedido.getClienteId() == null) {
            return "O clienteId é obrigatório.";
        }
        if (!clienteRepository.existsById(pedido.getClienteId())) {
            return "Cliente com id " + pedido.getClienteId() + " não existe.";
        }
        if (pedido.getProdutoId() == null) {
            return "O produtoId é obrigatório.";
        }
        Optional<Produto> produto = produtoRepository.findById(pedido.getProdutoId());
        if (produto.isEmpty()) {
            return "Produto com id " + pedido.getProdutoId() + " não existe.";
        }
        if (!Boolean.TRUE.equals(produto.get().getEstoque())) {
            return "O produto " + produto.get().getNome() + " está sem estoque.";
        }
        if (pedido.getQuantidade() == null || pedido.getQuantidade() <= 0) {
            return "A quantidade deve ser maior que zero.";
        }
        return null;
    }

    private ResponseEntity<?> naoEncontrado(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Pedido com id " + id + " não encontrado."));
    }
}
