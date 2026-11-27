# Rota Segura - Locadora de Veículos (TP2)

Sistema de locação de veículos em Java com **interface gráfica Swing** e **banco de dados SQLite acessado por DAO**.
Evolução do TP1 (herança, polimorfismo, generics, exceções).

## Requisitos
- **JDK 17+** (`javac -version`)
- **Driver JDBC do SQLite** em `lib/`: [sqlite-jdbc-3.41.2.2.jar](https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.41.2.2/sqlite-jdbc-3.41.2.2.jar)

Não precisa instalar servidor: o banco é o arquivo `dados/rotasegura.db`, criado e populado na primeira execução
(`sql/schema.sql` + `sql/dados_iniciais.sql`). Para recomeçar do zero, apague a pasta `dados/`.

## Como executar (a partir da pasta do projeto)
```
./executar.sh          # Linux / macOS
executar.bat           # Windows
```
Ou manualmente:
```
mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp "out:sql:lib/*" rotasegura.Main        # Windows: troque ":" por ";" e "/" por "\"
```

## Funcionalidades
- **Locações:** nova locação (só veículos disponíveis), devolução com resumo recalculado ao vivo, alterar devolução
  prevista, cancelar contrato, ver/imprimir contrato e comprovante.
- **Clientes e Veículos (Popular, Sedan, SUV):** cadastrar, editar, excluir, listar. Veículos: enviar/concluir manutenção.
- **Relatório:** faturamento por categoria e situação da frota.
- **Devolução polimórfica:** seguro e multa vêm de `Veiculo.calcularSeguro/calcularMultaAtraso`, que cada categoria define.
- **Erros tratados:** dados inválidos viram caixas de diálogo e o formulário continua aberto; o programa não fecha.

## Arquitetura em camadas
```
gui/        Visão: Swing. Não tem SQL nem regra de negócio.
servico/    LocadoraService: casos de uso; cada operação roda em UMA transação.
modelo/     Cliente, Veiculo (abstrata) + Popular/Sedan/SUV, Locacao.
dao/        Interfaces: DAO<T,ID> genérico, ClienteDAO, VeiculoDAO, LocacaoDAO, Banco.
dao/jdbc/   Implementação JDBC/SQLite. Todo o SQL fica aqui.
util/ excecoes/ relatorio/    Validações, exceções de domínio, documentos imprimíveis.
sql/        schema.sql e dados_iniciais.sql
```
Dependências: `gui -> servico -> modelo + dao`; `dao/jdbc` implementa `dao`.

## Banco de dados
`cliente (cpf PK, ...)`, `veiculo (placa PK, categoria, modelo, ano, quilometragem, status)`,
`locacao (id PK, cpf_cliente FK, placa_veiculo FK, datas, km, valores, status)`.
- A hierarquia de veículos fica em **uma tabela**; a coluna `categoria` define a subclasse ao ler.
- Um índice único parcial impede dois contratos abertos para o mesmo veículo.
- Chaves estrangeiras impedem excluir cliente ou veículo que já tenha locações.

## Transações
`Banco.transacao(...)` abre a conexão, executa as operações e faz `commit`; se qualquer coisa falhar, faz `rollback`.
Por isso abrir ou encerrar uma locação grava o contrato **e** troca o status do veículo (DISPONIVEL <-> ALUGADO)
juntos: ou as duas mudanças acontecem, ou nenhuma.
