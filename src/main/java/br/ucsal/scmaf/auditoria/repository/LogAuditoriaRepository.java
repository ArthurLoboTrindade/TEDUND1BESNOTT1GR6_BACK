package br.ucsal.scmaf.auditoria.repository;

import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.domain.LogAuditoria;
import br.ucsal.scmaf.auditoria.dto.FiltroAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface LogAuditoriaRepository
        extends JpaRepository<LogAuditoria, Long> {

    default Page<LogAuditoria> buscarPorFiltro(
            FiltroAuditoria filtro,
            Pageable pageable) {

        LocalDateTime inicio = filtro.inicio() != null
                ? filtro.inicio().atStartOfDay()
                : LocalDateTime.of(1970, 1, 1, 0, 0);

        LocalDateTime fim = filtro.fim() != null
                ? filtro.fim().plusDays(1).atStartOfDay()
                : LocalDateTime.of(9999, 12, 31, 0, 0);

        return buscar(
                inicio,
                fim,
                filtro.usuarioId(),
                filtro.entidade(),
                filtro.acao(),
                pageable
        );
    }

    @Query("""
            SELECT l
            FROM LogAuditoria l
            WHERE l.dataHora >= :inicio
              AND l.dataHora < :fim
              AND (:usuarioId IS NULL OR l.usuarioId = :usuarioId)
              AND (:entidade IS NULL OR l.entidade = :entidade)
              AND (:acao IS NULL OR l.acao = :acao)
            ORDER BY l.dataHora DESC
            """)
    Page<LogAuditoria> buscar(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("usuarioId") Long usuarioId,
            @Param("entidade") String entidade,
            @Param("acao") AcaoAuditoria acao,
            Pageable pageable
    );
}