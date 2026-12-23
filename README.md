# 📚 Gestão de Estudos

API REST com tela web para definir metas de estudo, registrar sessões e acompanhar o progresso.

## Problemas resolvidos

| Problema | Solução |
|---|---|
| Não saber quanto falta para concluir uma meta | Percentual calculado a partir das sessões |
| Perder prazos sem perceber | Situação: em andamento, concluída ou atrasada |
| Não saber onde o tempo foi gasto | Minutos por matéria, total e últimos 7 dias |
| Registros inválidos distorcendo os números | Validação de todos os dados de entrada |

## Tecnologias

Java 21, Spring Boot 4 (Web MVC, Data JPA, Validation, Security), banco H2, Maven e JUnit 5. Tela web em HTML, CSS e JavaScript.

## Segurança

- Cadastro de vários usuários, com senhas guardadas como hash BCrypt.
- Autenticação HTTP Basic; cada usuário só acessa as próprias metas.
- O servidor aceita conexões apenas da própria máquina.
- Limites de tamanho e valor nas entradas.
- Acesso ao banco via JPA, sem montar SQL com texto do usuário.

Limitações: não há HTTPS nem limite de tentativas de login. Não publique na internet sem isso.

## Como rodar

Requer JDK 21 e Maven.

    mvn test
    mvn spring-boot:run

Com o sistema ligado, abra http://localhost:8080 e crie sua conta.

## Endpoints

| Método | Rota | Função |
|---|---|---|
| POST | /api/metas | Criar meta |
| GET | /api/metas | Ver progresso |
| PUT | /api/metas/{id} | Editar meta |
| DELETE | /api/metas/{id} | Excluir meta |
| POST | /api/usuarios | Criar conta |
| POST | /api/metas/{id}/sessoes | Registrar sessão |
| GET | /api/estatisticas | Ver estatísticas |

Exemplo (bash):

    curl -u SEU_USUARIO:SUA_SENHA -X POST localhost:8080/api/metas \
      -H "Content-Type: application/json" \
      -d '{"materia":"Java","minutosAlvo":600,"prazo":"2027-01-31"}'

## Demonstração

### Tela web

![Tela com metas, progresso e estatísticas](docs/tela.png)

### Resposta da API

![Estatísticas retornadas pela API](docs/estatisticas.png)

## Próximos passos

- Editar e excluir sessões
- Testes de integração
- Melhorar a tela web
