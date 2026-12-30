# Arquitetura

## Fundação Java desktop

A aplicação Java 25 inicia `dpanhan.desktop.DesktopApplication`, configura o look-and-feel do sistema e cria a janela Swing na Event Dispatch Thread. A configuração do caminho do MDB é por usuário; a validação JDBC roda em `SwingWorker`, abre e fecha o arquivo selecionado e exige a tabela `Empresta` com os campos observados. O caminho só é salvo após validação bem-sucedida.

```mermaid
flowchart TD
    U[Usuário] --> W[Janela Swing]
    W --> P[Preferências por usuário]
    W --> V[Validador MDB em segundo plano]
    V --> D[UCanAccess JDBC]
    D --> M[(MDB existente selecionado)]
```

Os itens de navegação de empréstimos e relatórios permanecem desabilitados até que seus fluxos sejam implementados. A validação não cria, copia, move ou migra o banco.

## Estilo

Sistema desktop monolítico em três responsabilidades práticas:

1. Interface VCL em formulários Delphi.
2. Acesso direto ao Microsoft Access por ADO.
3. Geração de estatísticas e relatórios em formulários QuickReport/Rave.

Não há camadas de serviços, repositórios ou DTOs; os formulários executam operações de banco diretamente.

```mermaid
flowchart TD
    U[Usuário] --> M[FormMain]
    M --> C[FormCadastro]
    M --> E[FormEdit]
    M --> R[FormRelatorio]
    R --> V[FormVisRelatorio]
    C --> ADO[TADOConnection]
    E --> ADO
    R --> ADO
    ADO --> MDB[(Empr.mdb)]
```

## Inicialização

`LionsEmpr.dpr` inicializa a aplicação VCL e cria todas as cinco unidades de formulário:

- `TFormMain`
- `TFormCadastro`
- `TFormEdit`
- `TFormRelatorio`
- `TFormVisRelatorio`

Os formulários secundários são exibidos como janelas modais a partir de `TFormMain`.

## Formulários

### FormMain

É a tela principal e possui o componente `ADOConnection1`. Os demais formulários referenciam essa conexão pelo nome `FormMain.ADOConnection1`.

Funções principais:

- Abrir cadastro.
- Abrir alteração/remoção.
- Abrir estatísticas e relatórios.
- Encerrar a aplicação.

### FormCadastro

Responsável pelo registro de um empréstimo. Valida a data com `StrToDateTime`, monta SQL `INSERT` e executa com `TADOCommand`.

Também oferece limpeza dos campos e confirmação ao sair caso existam dados não gravados.

### FormEdit

Carrega registros ordenados por nome e ID em uma `TListBox`. Ao selecionar um item, consulta o registro completo por ID.

Permite:

- Atualizar campos por SQL `UPDATE`.
- Excluir o registro por SQL `DELETE`.
- Recarregar a lista após cada operação.

### FormRelatorio

Calcula uma estatística agregada por aparelho e monta uma lista de registros para seleção. Permite ordenar por nome, aparelho ou data e filtrar por IDs selecionados.

### FormVisRelatorio

Contém o `TQuickRep` usado para imprimir ou visualizar os dados selecionados.

## Persistência

A conexão usa:

```text
Provider=Microsoft.Jet.OLEDB.4.0
Data Source=Empr.mdb
```

O caminho é relativo ao diretório de execução/configuração do projeto. A tabela principal observada no código é `Empresta`.

## Fluxos

### Cadastro

```mermaid
sequenceDiagram
    participant U as Usuário
    participant C as FormCadastro
    participant DB as Empresta

    U->>C: Preenche campos
    C->>C: Converte data
    C->>DB: INSERT
    DB-->>C: Confirma
    C->>C: Limpa campos
```

### Alteração

```mermaid
sequenceDiagram
    participant U as Usuário
    participant E as FormEdit
    participant DB as Empresta

    U->>E: Seleciona empréstimo
    E->>DB: SELECT por ID
    DB-->>E: Dados
    U->>E: Edita campos
    E->>DB: UPDATE por ID
```

## Dependências observadas

- `ADODB`
- `QuickReport` / `Qrctrls`
- Rave units no código, embora o fluxo ativo de impressão use QuickReport
- API Win32 VCL

## Limitações atuais

- SQL textual é concatenado manualmente.
- Não há parâmetros ligados em `Cadastro.pas` ou `EditForm.pas`.
- Não há controle de usuário ou autorização.
- Não há transações explícitas.
- Não há migrations ou esquema versionado do banco.
- O banco é uma dependência binária privada e não está no repositório Git.
- O projeto assume Windows e Jet OLEDB 4.0.
- A maioria das regras está dentro dos handlers dos formulários.

## Direção de manutenção

Ao alterar o projeto, preserve o contrato atual:

- `.pas` contém lógica e SQL.
- `.dfm` contém componentes visuais e propriedades.
- `Empr.mdb` contém os dados reais.
- Formulários secundários dependem da conexão criada por `FormMain`.
