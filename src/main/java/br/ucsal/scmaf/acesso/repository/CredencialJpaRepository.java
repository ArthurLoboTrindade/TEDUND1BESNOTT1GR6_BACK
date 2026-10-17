package br.ucsal.scmaf.acesso.repository;

import br.ucsal.scmaf.acesso.domain.Fiscal;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class CredencialJpaRepository implements CredencialRepository {

    private final UsuarioRepository usuarios;
    private final FiscalRepository fiscais;

    public CredencialJpaRepository(UsuarioRepository usuarios, FiscalRepository fiscais) {
        this.usuarios = usuarios;
        this.fiscais = fiscais;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CredencialUsuario> buscarPorLogin(String login) {
        return usuarios.findByLogin(login).map(usuario -> {
            boolean fiscalAtivo = fiscais.findByUsuarioId(usuario.getId())
                    .map(Fiscal::estaAtiva)
                    .orElse(true);
            Set<String> perfis = usuario.getPerfis().stream()
                    .map(Enum::name)
                    .collect(Collectors.toSet());
            return new CredencialUsuario(
                    usuario.getId(),
                    usuario.getLogin(),
                    usuario.getSenhaHash(),
                    usuario.getNome(),
                    usuario.estaAtiva() && fiscalAtivo,
                    perfis);
        });
    }
}
