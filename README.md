# Controle de Emprestimo

Aplicação desktop Windows para cadastro, alteração, remoção e relatório de empréstimos de aparelhos de apoio a pessoas com deficiência.

## Visão geral

- Linguagem: Delphi 7
- Interface: VCL
- Banco de dados: Microsoft Access (`Empr.mdb`) via ADO e Microsoft Jet OLEDB 4.0
- Relatórios: QuickReport
- Executável atual: `LionsEmpr.exe`

O projeto é monolítico e direto: formulários VCL consultam e alteram a tabela `Empresta` por SQL textual. Não há autenticação, API, servidor intermediário ou separação de regras em uma camada de domínio.

## Funcionalidades

- Cadastrar empréstimos com aparelho, beneficiário, responsável, endereço, cidade, RG, telefones e data.
- Copiar nome e telefone do beneficiário para o responsável.
- Listar empréstimos por nome e ID.
- Alterar dados de um empréstimo existente.
- Excluir um empréstimo.
- Exibir estatísticas da quantidade emprestada por aparelho.
- Filtrar registros, ordenar o relatório e selecionar itens individuais.
- Visualizar e imprimir o relatório.

Detalhes em [docs/FEATURES.md](docs/FEATURES.md).

## Estrutura do projeto

| Arquivo | Responsabilidade |
|---|---|
| `LionsEmpr.dpr` | Ponto de entrada e criação dos formulários |
| `MainForm.pas`/`.dfm` | Menu principal e conexão ADO |
| `Cadastro.pas`/`.dfm` | Cadastro de empréstimos |
| `EditForm.pas`/`.dfm` | Consulta, alteração e remoção |
| `Relatorio.pas`/`.dfm` | Estatísticas e preparação do relatório |
| `VisRelatorio.pas`/`.dfm` | Visualização QuickReport |
| `Empr.mdb` | Banco de dados privado, não versionado |
| `LionsEmpr.dof` / `.cfg` | Configuração do projeto Delphi 7 |
| `Relatorio1.rav` | Artefato antigo de relatório Rave, atualmente fora do fluxo principal |

## Requisitos

- Windows com suporte ao Microsoft Jet 4.0
- Delphi 7
- Componentes ADO e QuickReport disponíveis no ambiente de desenvolvimento
- Arquivo `Empr.mdb` no mesmo diretório utilizado pelo programa

Consulte [docs/SETUP.md](docs/SETUP.md) para abrir, compilar e executar.

## Arquivos ignorados

O `.gitignore` exclui o banco (`Empr.mdb`) e artefatos de build (`*.dcu`, `*.ddp`, `*.exe`).

## Documentação

- [Arquitetura](ARCHITECTURE.md)
- [Dados](docs/DATA.md)
- [Funcionalidades](docs/FEATURES.md)
- [Configuração e execução](docs/SETUP.md)
- [Glossário de domínio](GLOSSARY.md)
- [Orientações para agentes](AGENTS.md)
