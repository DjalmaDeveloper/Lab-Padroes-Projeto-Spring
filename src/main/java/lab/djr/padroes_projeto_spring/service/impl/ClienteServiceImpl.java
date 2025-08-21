package lab.djr.padroes_projeto_spring.service.impl;

import lab.djr.padroes_projeto_spring.model.Cliente;
import lab.djr.padroes_projeto_spring.model.ClienteRepository;
import lab.djr.padroes_projeto_spring.model.Endereco;
import lab.djr.padroes_projeto_spring.model.EnderecoRepository;
import lab.djr.padroes_projeto_spring.service.ClienteService;
import lab.djr.padroes_projeto_spring.service.ViaCepService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Implementação da <b>Strategy</b> {@link lab.djr.padroes_projeto_spring.service.ClienteService}, a qual pode ser
 * injetada pelo Spring (via {@link org.springframework.beans.factory.annotation.Autowired}). Com isso, como essa classe é um
 * {@link java.security.Provider.Service}, ela será tratada como um <b>Singleton</b>.
 *
 * @author DjalmaDeveloper
 */
@Service
public class ClienteServiceImpl implements ClienteService {

    // Singleton: Injetar os componentes do Spring com @Autowired.
    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private EnderecoRepository enderecoRepository;
    @Autowired
    private ViaCepService viaCepService;

    // Strategy: Implementar os métodos definidos na interface.
    // Facade: Abstrair integrações com subsistemas, provendo uma interface simples.

    @Override
    public Iterable<Cliente> buscarTodos() {
        return clienteRepository.findAll();
    }

    @Override
    public Cliente buscarPorId(Long id) {
        // Buscar Cliente por ID.
        Optional<Cliente> cliente = clienteRepository.findById(id);
        return cliente.get();
    }

    @Override
    public void inserir(Cliente cliente) {
        salvarClientePorCep(cliente);
    }

    private void salvarClientePorCep(Cliente cliente) {
        // Verificar se o Endereco do Cliente já existe (pelo CEP).
        String cep = cliente.getEndereco().getCep();
        Endereco endereco = enderecoRepository.findById(cep).orElseGet(() -> {
            // Caso não exista, integrar com o ViaCEP e persistir o retorno.
            Endereco novoEndereco = viaCepService.consultarCep(cep);
            enderecoRepository.save(novoEndereco);
            return novoEndereco;
        });
        cliente.setEndereco(endereco);
        // Inserir Cliente, vinculando o Endereco (novo ou existente).
        clienteRepository.save(cliente);
    }

    @Override
    public void atualizar(Long id, Cliente cliente) {
        // Buscar Cliente por ID, caso exista:
        Optional<Cliente> clienteBd = clienteRepository.findById(id);
        if (clienteBd.isPresent()){
            // Verificar se o Endereco do Cliente já existe (pelo CEP).
            // Caso não exista, integrar com o ViaCEP e persistir o retorno.
            // Alterar Cliente, vinculando o Endereco (novo ou existente).
            salvarClientePorCep(cliente);
        }

    }

    @Override
    public void deletar(Long id) {
        // Deletar Cliente por ID.
        clienteRepository.deleteById(id);
    }
}
