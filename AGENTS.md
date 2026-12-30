# AGENTS.md

Este repositório contém uma aplicação desktop Delphi 7. Este arquivo orienta agentes que modificam ou analisam o projeto.

## Regras gerais

- Preserve o comportamento existente da interface VCL.
- Faça alterações em pares coerentes entre `.pas` e `.dfm` quando alterarem componentes visuais.
- Não suponha suporte moderno do Delphi: o projeto usa sintaxe e APIs compatíveis com Delphi 7.
- Não substitua `TADOConnection`, `TADOCommand` ou `TADODataSet` sem alinhar toda a cadeia de formulários.
- `FormMain.ADOConnection1` é a conexão compartilhada criada pela aplicação.
- Use os termos de domínio definidos em `GLOSSARY.md`.

## Arquivos e responsabilidades

- `LionsEmpr.dpr`: ponto de entrada e criação das formas.
- `MainForm.*`: menu principal e conexão.
- `Cadastro.*`: criação de empréstimos.
- `EditForm.*`: consulta, atualização e exclusão.
- `Relatorio.*`: estatísticas e configuração da impressão.
- `VisRelatorio.*`: preview QuickReport.
- `Empr.mdb`: dados locais privados; nunca adicionar credenciais ou dados reais ao Git.
- `Relatorio1.rav`: artefato legado; não assumir que integra o fluxo atual.

## Banco de dados

- Provider: `Microsoft.Jet.OLEDB.4.0`.
- Banco padrão: `Empr.mdb`.
- Caminho esperado: relativo ao diretório usado pela aplicação.
- Tabela principal observada: `Empresta`.
- Identificador observado: `Id`.

Não invente migrations nem tipos de coluna: o esquema não está versionado no repositório. Confirme o MDB real antes de alterar campos ou tipos.

## Modificação de SQL

- Atualize todo SQL relacionado à mesma operação.
- Não altere nomes de campos sem verificar `Cadastro.pas`, `EditForm.pas`, `Relatorio.pas`, os `.dfm` e o banco.
- Prefira preservar a funcionalidade atual em problemas simples.
- Evite SQL com valores concatenados ao introduzir mudanças novas; use parâmetros quando a mudança permitir essa melhoria sem exigir uma migração maior.
- Escapar aspas isoladamente não é substituto para validação nem para consultas parametrizadas.

## Validação

- Não há ferramenta de teste automatizado encontrada no projeto.
- Em ambiente Windows, abra o `.dpr` no Delphi 7 e compile o projeto.
- Valide os fluxos principais: cadastrar, selecionar, alterar, excluir, estatística, filtro, ordenação e impressão.
- Se houver mudança no banco, faça cópia de segurança do MDB antes dos testes.
- Não assuma que build ou execução são possíveis neste ambiente Linux.

## Segurança e dados

- Não registre dados pessoais reais em testes ou documentação.
- Não adicione `Empr.mdb`, `.dcu`, `.ddp` ou `.exe` ao repositório.
- Não implemente autenticação ou criptografia fictícia sem um requisito explícito.

## Documentação

Ao alterar domínio ou arquitetura:

- Atualize o termo correspondente em `GLOSSARY.md`.
- Atualize `ARCHITECTURE.md`, `docs/FEATURES.md` ou `docs/DATA.md` conforme o impacto.
- Crie um ADR somente para decisões difíceis de reversar, surpreendentes e resultantes de trade-offs reais.
