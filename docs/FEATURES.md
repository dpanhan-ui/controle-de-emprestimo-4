# Funcionalidades

## Fundação Java desktop

A aplicação Java 25 abre uma janela Swing com o look-and-feel do sistema e uma navegação inicial para empréstimos e relatórios. O cadastro/consulta e as estatísticas permanecem desabilitados enquanto não forem implementados nas próximas etapas.

Na primeira execução, a pessoa operadora seleciona um MDB existente. A aplicação valida a abertura e a presença de `Empresta` e seus campos observados antes de salvar o caminho nas preferências do usuário. Uma configuração existente é revalidada na inicialização; problemas são exibidos claramente e não resultam na criação de um banco vazio.

Após validar o MDB, **Preparar relatório** fica disponível no menu **Relatórios**.

## Cadastro

A tela `Cadastro de Aparelhos` permite informar:

- Aparelho: cadeira de rodas, muletas, colchão d'água, colchão casca de ovo, andador, bengala canadense, cadeira para banho ou cama hospitalar.
- Nome do beneficiário.
- Endereço.
- Cidade.
- RG.
- Telefone.
- Responsável.
- Telefone do responsável.
- Data do empréstimo.

O botão **Limpar Campos** remove os dados da tela. Ao sair, o sistema pergunta se deseja salvar quando existem dados não gravados.

O botão para copiar dados usa o nome e o telefone do beneficiário como nome e telefone do responsável.

## Alteração e remoção

A tela carrega os empréstimos em uma lista no formato `Nome (ID)`, ordenados por nome e ID.

Ao selecionar um empréstimo:

- Os campos são preenchidos com os dados existentes.
- **Gravar Alterações** é habilitado por mudanças em alguns campos.
- **Apagar Empréstimo** exclui o registro selecionado sem um diagnóstico específico de sucesso além da recarga da lista.

Ao sair após uma seleção, o sistema oferece salvar alterações pendentes.

## Estatísticas

Ao abrir a tela de estatísticas, o sistema calcula:

- Quantidade de empréstimos por aparelho.
- Quantidade total de registros.

Os dados são exibidos em um memo somente leitura.

## Relatório

A tela permite:

- Informar o texto de local/data.
- Ordenar por nome, aparelho, data mais antiga ou data mais recente.
- Selecionar registros individuais em uma lista de seleção.

Quando nenhum registro é selecionado, a consulta usa todos os empréstimos. Quando registros são selecionados, o SQL limita a consulta pelos IDs escolhidos.

A visualização usa QuickReport em modo maximizado e ajuste para largura da página.

### Relatório Java

O fluxo migrado para Swing usa os registros do MDB validado e oferece seleção individual, quatro ordenações (nome, aparelho, data mais antiga e mais recente), pré-visualização paginada, impressão e exportação explícita por **Salvar PDF como…**. Sem registros marcados, o relatório inclui todos os empréstimos.

O modelo JasperReports em `src/main/resources/reports/loan-report.jrxml` repete o cabeçalho institucional e as colunas em cada página, inclui endereço/cidade, os telefones, RG do Responsável e o texto de local/data. A seleção só lê o MDB; criar ou compartilhar um PDF exige escolher o destino no diálogo.

Detalhes de versões/licenças e edição do modelo estão em [docs/REPORTING.md](REPORTING.md).

## Fluxo normal

1. Abrir o programa.
2. Escolher cadastrar, alterar/remover ou gerar relatório.
3. Confirmar o banco `Empr.mdb` disponível no diretório esperado.
4. Fechar o formulário secundário ou sair pelo menu principal.
