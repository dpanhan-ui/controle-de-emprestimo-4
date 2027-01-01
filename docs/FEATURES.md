# Funcionalidades

## Fundação Java desktop

A aplicação Java 25 abre uma janela Swing com o look-and-feel do sistema e navegação para empréstimos, estatísticas e relatórios. As operações só ficam disponíveis depois que o MDB escolhido é validado.

As telas mantêm a escala de tipografia e botões dos formulários Delphi, centralizam a janela principal na tela e os diálogos em relação à janela que os abriu, e adaptam suas dimensões ao espaço disponível. Os layouts Swing continuam redimensionáveis e usam as métricas lógicas do sistema para acompanhar a escala de exibição.

Na primeira execução, a pessoa operadora seleciona um MDB existente. A aplicação valida a abertura e a presença de `Empresta` e seus campos observados antes de salvar o caminho nas preferências do usuário. Uma configuração existente é revalidada na inicialização; problemas são exibidos claramente e não resultam na criação de um banco vazio.

Após validar o MDB, **Preparar relatório** fica disponível no menu **Relatórios**.

## Cadastro

A tela de cadastro permite informar:

- Aparelho: cadeira de rodas, muletas, colchão d'água, colchão casca de ovo, andador, bengala canadense, cadeira para banho ou cama hospitalar.
- Nome do beneficiário.
- Endereço.
- Cidade.
- RG.
- Telefone.
- Responsável.
- Telefone do responsável.
- Data do empréstimo.

O campo RG é apresentado no grupo do Responsável. Os valores observados para aparelho e cidade são mantidos, com `Amparo-SP` como cidade padrão. **Limpar Campos** remove os dados e restaura esse valor padrão. Ao sair com dados pendentes, a tela permite salvar, descartar ou continuar editando.

O botão para copiar dados usa o nome e o telefone do beneficiário como nome e telefone do responsável.

## Alteração e remoção

A tela carrega os empréstimos em uma lista no formato `Nome (ID)`, ordenados por nome e ID.

Selecionar um item carrega todos os campos. Qualquer campo editável alterado habilita **Gravar Alterações**. A gravação atualiza a lista e mantém o empréstimo selecionado; ao sair com alterações pendentes, é possível salvar ou descartá-las. A remoção pede confirmação e recarrega a lista.

## Estatísticas

Ao abrir **Estatísticas por aparelho**, o sistema calcula:

- Quantidade de empréstimos por aparelho.
- Quantidade total de registros.

Os dados são exibidos em uma área somente leitura. A consulta de estatísticas usa o mesmo MDB selecionado para as operações de empréstimo.

## Persistência Java

Cadastro, lista, seleção, alteração, remoção e estatísticas são executados com consultas JDBC parametrizadas contra a tabela existente `Empresta`. A aplicação não cria nem altera tabelas ou colunas. Chamadas ao banco são executadas em segundo plano; mensagens de erro aparecem na interface sem registrar valores de empréstimos.

## Relatório

A tela permite:

- Informar o texto de local/data.
- Ordenar por nome, aparelho, data mais antiga ou data mais recente.
- Selecionar registros individuais em uma lista de seleção.

Quando nenhum registro é selecionado, a consulta usa todos os empréstimos. Quando registros são selecionados, o SQL limita a consulta pelos IDs escolhidos.

A visualização usa QuickReport em modo maximizado e ajuste para largura da página.

### Relatório Java

O fluxo migrado para Swing usa os registros do MDB validado e oferece seleção individual, quatro ordenações (nome, aparelho, data mais antiga e mais recente), pré-visualização paginada, impressão e exportação explícita por **Salvar PDF como…**. Sem registros marcados, o relatório inclui todos os empréstimos.

O modelo JasperReports em `src/main/resources/reports/loan-report.jrxml` usa páginas A4 em retrato e blocos compactos por empréstimo, próximos à organização do QuickReport legado. Cada bloco mantém aparelho, data, Beneficiário, endereço, cidade, RG, telefones e Responsável; o cabeçalho institucional, o logo extraído do `QRImage1` Delphi e o texto de local/data permanecem presentes nas páginas. O layout comporta cerca de 10 a 14 registros típicos por página, sem limitar textos maiores. A seleção só lê o MDB; criar ou compartilhar um PDF exige escolher o destino no diálogo.

Detalhes de versões/licenças e edição do modelo estão em [docs/REPORTING.md](REPORTING.md).

## Fluxo normal

1. Abrir o programa.
2. Escolher cadastrar, consultar/alterar/remover ou ver estatísticas.
3. Selecionar e validar o arquivo MDB existente.
4. Fechar o formulário secundário ou sair pelo menu principal.

A preparação e a impressão de relatórios permanecem desabilitadas na versão Java desta etapa.
