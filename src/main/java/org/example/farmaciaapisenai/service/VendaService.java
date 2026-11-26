package org.example.farmaciaapisenai.service;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.example.farmaciaapisenai.dto.ItemVendaRequest;
import org.example.farmaciaapisenai.dto.VendaRequest;
import org.example.farmaciaapisenai.exception.RecursoNaoEncontradoException;
import org.example.farmaciaapisenai.exception.RegraNegocioException;
import org.example.farmaciaapisenai.model.Cliente;
import org.example.farmaciaapisenai.model.ItemVenda;
import org.example.farmaciaapisenai.model.Medicamento;
import org.example.farmaciaapisenai.model.Venda;
import org.example.farmaciaapisenai.repository.ClienteRepository;
import org.example.farmaciaapisenai.repository.MedicamentoRepository;
import org.example.farmaciaapisenai.repository.VendaRepository;
import org.springframework.stereotype.Service;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ClienteRepository clienteRepository;
    private final MedicamentoRepository medicamentoRepository;

    public VendaService(
        VendaRepository vendaRepository,
        ClienteRepository clienteRepository,
        MedicamentoRepository medicamentoRepository
    ) {
        this.vendaRepository = vendaRepository;
        this.clienteRepository = clienteRepository;
        this.medicamentoRepository = medicamentoRepository;
    }

    public List<Venda> listarTodas() {
        return vendaRepository.findAll();
    }

    public Venda buscarPorId(Integer id) {
        return vendaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Venda não encontrada com ID: " + id));
    }

    public List<Venda> buscarPorCliente(Integer clienteId) {
        return vendaRepository.findByClienteId(clienteId);
    }

    @Transactional
    public Venda realizarVenda(VendaRequest request) {
        Cliente cliente = clienteRepository.findById(request.clienteId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado com ID: " + request.clienteId()));

        Venda venda = new Venda();
        venda.setCliente(cliente);
        venda.setDataHora(LocalDateTime.now());
        venda.setCrmMedico(request.crmMedico());

        BigDecimal total = BigDecimal.ZERO;

        for (ItemVendaRequest itemReq : request.itens()) {
            Medicamento med = medicamentoRepository.findById(itemReq.medicamentoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                    "Medicamento não encontrado com ID: " + itemReq.medicamentoId()));

            // Regra 1: Verificar validade
            if (med.getDataValidade().isBefore(LocalDate.now())) {
                throw new RegraNegocioException(
                    "O medicamento '" + med.getNome() + "' está vencido (validade: " + med.getDataValidade() + ").");
            }

            // Regra 2: Verificar exigência de receita médica (CRM)
            if (med.isExigeReceita() && (request.crmMedico() == null || request.crmMedico().isBlank())) {
                throw new RegraNegocioException(
                    "O medicamento '" + med.getNome() + "' exige prescrição médica. Informe o CRM do médico.");
            }

            // Regra 3: Verificar disponibilidade em estoque
            if (med.getQuantidadeEstoque() < itemReq.quantidade()) {
                throw new RegraNegocioException(
                    "Estoque insuficiente para o medicamento '" + med.getNome() +
                    "'. Disponível: " + med.getQuantidadeEstoque() + ", Solicitado: " + itemReq.quantidade());
            }

            // Baixa no estoque
            med.setQuantidadeEstoque(med.getQuantidadeEstoque() - itemReq.quantidade());
            medicamentoRepository.save(med);

            // Montar item da venda
            ItemVenda itemVenda = new ItemVenda();
            itemVenda.setMedicamento(med);
            itemVenda.setQuantidade(itemReq.quantidade());
            itemVenda.setPrecoUnitario(med.getPreco());
            BigDecimal subtotal = med.getPreco().multiply(BigDecimal.valueOf(itemReq.quantidade()));
            itemVenda.setSubtotal(subtotal);

            venda.adicionarItem(itemVenda);
            total = total.add(subtotal);
        }

        venda.setValorTotal(total);
        return vendaRepository.save(venda);
    }
}
