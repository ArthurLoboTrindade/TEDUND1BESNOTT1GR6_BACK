package br.ucsal.scmaf.acesso.domain;

import br.ucsal.scmaf.core.domain.Contato;
import br.ucsal.scmaf.core.domain.EntidadeBase;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import jakarta.persistence.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Entity
@Table(name = "usuario")
public class Usuario extends EntidadeBase {

    @Column(nullable = false, length = 120, unique = true)
    private String login;

    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;

    @Column(nullable = false, length = 150)
    private String nome;

    @Embedded
    private Contato contato;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_perfil", joinColumns = @JoinColumn(name = "usuario_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "perfil", nullable = false, length = 20)
    private Set<Perfil> perfis = new HashSet<>();

    protected Usuario() {
    }

    public Usuario(String login, String senhaHash, String nome, Contato contato, Set<Perfil> perfis) {
        this.login = login == null ? null : login.trim();
        this.senhaHash = senhaHash;
        this.nome = nome;
        this.contato = contato;
        this.perfis = new HashSet<>(perfis);
    }

    public String getLogin() {
        return login;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public String getNome() {
        return nome;
    }

    public Contato getContato() {
        return contato;
    }

    public Set<Perfil> getPerfis() {
        return Collections.unmodifiableSet(perfis);
    }

    public void alterarSenha(String novoHash) {
        if (novoHash == null || novoHash.isBlank()) {
            throw new RegraNegocioException("A nova senha nao pode ficar em branco.");
        }
        this.senhaHash = novoHash;
    }

    /** Edição: O login nao muda (e a credencial); o e-mail de contato acompanha o login. */
    public void alterarDados(String nome, String telefone) {
        this.nome = nome;
        this.contato = new Contato(login, telefone);
    }

    /** atribuir e revogar **/
    public void definirPerfis(Set<Perfil> novos) {
        if (novos == null || novos.isEmpty()) {
            throw new RegraNegocioException("O usuario precisa de ao menos um perfil.");
        }
        this.perfis.clear();
        this.perfis.addAll(novos);
    }

    @Override
    public void inativar(String motivo) {
        if (!estaAtiva()) {
            throw new RegraNegocioException("Usuario ja esta inativo.");
        }
        definirStatus(StatusCadastro.INATIVO);
    }

    @Override
    public boolean podeSerExcluida() {
        return false;
    }

    @Override
    public Map<String, Object> estadoAtual() {
        Map<String, Object> estado = super.estadoAtual();
        estado.put("login", login);
        estado.put("nome", nome);
        estado.put("email", contato == null ? null : contato.getEmail());
        estado.put("telefone", contato == null ? null : contato.getTelefone());
        estado.put("perfis", perfis.stream().map(Enum::name).sorted().toList());
        return estado;
    }
}
