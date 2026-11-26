package org.example.farmaciaapisenai.service;

import java.util.List;
import org.example.farmaciaapisenai.exception.RecursoNaoEncontradoException;
import org.example.farmaciaapisenai.exception.RegraNegocioException;
import org.example.farmaciaapisenai.model.Cliente;
import org.example.farmaciaapisenai.repository.ClienteRepository;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<Cliente> buscarTodos() {
        return repository.findAll();
    }

    public Cliente buscarPorId(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado com ID: " + id));
    }

    public Cliente cadastrar(Cliente novoCliente) {
        if (repository.findByCpf(novoCliente.getCpf()).isPresent()) {
            throw new RegraNegocioException("Já existe um cliente cadastrado com o CPF: " + novoCliente.getCpf());
        }
        return repository.save(novoCliente);
    }

    public Cliente atualizar(Integer id, Cliente dadosAtualizados) {
        Cliente existente = buscarPorId(id);
        existente.setNome(dadosAtualizados.getNome());
        existente.setEmail(dadosAtualizados.getEmail());
        existente.setCpf(dadosAtualizados.getCpf());
        return repository.save(existente);
    }

    public void deletar(Integer id) {
        Cliente existente = buscarPorId(id);
        repository.delete(existente);
    }
}
