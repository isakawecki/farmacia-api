package org.example.farmaciaapisenai.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.example.farmaciaapisenai.exception.RecursoNaoEncontradoException;
import org.example.farmaciaapisenai.exception.RegraNegocioException;
import org.example.farmaciaapisenai.model.Cliente;
import org.example.farmaciaapisenai.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @InjectMocks
    private ClienteService service;

    @Test
    void deveBuscarClientePorIdComSucesso() {
        Cliente cliente = new Cliente();
        cliente.setId(1);
        cliente.setNome("Maria Silva");
        cliente.setCpf("12345678901");
        cliente.setEmail("maria@email.com");

        when(repository.findById(1)).thenReturn(Optional.of(cliente));

        Cliente resultado = service.buscarPorId(1);

        assertEquals("Maria Silva", resultado.getNome());
        assertEquals("12345678901", resultado.getCpf());
    }

    @Test
    void deveLancarExcecaoQuandoClienteNaoEncontrado() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99));
    }

    @Test
    void deveCadastrarClienteComSucesso() {
        Cliente cliente = new Cliente();
        cliente.setNome("João Souza");
        cliente.setCpf("98765432100");
        cliente.setEmail("joao@email.com");

        when(repository.findByCpf("98765432100")).thenReturn(Optional.empty());
        when(repository.save(cliente)).thenReturn(cliente);

        Cliente salvo = service.cadastrar(cliente);

        assertEquals("João Souza", salvo.getNome());
        verify(repository, times(1)).save(cliente);
    }

    @Test
    void naoDeveCadastrarClienteComCpfDuplicado() {
        Cliente cliente = new Cliente();
        cliente.setNome("João Souza");
        cliente.setCpf("98765432100");

        when(repository.findByCpf("98765432100")).thenReturn(Optional.of(cliente));

        assertThrows(RegraNegocioException.class, () -> service.cadastrar(cliente));
        verify(repository, never()).save(any());
    }
}
