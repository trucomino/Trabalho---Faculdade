package br.com.baozistore.repository;

import br.com.baozistore.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Usados para impedir a exclusao de clientes e produtos que possuem pedidos
    boolean existsByClienteId(Long clienteId);

    boolean existsByProdutoId(Long produtoId);
}
