package org.example.farmaciaapisenai.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.example.farmaciaapisenai.exception.RegraNegocioException;
import org.example.farmaciaapisenai.model.Medicamento;
import org.example.farmaciaapisenai.repository.MedicamentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MedicamentoServiceTest {

    @Mock
    private MedicamentoRepository repository;

    @InjectMocks
    private MedicamentoService service;

    @Test
    void deveCadastrarMedicamentoValido() {
        Medicamento med = new Medicamento();
        med.setNome("Dipirona 500mg");
        med.setPrincipioAtivo("Dipirona Monoidratada");
        med.setFabricante("Medley");
        med.setPreco(new BigDecimal("12.50"));
        med.setQuantidadeEstoque(50);
        med.setDataValidade(LocalDate.now().plusYears(1));

        when(repository.save(med)).thenReturn(med);

        Medicamento salvo = service.cadastrar(med);

        assertEquals("Dipirona 500mg", salvo.getNome());
        verify(repository, times(1)).save(med);
    }

    @Test
    void naoDeveCadastrarMedicamentoVencido() {
        Medicamento med = new Medicamento();
        med.setNome("Remédio Vencido");
        med.setDataValidade(LocalDate.now().minusDays(1));

        assertThrows(RegraNegocioException.class, () -> service.cadastrar(med));
        verify(repository, never()).save(any());
    }
}
