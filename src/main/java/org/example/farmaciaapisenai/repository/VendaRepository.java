package org.example.farmaciaapisenai.repository;

import java.util.List;
import org.example.farmaciaapisenai.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VendaRepository extends JpaRepository<Venda, Integer> {
    List<Venda> findByClienteId(Integer clienteId);
}
