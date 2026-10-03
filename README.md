# SCMAF — Back-end

Sistema de Controle e Monitoramento de Areas Florestais.
Java 21 + Spring Boot 3 + PostgreSQL 16.

## Antes de tudo: clone os dois repositorios lado a lado

O `docker-compose.yml` constroi a imagem do front a partir do repositorio irmao.
Os nomes das pastas precisam ser exatamente estes:

```
~/projetos/scmaf/
├── TEDUND1BESNOTT1GR6_BACK/      <- docker compose up roda aqui
└── TEDUND1BESNOTT1GR6_FRONT/
```

```bash
mkdir -p ~/projetos/scmaf && cd ~/projetos/scmaf
git clone <url-do-back> TEDUND1BESNOTT1GR6_BACK
git clone <url-do-front> TEDUND1BESNOTT1GR6_FRONT
```

## Subir o ambiente

```bash
cd TEDUND1BESNOTT1GR6_BACK
cp .env.example .env        # preencha a senha do banco
docker compose up -d
```

Aplicacao em <http://localhost>. A API fica atras do proxy, em `/api`.

## Arquitetura de rede

| Rede | Quem esta nela | Internet |
| --- | --- | --- |
| `publica` | front | sim |
| `interna` | front, back | nao |
| `dados` | back, db | nao |

Somente o container `front` publica porta. O back usa `expose`, visivel apenas
dentro da rede interna. O banco esta numa terceira rede, inalcancavel ate pelo front.

## Desenvolvimento sem Docker

```bash
./mvnw spring-boot:run
```

Exige um PostgreSQL local e as variaveis de ambiente do `.env.example`.
