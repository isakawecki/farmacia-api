package org.example.farmaciaapisenai.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.example.farmaciaapisenai.dto.ItemVendaRequest;
import org.example.farmaciaapisenai.dto.VendaRequest;
import org.example.farmaciaapisenai.exception.RegraNegocioException;
import org.example.farmaciaapisenai.model.Cliente;
import org.example.farmaciaapisenai.model.Medicamento;
import org.example.farmaciaapisenai.model.Venda;
import org.example.farmaciaapisenai.repository.ClienteRepository;
import org.example.farmaciaapisenai.repository.MedicamentoRepository;
import org.example.farmaciaapisenai.repository.VendaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VendaServiceTest {

    @Mock
    private VendaRepository vendaRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private MedicamentoRepository medicamentoRepository;

    @InjectMocks
    private VendaService vendaService;

    @Test
    void deveRealizarVendaComSucessoEBaixarEstoque() {
        Cliente cliente = new Cliente();
        cliente.setId(1);
        cliente.setNome("Carlos");

        Medicamento med = new Medicamento();
        med.setId(10);
        med.setNome("Paracetamol 750mg");
        med.setPreco(new BigDecimal("15.00"));
        med.setQuantidadeEstoque(20);
        med.setDataValidade(LocalDate.now().plusMonths(6));
        med.setExigeReceita(false);

        VendaRequest request = new VendaRequest(1, null, List.of(new ItemVendaRequest(10, 3)));

        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(medicamentoRepository.findById(10)).thenReturn(Optional.of(med));
        when(vendaRepository.save(any(Venda.class))).thenAnswer(inv -> inv.getArgument(0));

        Venda venda = vendaService.realizarVenda(request);

        assertEquals(new BigDecimal("45.00"), venda.getValorTotal());
        assertEquals(17, med.getQuantidadeEstoque());
        verify(medicamentoRepository, times(1)).save(med);
        verify(vendaRepository, times(1)).save(any(Venda.class));
    }

    @Test
    void naoDeveVenderMedicamentoControladoSemCrm() {
        Cliente cliente = new Cliente();
        cliente.setId(1);

        Medicamento antibiotico = new Medicamento();
        antibiotico.setId(20);
        antibiotico.setNome("Amoxicilina 500mg");
        antibiotico.setPreco(new BigDecimal("35.00"));
        antibiotico.setQuantidadeEstoque(10);
        antibiotico.setDataValidade(LocalDate.now().plusMonths(6));
        antibiotico.setExigeReceita(true);

        VendaRequest request = new VendaRequest(1, null, List.of(new ItemVendaRequest(20, 1)));

        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(medicamentoRepository.findById(20)).thenReturn(Optional.of(antibiotico));

        assertThrows(RegraNegocioException.class, () -> vendaService.realizarVenda(request));
        verify(vendaRepository, never()).save(any());
    }

    @Test
    void naoDeveVenderQuandoEstoqueInsuficiente() {
        Cliente cliente = new Cliente();
        cliente.setId(1);

        Medicamento med = new Medicamento();
        med.setId(30);
        med.setNome("Ibuprofeno");
        med.setPreco(new BigDecimal("20.00"));
        med.setQuantidadeEstoque(2);
        med.setDataValidade(LocalDate.now().plusMonths(6));
        med.setExigeReceita(false);

        VendaRequest request = new VendaRequest(1, null, List.of(new ItemVendaRequest(30, 5)));

        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(medicamentoRepository.findById(30)).thenReturn(Optional.of(med));

        assertThrows(RegraNegocioException.class, () -> vendaService.realizarVenda(request));
        verify(vendaRepository, never()).save(any());
    }
}
