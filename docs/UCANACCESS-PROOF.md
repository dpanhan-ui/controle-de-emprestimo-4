# Prova UCanAccess

Prova técnica isolada da issue #3: acesso JDBC ao MDB local com Java 25. Não é a aplicação Java nem inicia a migração dos fluxos.

## Executar

Coloque o `Empr.mdb` local ignorado na raiz do projeto, feche o Delphi e execute:

```sh
./gradlew proveMdb
```

O task `prepareMdbCopy` sempre sobrescreve `build/proof/Empr-proof-copy.mdb` com uma cópia fresca do arquivo local. A conexão JDBC valida também o nome específico da cópia e recusa outros nomes. O teste automatizado executa a mesma prova:

```sh
./gradlew test
```

São necessários JDK 25 e acesso ao Maven Central na primeira execução. Nenhum MDB ou registro é incluído no Git. A saída mostra apenas nomes/tipos de colunas, índices e contagens; não imprime valores de registros. Não execute com o Delphi gravando no mesmo arquivo.

## Resultado

Verificado em 30/12/2026, Linux x86_64, Temurin Java 25.0.5.1 e Gradle Wrapper 9.1.0, usando a cópia descartável do MDB local:

- UCanAccess 5.1.3 abriu e leu a tabela `Empresta`.
- Inseriu e consultou uma linha sintética com data e texto contendo acento/apóstrofo; atualizou-a, fechou/reabriu a conexão, confirmou a linha atualizada e a removeu.
- Após a remoção, a contagem de linhas permaneceu em 440 e o resumo SHA-256 em memória das linhas da tabela permaneceu igual. Colunas, tipos, tamanhos, nulabilidade, chave primária e índices permaneceram iguais após reabrir o arquivo.
- Resultado da prova: aprovado para leitura/escrita básica com este arquivo e Java 25. Isso não aprova a migração funcional, o empacotamento Windows ou cenários de concorrência. A migração deve continuar condicionada aos gates do plano.

Esquema observado: `id INTEGER(32) NOT NULL AUTOINCREMENT PRIMARY KEY`; `Aparelho VARCHAR(25)`, `Nome VARCHAR(50)`, `Endereco VARCHAR(40)`, `Cidade VARCHAR(17)`, `RG VARCHAR(20)`, `Telefone VARCHAR(20)`, `Responsavel VARCHAR(50)` e `TelefoneResponsavel VARCHAR(20)` são anuláveis; `DataEmprestimo TIMESTAMP(26)` é anulável. Índices reportados: `EMPRESTA_ID` e chave única `SYS_PK_10369` em `id`.

O task imprime o inventário de esquema no momento da execução; o resumo dos registros é comparado apenas em memória. Não se versionam valores, hashes dos dados, conteúdo do MDB ou uma cópia do banco.
