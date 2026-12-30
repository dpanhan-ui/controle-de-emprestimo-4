# Dados

## Banco

O projeto usa Microsoft Access em `Empr.mdb`, configurado por ADO:

```text
Provider=Microsoft.Jet.OLEDB.4.0
Data Source=Empr.mdb
```

O arquivo não está versionado, conforme `.gitignore`. A distribuição ou execução deve possuir uma cópia válida do banco.

A aplicação Java guarda por usuário o caminho do arquivo MDB selecionado. Antes de salvar uma nova configuração, verifica que o arquivo pode ser aberto via UCanAccess e contém a tabela `Empresta` e os campos listados abaixo. A verificação não cria nem altera o esquema do banco.

## Tabela principal: Empresta

Os campos abaixo são inferidos diretamente das consultas e componentes do código:

| Campo | Uso observado |
|---|---|
| `Id` | Identificador usado em seleção, atualização e exclusão |
| `Aparelho` | Tipo ou descrição do equipamento |
| `Cidade` | Cidade do beneficiário |
| `DataEmprestimo` | Data do empréstimo |
| `Endereco` | Endereço do beneficiário |
| `Nome` | Nome do beneficiário |
| `RG` | Documento do Responsável (mapeamento de domínio definido pela especificação Java) |
| `Telefone` | Telefone do beneficiário |
| `Responsavel` | Nome do responsável |
| `TelefoneResponsavel` | Telefone do responsável |

O esquema completo, tipos, índices, chave primária e restrições não estão presentes em scripts versionados.

## Operações

### Inserção

`Cadastro.pas` executa `INSERT INTO Empresta (...) VALUES (...)`.

### Consulta

- Lista: `SELECT Id, Nome FROM Empresta ORDER BY Nome, Id`
- Registro: `SELECT * FROM Empresta WHERE Id = ...`
- Estatística: `SELECT Aparelho, Count(Aparelho) ... GROUP BY Aparelho`
- Relatório: `SELECT * FROM Empresta`, com filtro opcional por IDs e ordenação.

A consulta Java do relatório usa parâmetros JDBC para os IDs selecionados e ordena pelos campos existentes. Uma seleção vazia não gera filtro e inclui todos os registros; o fluxo é somente leitura.

### Atualização

`EditForm.pas` executa `UPDATE Empresta SET ... WHERE Id = ...`.

### Exclusão

`EditForm.pas` executa `DELETE FROM Empresta WHERE Id = ...`.

## Datas

A interface armazena a data digitada em texto e converte com `StrToDateTime`. O formato usado em SQL é `yyyy-mm-dd` dentro de delimitadores `#`, conforme sintaxe esperada pelo Jet/Access.

Exemplo observado:

```sql
DataEmprestimo=#2026-12-30#
```

## Possíveis riscos

- O projeto não usa consultas parametrizadas para cadastro e alteração.
- Não há backup automático.
- Não há migration ou seed para recriar o banco.
- Dados pessoais ficam no arquivo MDB local.
- Concorrência e integridade são controladas pelo Jet/Access e pelas telas.
