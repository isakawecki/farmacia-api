package org.example.farmaciaapisenai.repository;

import java.util.List;
import org.example.farmaciaapisenai.model.Medicamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MedicamentoRepository extends JpaRepository<Medicamento, Integer> {
    List<Medicamento> findByNomeContainingIgnoreCase(String nome);
}
