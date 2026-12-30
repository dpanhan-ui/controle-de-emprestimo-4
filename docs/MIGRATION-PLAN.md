# Plano de migração para Java

## Objetivo e decisões

Migrar o sistema desktop de controle de empréstimos de Delphi 7/VCL para Java 25, mantendo o uso do banco Access atual e a paridade dos fluxos existentes. Este documento orienta a migração; não altera o esquema do banco nem inicia a implementação Java.

Decisões acordadas:

- Aplicação desktop local para Windows, com Swing e look-and-feel do sistema operacional.
- Gradle como ferramenta de build, usando Gradle Wrapper compatível com Java 25. Spring Boot não será usado nesta versão: não há necessidade de servidor web ou API para uma aplicação local de uma estação.
- Preservar o arquivo `Empr.mdb`, a tabela `Empresta` e seu esquema. UCanAccess é candidato condicionado a uma prova de compatibilidade com Java 25; se a prova falhar, interromper a migração para decidir outra forma de acesso antes de avançar.
- Instalador Windows por usuário, incluindo runtime Java. Na primeira execução, selecionar o MDB existente e guardar seu caminho nas configurações do usuário, sem copiar, mover ou criar um banco automaticamente.
- Fazer a transição por etapas, mantendo o sistema Delphi como rollback temporário e sem permitir que os dois programas gravem simultaneamente.
- Preservar os fluxos e a organização das telas das screenshots, sem exigir reprodução pixel a pixel. O termo de domínio é **Beneficiário**; a nova tela mantém o rótulo legado “Usuário”. **Beneficiário** e **Responsável** podem ser a mesma pessoa.
- Usar JasperReports com Jaspersoft Studio Community para desenhar relatórios. Preservar o cabeçalho, o logo e o conteúdo atual, com apresentação modernizada, visualização, impressão e exportação PDF por diálogo “Salvar como”.
- A migração não acrescentará controle de devolução ou estoque. Uma alteração de qualquer campo deve habilitar a gravação, corrigindo a limitação atual da tela Delphi.

## Estado atual verificado

O programa é um monólito desktop com cinco formulários: menu, cadastro, alteração/remoção, estatísticas/preparação de relatório e visualização QuickReport. O fluxo ativo de impressão usa QuickReport; o artefato Rave `Relatorio1.rav` não integra o fluxo atual.

As operações observadas usam a tabela `Empresta` e estes campos:

`Id`, `Aparelho`, `Cidade`, `DataEmprestimo`, `Endereco`, `Nome`, `RG`, `Telefone`, `Responsavel` e `TelefoneResponsavel`.

O esquema, os tipos, as restrições e os índices não estão versionados; esses nomes e usos foram inferidos do código e precisam ser conferidos no MDB real antes de mapear os dados. O arquivo não está no repositório. Nenhum tipo de coluna, migration ou alteração de esquema deve ser inventado.

Mapeamento de domínio acordado para a interface Java:

| Conceito | Campos observados |
|---|---|
| Aparelho | `Aparelho` |
| Beneficiário | `Nome`, `Endereco`, `Cidade`, `Telefone` |
| Responsável | `Responsavel`, `TelefoneResponsavel`, `RG` |
| Empréstimo (identificação e data) | `Id`, `DataEmprestimo` |

O campo `RG` aparece agrupado com Responsável na tela de cadastro e com Usuário na tela de alteração. O domínio acordado é que o RG pertence ao Responsável; a tela Java deve apresentá-lo junto a essa pessoa. Isso esclarece a semântica, mas não confirma o tipo físico da coluna no MDB.

Funcionalidade observada a preservar:

- Cadastrar empréstimos, limpar campos, usar valores e opções existentes e copiar nome/telefone do Beneficiário para Responsável.
- Listar registros por nome e ID; carregar, alterar e remover um empréstimo.
- Exibir quantidade por aparelho e total de registros.
- Selecionar registros para relatório; seleção vazia significa todos. Ordenar por nome, aparelho, data mais antiga ou mais recente.
- Informar o texto de local/data e visualizar/imprimir a relação com aparelho, dados do Beneficiário, Responsável e data do empréstimo.

**Limitação identificada para não reproduzir:** no Delphi, somente eventos do campo Aparelho habilitam “Gravar Alterações”. A primeira versão Java deve habilitar a gravação quando qualquer campo editável mudar. Esta correção é restrita ao estado da interface e não altera as regras nem o esquema do domínio.

## Arquitetura-alvo

Manter uma aplicação desktop modular, sem comunicação de rede:

```text
Swing (telas)
    -> serviços de aplicação
        -> repositórios JDBC
            -> UCanAccess (sujeito à prova de compatibilidade)
                -> Empr.mdb existente

JasperReports/Jaspersoft Studio -> preview, impressão e PDF
```

Separar a interface das operações de aplicação e persistência. A camada JDBC deve usar parâmetros para valores SQL; não transportar a concatenação manual de strings do Delphi. Executar operações de banco fora da thread de eventos do Swing quando houver trabalho demorado e manter atualizações da interface na Event Dispatch Thread.

Aplicar o look-and-feel de sistema do Swing (`UIManager.getSystemLookAndFeelClassName()`) no Windows. Recriar as telas com controles nativos do Swing, preservando campos, ações, sequência de navegação e hierarquia visual das screenshots.

Gradle é a ferramenta de build, não um framework de aplicação. A matriz atual do Gradle lista suporte para executar Gradle sobre Java 25 a partir da versão 9.1.0; usar Gradle Wrapper e fixar uma versão 9.x testada no início da implementação.

## Estratégia para o MDB

1. Obter uma cópia segura do `Empr.mdb` no ambiente Windows e fazer backup verificável antes de qualquer teste de escrita.
2. Inspecionar no Access os nomes reais, tipos, índices, chave primária, valores nulos e restrições da tabela. Confirmar também a codificação e o comportamento dos campos de data. Não incluir o MDB real no Git.
3. Implementar uma prova isolada com Java 25, Gradle e UCanAccess sobre uma cópia. Testar conexão, leitura, inserção, consulta por ID, atualização, exclusão, agregação, datas, caracteres acentuados, apóstrofos, valores vazios e fechamento/reabertura do arquivo.
4. Comparar registros e esquema antes/depois dos testes. Nenhuma prova deve apontar para o banco oficial.
5. **Gate de decisão:** só iniciar as telas e a migração dos fluxos após aprovar a compatibilidade de leitura/escrita, integridade e licenças de distribuição. A documentação consultada do UCanAccess informa Java 11 ou posterior, mas não confirma especificamente Java 25; esse ponto deve ser verificado na prova. Se falhar, parar e decidir uma alternativa sem converter nem modificar o banco.
6. Na primeira execução do Java, selecionar o arquivo existente e salvar o caminho por usuário. Validar que o arquivo contém a tabela/colunas esperadas e apresentar erro explícito se não for o banco correto; não criar um MDB vazio como fallback.

O uso de UCanAccess sobre um arquivo local não transforma Access em banco servidor. O escopo acordado é uma estação local; não compartilhar o arquivo entre aplicações escritoras. Se surgir requisito de vários postos simultâneos, reabrir a arquitetura antes de implementar esse cenário.

## Fases e critérios de saída

### 1. Inventário e baseline

- Catalogar telas, controles, opções de aparelho/cidade, valores padrão, validações, mensagens, ordenações, filtros, estatísticas e campos impressos.
- Conferir o MDB real e documentar o mapeamento campo a campo sem alterar seu esquema.
- Criar dados de teste sintéticos; guardar screenshots com dados pessoais apenas como referência interna. Para documentação pública ou demonstrações, usar imagens sanitizadas.

**Saída:** especificação de comportamento aprovada e cópia de teste identificada; nenhuma dúvida sobre esquema ou dados pessoais é tratada por suposição.

### 2. Prova de acesso e empacotamento mínimo

- Criar projeto Gradle com Java 25 e executar os testes de persistência contra uma cópia do MDB.
- Verificar se UCanAccess pode ler e gravar o arquivo real sem conversão, perda de dados ou alteração de esquema.
- Empacotar uma aplicação de prova em Windows com runtime incluído e instalação por usuário.

**Saída:** aprovação documentada da prova de dados e do lançamento no Windows. Falha de driver ou integridade bloqueia as fases seguintes até decisão explícita.

### 3. Fundação e telas

- Estruturar módulos de interface Swing, serviços, persistência e relatórios.
- Implementar menu, cadastro e edição/remoção com look-and-feel do sistema.
- Preservar a cópia de dados para Responsável; habilitar gravação quando qualquer campo mudar; preservar confirmação de saída e limpeza de campos.
- Manter operações sobre o MDB existente e verificar que a interface não abre nem cria um banco diferente.

**Saída:** fluxos de escrita e consulta aceitos em cópia do MDB, com validações e estados da interface revisados.

### 4. Estatísticas e relatórios

- Reproduzir a contagem por aparelho, o total, a seleção opcional de empréstimos e as quatro ordenações.
- Modelar o relatório no Jaspersoft Studio e executar com JasperReports.
- Preservar cabeçalho/logo, texto de local/data e campos atuais; validar paginação e legibilidade com diferentes volumes.
- Disponibilizar preview, impressão e exportação PDF por escolha explícita do destino. Não salvar ou enviar PDFs automaticamente.

**Saída:** conteúdo selecionado, ordenação, paginação, impressão e PDF aprovados com dados sintéticos e uma cópia de teste segura.

### 5. Regressão, instalação e corte

- Executar a matriz de aceite abaixo em Windows, incluindo o pacote instalado por usuário com runtime próprio.
- Fazer backup do banco oficial, instalar o Java e selecionar explicitamente o caminho do MDB existente.
- Na fase piloto, permitir escrita por apenas um programa. Manter a instalação Delphi disponível, mas fechada, como contingência.
- Após a validação do Java, definir a janela de corte. Se houver rollback depois de gravações Java, conferir o arquivo e a compatibilidade antes de voltar a gravar pelo Delphi.
- Verificar atualização e desinstalação do Java sem apagar, mover ou substituir o MDB e as configurações do usuário.

**Saída:** aceite funcional e operacional assinado, backup recuperável e procedimento de rollback ensaiado.

O `jpackage` gera pacotes específicos do sistema operacional e deve ser executado no Windows para produzir o MSI por usuário, com runtime incluído. O workflow Windows constrói e testa instalação, upgrade e desinstalação com dados sintéticos; assinatura do instalador permanece fora do escopo atual.

## Matriz mínima de aceite

- **Cadastro:** gravar e recarregar os campos; testar data válida/inválida, acentos e apóstrofos; limpar campos; copiar nome/telefone para Responsável; confirmar o comportamento quando a mesma pessoa ocupa ambos os papéis.
- **Alteração:** abrir por ID, mudar cada campo individualmente e em conjunto, habilitar gravação em todos os casos, persistir e recarregar.
- **Remoção:** excluir o registro selecionado e confirmar atualização da lista.
- **Estatísticas:** conferir contagem por aparelho e total com uma consulta independente na cópia de teste.
- **Relatório:** testar nenhum item selecionado, um item e vários; validar as quatro ordenações, cabeçalho, logo, campos, texto de local/data, múltiplas páginas, preview, impressão e exportação PDF.
- **Banco:** comparar esquema e registros antes/depois; confirmar que instalação, atualização e desinstalação não criam nem substituem MDB.
- **Rollback:** validar backup e procedimento para voltar ao Delphi sem escritores simultâneos.

As verificações devem usar dados sintéticos e/ou cópias controladas do banco, nunca screenshots com dados pessoais em material público. Testes automatizados Java devem cobrir serviços e mapeamentos JDBC; os fluxos VCL originais não têm suíte automatizada documentada e exigem comparação manual de comportamento.

## Riscos, dependências e fora de escopo

| Risco/dependência | Tratamento |
|---|---|
| MDB ausente do repositório e esquema sem versão | Obter cópia segura; inspecionar no Access; não presumir tipos ou restrições. |
| UCanAccess sem declaração explícita de suporte a Java 25 | Prova técnica obrigatória antes da migração; parar se leitura/escrita ou integridade falhar. |
| Concorrência/locks do arquivo Access | Escopo de uma estação e um escritor; reavaliar arquitetura se isso mudar. |
| Datas, caracteres e regras específicas do Jet/Access | Testar valores representativos e comparar resultados com o Delphi em cópia. |
| Screenshots incluem dados pessoais | Uso interno de referência; sanitizar antes de publicação ou demonstração. |
| Dependências de relatórios e instalador | Conferir licenças e termos de distribuição de cada versão antes de empacotar; construir/testar instalador no Windows. |
| Ausência de testes automatizados Delphi | Baseline manual documentado e regressão Java automatizada mais aceite manual no Windows. |

Fora do escopo desta migração: trocar o Access por outro banco, alterar/criar tabelas ou colunas, implementar devolução/estoque, introduzir API/servidor, adicionar autenticação ou migrar o artefato Rave antigo. A implantação centralizada para múltiplas estações exigiria nova decisão de arquitetura.

## Referências técnicas

- [Gradle — Compatibility Matrix](https://docs.gradle.org/current/userguide/compatibility.html): suporte de Java 25 no runtime do Gradle a partir do Gradle 9.1.
- [UCanAccess](https://spannm.github.io/ucanaccess/): driver JDBC Java para leitura e gravação de MDB/ACCDB sem ODBC; a página declara Java 11 ou posterior.
- [Swing `UIManager` (Java 25)](https://docs.oracle.com/en/java/javase/25/docs/api/java.desktop/javax/swing/UIManager.html): look-and-feel do sistema.
- [Java `jpackage` (Java 25)](https://docs.oracle.com/en/java/javase/25/docs/specs/man/jpackage.html): pacotes autocontidos, formatos Windows e instalação por usuário.
- [JasperReports](https://github.com/Jaspersoft/jasperreports): biblioteca Java de relatórios; [Jaspersoft Studio](https://community.jaspersoft.com/project/jaspersoft-studio/) é a ferramenta visual Community escolhida para editar layouts.
- [Spring Boot — System Requirements](https://docs.spring.io/spring-boot/system-requirements.html): consultado para confirmar compatibilidade Java 25; Spring Boot não faz parte da arquitetura local acordada.

Referências consultadas em 30/12/2026. Confirmar versões, suporte e licenças novamente ao iniciar a implementação.
