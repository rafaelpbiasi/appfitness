# AppFitness

App web de saúde para academia, alimentação e suplementação. A pessoa informa idade, peso, altura,
objetivo, preferências e alergias; o app sugere dieta e treino e acompanha o progresso com gráfico de
peso e resumo mensal.

> **Aviso:** dieta e treino são **sugestões** automáticas, não prescrições. Procure um nutricionista
> e um educador físico. O app mostra esse aviso em todas as telas de sugestão.

## Como rodar (Windows)

Precisa de Java 21 ou mais novo e Maven.

```powershell
mvn spring-boot:run
```

Abra http://localhost:8080 no navegador.

### Abrir no celular

1. Celular e PC na mesma rede Wi-Fi.
2. Descubra o IP do PC com `ipconfig` (linha "Endereço IPv4", ex.: `192.168.0.15`).
3. No celular, abra `http://192.168.0.15:8080`.
4. Se o Windows perguntar sobre o firewall, permita só em **Redes privadas**.

Para deixar acessível só no próprio PC: `$env:APP_HOST="127.0.0.1"; mvn spring-boot:run`.

### Testes

```powershell
mvn test
```

## Onde ficam os dados (LGPD)

Tudo fica num banco H2 em arquivo, na pasta `dados/` deste projeto, **só neste computador**.
A pasta está no `.gitignore` e nunca vai para o GitHub. Não há login nem servidor externo.
Para apagar tudo, pare o app e apague a pasta `dados/`.

A única chamada externa são as imagens dos exercícios, carregadas do GitHub do free-exercise-db
(nenhum dado pessoal vai junto).

## Arquitetura

Arquitetura hexagonal (portas e adaptadores) num monólito modular com Spring Boot 4 e Java 21.

```
br.com.appfitness
├── dominio/        regras puras em Java, sem Spring (fácil de testar e reaproveitar)
│   ├── perfil/     Perfil, objetivo, alergias, preferências
│   ├── calculo/    TMB (Mifflin-St Jeor), gasto diário, metas de macros, IMC, água
│   ├── alimento/   Alimento (composição por 100 g)
│   ├── dieta/      GeradorDieta, SugestaoSuplementos
│   ├── exercicio/  Exercicio, grupos musculares
│   ├── treino/     GeradorTreino (divisão por dias, séries e repetições por objetivo)
│   └── progresso/  registros de peso e treino, CalculadoraResumo (resumo mensal)
├── aplicacao/      casos de uso (serviços) e portas (interfaces de repositório e catálogo)
├── adaptador/
│   ├── persistencia/  H2 via JdbcClient
│   ├── catalogo/      leitura dos CSVs de alimentos e exercícios
│   └── web/           controllers Spring MVC + páginas Thymeleaf
└── config/         liga domínio e aplicação ao Spring
```

Por que assim: as regras de saúde ficam isoladas no domínio. Trocar o H2 local por um banco na nuvem,
ou trocar as páginas por uma API para um app de celular, mexe só nos adaptadores.

**Frontend:** páginas renderizadas no servidor (Thymeleaf) com CSS próprio, mobile-first
(menu embaixo no celular, em cima no computador). Não usa framework JavaScript; o gráfico de peso é
um SVG gerado no servidor, então funciona sem internet.

## Dados abertos e licenças

| Dado | Fonte | Licença / uso |
|------|-------|---------------|
| Alimentos | Tabela TACO, 4ª ed., NEPA/UNICAMP | Uso livre com citação da fonte. Os valores em `alimentos-taco.csv` foram digitados de forma aproximada: **confira com a planilha oficial antes de publicar**. |
| Exercícios (imagens) | [free-exercise-db](https://github.com/yuhonas/free-exercise-db) | Domínio público (Unlicense). |

Os catálogos estão em `src/main/resources/catalogo/` em CSV: para adicionar um alimento ou exercício,
é só incluir uma linha.

## Fases

1. **Feito:** cadastro, cálculo, dieta, treino, peso com gráfico e resumo mensal.
2. Foto da comida com o plano gratuito do Gemini (precisa de chave de API; confirmar limites e
   termos de uso de dados antes).
3. Decidir entre PWA e App Store, e se os dados vão para a nuvem.
