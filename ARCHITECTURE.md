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
    W --> L[Telas de empréstimos e estatísticas]
    L --> R[LoanRepository]
    R --> D
```

Após validar o caminho, a navegação ativa o cadastro, a consulta/alteração/remoção e as estatísticas. `LoanRepository` abre conexões UCanAccess por operação e usa consultas parametrizadas; I/O JDBC é executado em `SwingWorker`, mantendo as atualizações Swing na Event Dispatch Thread. O item de preparação de relatório também é habilitado após a validação. A validação não cria, copia, move ou migra o banco.

### Relatório Java

`ReportSelectionDialog` carrega uma lista somente leitura, envia seleção/ordenação à `JdbcLoanReportRepository` e apresenta o relatório paginado em `ReportPreviewDialog`. Os IDs são consultados por parâmetros; uma seleção vazia significa todos os registros. `JasperLoanReport` compila o JRXML, gera um `JasperPrint` para preview/impressão e só exporta PDF quando a pessoa escolhe **Salvar PDF como…** e um destino. O relatório não é gravado automaticamente.

```mermaid
flowchart LR
    U[Operadora] --> S[Seleção e ordenação]
    S --> R[Consulta JDBC somente leitura]
    R --> D[(MDB validado)]
    R --> J[JasperReports / JRXML]
    J --> P[Preview e impressão]
    P --> E[Salvar como PDF]
```

O relatório mantém a tabela e os campos observados no código Delphi, repete por página o cabeçalho institucional com a imagem estática extraída de `QRImage1.Picture.Data` e mantém endereço/cidade, telefones, RG do Responsável e local/data.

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

Na aplicação Java, `MainWindow` só ativa as operações quando o MDB selecionado passa pela validação. `LoanCreateDialog`, `LoanManageDialog` e `LoanStatisticsDialog` compartilham o caminho selecionado e executam as operações pelo `LoanRepository`.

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

A implementação Java não altera o esquema. Cadastro, consulta, alteração, remoção e estatísticas referenciam somente os campos observados e usam parâmetros para os valores. `RG` é apresentado junto ao Responsável, mantendo o nome físico legado da coluna. Cada operação JDBC abre e fecha sua própria conexão.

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

### Seleção e alteração na aplicação Java

```mermaid
sequenceDiagram
    participant U as Pessoa operadora
    participant E as LoanManageDialog
    participant R as LoanRepository
    participant DB as Empresta

    U->>E: Seleciona empréstimo
    E->>R: Consulta completa por ID
    R->>DB: SELECT parametrizado
    DB-->>E: Campos do empréstimo
    U->>E: Altera qualquer campo
    E->>E: Habilita gravação se os valores mudaram
    E->>R: Atualiza por ID
    R->>DB: UPDATE parametrizado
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
- A aplicação Java implementa cadastro, consulta/alteração/remoção e estatísticas; a preparação e a impressão do relatório ainda não estão habilitadas na interface Java.

## Direção de manutenção

Ao alterar o projeto, preserve o contrato atual:

- `.pas` contém lógica e SQL.
- `.dfm` contém componentes visuais e propriedades.
- `Empr.mdb` contém os dados reais.
- Formulários secundários dependem da conexão criada por `FormMain`.
