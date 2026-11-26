package org.example.farmaciaapisenai.service;

import java.time.LocalDate;
import java.util.List;
import org.example.farmaciaapisenai.exception.RecursoNaoEncontradoException;
import org.example.farmaciaapisenai.exception.RegraNegocioException;
import org.example.farmaciaapisenai.model.Medicamento;
import org.example.farmaciaapisenai.repository.MedicamentoRepository;
import org.springframework.stereotype.Service;

@Service
public class MedicamentoService {

    private final MedicamentoRepository repository;

    public MedicamentoService(MedicamentoRepository repository) {
        this.repository = repository;
    }

    public List<Medicamento> buscarTodos() {
        return repository.findAll();
    }

    public List<Medicamento> buscarPorNome(String nome) {
        return repository.findByNomeContainingIgnoreCase(nome);
    }

    public Medicamento buscarPorId(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Medicamento não encontrado com ID: " + id));
    }

    public Medicamento cadastrar(Medicamento medicamento) {
        if (medicamento.getDataValidade() != null && medicamento.getDataValidade().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("Não é permitido cadastrar medicamento com data de validade vencida.");
        }
        return repository.save(medicamento);
    }

    public Medicamento atualizar(Integer id, Medicamento dadosAtualizados) {
        Medicamento existente = buscarPorId(id);
        if (dadosAtualizados.getDataValidade() != null && dadosAtualizados.getDataValidade().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("Não é permitido atualizar medicamento com data de validade vencida.");
        }
        existente.setNome(dadosAtualizados.getNome());
        existente.setPrincipioAtivo(dadosAtualizados.getPrincipioAtivo());
        existente.setFabricante(dadosAtualizados.getFabricante());
        existente.setPreco(dadosAtualizados.getPreco());
        existente.setQuantidadeEstoque(dadosAtualizados.getQuantidadeEstoque());
        existente.setDataValidade(dadosAtualizados.getDataValidade());
        existente.setExigeReceita(dadosAtualizados.isExigeReceita());
        return repository.save(existente);
    }

    public void deletar(Integer id) {
        Medicamento existente = buscarPorId(id);
        repository.delete(existente);
    }
}
